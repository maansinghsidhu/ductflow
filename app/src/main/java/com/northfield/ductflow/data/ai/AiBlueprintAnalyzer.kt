package com.northfield.ductflow.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.ductflow.domain.AiBlueprintAnalysis
import com.northfield.ductflow.domain.ExtractedRoomSpec
import com.northfield.ductflow.domain.WindowOrientation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class AiBlueprintAnalyzer(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Serializable
    private data class RawAiResponse(
        val summaryNote: String = "Extracted thermal envelope zones from blueprint.",
        val rooms: List<RawAiRoom> = emptyList(),
    )

    @Serializable
    private data class RawAiRoom(
        val name: String = "Zone",
        val floorAreaSqFt: Double = 220.0,
        val ceilingHeightFt: Double = 9.0,
        val exteriorWallAreaSqFt: Double = 160.0,
        val wallRValue: Double = 15.0,
        val ceilingRValue: Double = 38.0,
        val windowAreaSqFt: Double = 32.0,
        val windowShgc: Double = 0.30,
        val orientation: String = "SOUTH",
        val occupantCount: Int = 1,
        val ductBalancingNote: String = "Maintain < 700 FPM branch velocity.",
    )

    suspend fun analyzeImageUri(imageUri: Uri?): AiBlueprintAnalysis =
        withContext(Dispatchers.IO) {
            val bitmap = imageUri?.let { decodeScaledBitmap(it) }
            if (bitmap == null) {
                return@withContext offlineFallbackAnalysis(
                    sourceLabel = "Sample Window & Plan Schedule",
                )
            }

            if (FirebaseApp.getApps(context).isEmpty()) {
                return@withContext offlineFallbackAnalysis(
                    sourceLabel = "Local Preview Blueprint Analysis (${bitmap.width}x${bitmap.height})",
                )
            }

            runCatching {
                val schema = Schema.obj(
                    properties = mapOf(
                        "summaryNote" to Schema.string("Concise HVAC balancing and envelope summary"),
                        "rooms" to Schema.array(
                            Schema.obj(
                                properties = mapOf(
                                    "name" to Schema.string("Room or thermal zone name"),
                                    "floorAreaSqFt" to Schema.double("Floor area in square feet"),
                                    "ceilingHeightFt" to Schema.double("Ceiling height in feet"),
                                    "exteriorWallAreaSqFt" to Schema.double("Gross exterior wall area sq ft"),
                                    "wallRValue" to Schema.double("Wall assembly R-value"),
                                    "ceilingRValue" to Schema.double("Ceiling or attic R-value"),
                                    "windowAreaSqFt" to Schema.double("Total window glass area sq ft"),
                                    "windowShgc" to Schema.double("Window SHGC between 0.15 and 0.80"),
                                    "orientation" to Schema.enumeration(
                                        listOf("NORTH", "EAST", "SOUTH", "WEST"),
                                        "Dominant solar window exposure",
                                    ),
                                    "occupantCount" to Schema.integer("Estimated occupant count"),
                                    "ductBalancingNote" to Schema.string("Manual D duct balancing tip"),
                                ),
                            ),
                        ),
                    ),
                )

                val model = Firebase.ai.generativeModel(
                    modelName = "gemini-2.5-flash",
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = schema
                        temperature = 0.2f
                    },
                )

                val prompt = "Extract residential HVAC Manual J thermal room blocks, " +
                    "estimated floor areas, ceiling heights, exterior wall areas, R-values, " +
                    "window areas/SHGC, solar orientation, and Manual D duct balancing notes " +
                    "from this architectural floorplan or window schedule image."

                val response = model.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    },
                )

                val rawText = response.text.orEmpty()
                val parsed = json.decodeFromString<RawAiResponse>(rawText)
                val mappedRooms = parsed.rooms.take(12).map { item ->
                    ExtractedRoomSpec(
                        name = item.name.take(60).ifBlank { "Zone" },
                        floorAreaSqFt = item.floorAreaSqFt.coerceIn(40.0, 2500.0),
                        ceilingHeightFt = item.ceilingHeightFt.coerceIn(7.0, 22.0),
                        exteriorWallAreaSqFt = item.exteriorWallAreaSqFt.coerceIn(0.0, 1500.0),
                        wallRValue = item.wallRValue.coerceIn(5.0, 45.0),
                        ceilingRValue = item.ceilingRValue.coerceIn(11.0, 60.0),
                        windowAreaSqFt = item.windowAreaSqFt.coerceIn(0.0, 400.0),
                        windowShgc = item.windowShgc.coerceIn(0.15, 0.80),
                        orientation = WindowOrientation.entries.firstOrNull {
                            it.name.equals(item.orientation, ignoreCase = true)
                        } ?: WindowOrientation.SOUTH,
                        occupantCount = item.occupantCount.coerceIn(0, 12),
                        ductBalancingNote = item.ductBalancingNote.take(160),
                    )
                }

                if (mappedRooms.isEmpty()) {
                    offlineFallbackAnalysis("Gemini Blueprint Scan (Fallback Schedule)")
                } else {
                    AiBlueprintAnalysis(
                        sourceLabel = "Gemini 2.5 Flash Blueprint Scan",
                        isLiveModel = true,
                        summaryNote = parsed.summaryNote.take(240),
                        rooms = mappedRooms,
                    )
                }
            }.getOrElse {
                offlineFallbackAnalysis("Offline Blueprint Analyzer (Preview)")
            }
        }

    fun offlineFallbackAnalysis(sourceLabel: String): AiBlueprintAnalysis =
        AiBlueprintAnalysis(
            sourceLabel = sourceLabel,
            isLiveModel = false,
            summaryNote = "Extracted 3 envelope zones with West solar glazing compensation " +
                "and jumper/dedicated return balancing notes.",
            rooms = listOf(
                ExtractedRoomSpec(
                    name = "Bonus Loft",
                    floorAreaSqFt = 320.0,
                    ceilingHeightFt = 8.5,
                    exteriorWallAreaSqFt = 220.0,
                    wallRValue = 15.0,
                    ceilingRValue = 38.0,
                    windowAreaSqFt = 46.0,
                    windowShgc = 0.28,
                    orientation = WindowOrientation.WEST,
                    occupantCount = 2,
                    ductBalancingNote = "Run dedicated 8\" flex branch + high-sidewall return " +
                        "to offset knee-wall solar gain.",
                ),
                ExtractedRoomSpec(
                    name = "Corner Study",
                    floorAreaSqFt = 185.0,
                    ceilingHeightFt = 9.0,
                    exteriorWallAreaSqFt = 155.0,
                    wallRValue = 15.0,
                    ceilingRValue = 38.0,
                    windowAreaSqFt = 38.0,
                    windowShgc = 0.30,
                    orientation = WindowOrientation.SOUTH,
                    occupantCount = 1,
                    ductBalancingNote = "Size 6\" branch at <= 550 FPM for quiet office acoustics; " +
                        "include transfer grille.",
                ),
                ExtractedRoomSpec(
                    name = "Sunroom Addition",
                    floorAreaSqFt = 240.0,
                    ceilingHeightFt = 9.5,
                    exteriorWallAreaSqFt = 280.0,
                    wallRValue = 13.0,
                    ceilingRValue = 30.0,
                    windowAreaSqFt = 110.0,
                    windowShgc = 0.26,
                    orientation = WindowOrientation.WEST,
                    occupantCount = 2,
                    ductBalancingNote = "Split into 2 floor perimeter registers (7\" trunk tap) " +
                        "to wash low-SHGC glazing.",
                ),
            ),
        )

    private fun decodeScaledBitmap(uri: Uri): Bitmap? =
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            val sampleSize = if (maxDim > 1024) maxDim / 1024 else 1
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize.coerceAtLeast(1)
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
}
