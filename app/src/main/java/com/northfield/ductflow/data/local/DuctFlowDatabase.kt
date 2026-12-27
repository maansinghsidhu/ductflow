package com.northfield.ductflow.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.northfield.ductflow.domain.ClimateZonePreset
import com.northfield.ductflow.domain.HvacProject
import com.northfield.ductflow.domain.RoomBlock
import com.northfield.ductflow.domain.WindowOrientation
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "hvac_projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val climateZoneName: String,
    val summerOutdoorF: Double,
    val winterOutdoorF: Double,
    val indoorCoolingF: Double,
    val indoorHeatingF: Double,
    val designGrainsDiff: Double,
    val targetFrictionRate: Double,
    val targetStaticPressureWc: Double,
    val trunkHeightInches: Int,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "room_blocks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("projectId")],
)
data class RoomBlockEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val name: String,
    val floorAreaSqFt: Double,
    val ceilingHeightFt: Double,
    val exteriorWallAreaSqFt: Double,
    val wallRValue: Double,
    val ceilingRValue: Double,
    val floorRValue: Double,
    val windowAreaSqFt: Double,
    val windowUValue: Double,
    val windowShgc: Double,
    val primaryWindowOrientationName: String,
    val shadingMultiplier: Double,
    val infiltrationAch: Double,
    val occupantCount: Int,
    val internalWatts: Double,
    val hasDedicatedReturn: Boolean,
    val canvasX: Float,
    val canvasY: Float,
    val sortOrder: Int,
)

fun ProjectEntity.toDomain(): HvacProject =
    HvacProject(
        id = id,
        name = name,
        address = address,
        climateZone = ClimateZonePreset.entries.firstOrNull { it.name == climateZoneName }
            ?: ClimateZonePreset.ZONE_4_MIXED,
        summerOutdoorF = summerOutdoorF,
        winterOutdoorF = winterOutdoorF,
        indoorCoolingF = indoorCoolingF,
        indoorHeatingF = indoorHeatingF,
        designGrainsDiff = designGrainsDiff,
        targetFrictionRate = targetFrictionRate,
        targetStaticPressureWc = targetStaticPressureWc,
        trunkHeightInches = trunkHeightInches,
        updatedAtEpochMs = updatedAtEpochMs,
    )

fun HvacProject.toEntity(): ProjectEntity =
    ProjectEntity(
        id = id,
        name = name,
        address = address,
        climateZoneName = climateZone.name,
        summerOutdoorF = summerOutdoorF,
        winterOutdoorF = winterOutdoorF,
        indoorCoolingF = indoorCoolingF,
        indoorHeatingF = indoorHeatingF,
        designGrainsDiff = designGrainsDiff,
        targetFrictionRate = targetFrictionRate,
        targetStaticPressureWc = targetStaticPressureWc,
        trunkHeightInches = trunkHeightInches,
        updatedAtEpochMs = updatedAtEpochMs,
    )

fun RoomBlockEntity.toDomain(): RoomBlock =
    RoomBlock(
        id = id,
        projectId = projectId,
        name = name,
        floorAreaSqFt = floorAreaSqFt,
        ceilingHeightFt = ceilingHeightFt,
        exteriorWallAreaSqFt = exteriorWallAreaSqFt,
        wallRValue = wallRValue,
        ceilingRValue = ceilingRValue,
        floorRValue = floorRValue,
        windowAreaSqFt = windowAreaSqFt,
        windowUValue = windowUValue,
        windowShgc = windowShgc,
        primaryWindowOrientation = WindowOrientation.entries.firstOrNull {
            it.name == primaryWindowOrientationName
        } ?: WindowOrientation.WEST,
        shadingMultiplier = shadingMultiplier,
        infiltrationAch = infiltrationAch,
        occupantCount = occupantCount,
        internalWatts = internalWatts,
        hasDedicatedReturn = hasDedicatedReturn,
        canvasX = canvasX,
        canvasY = canvasY,
        sortOrder = sortOrder,
    )

fun RoomBlock.toEntity(): RoomBlockEntity =
    RoomBlockEntity(
        id = id,
        projectId = projectId,
        name = name,
        floorAreaSqFt = floorAreaSqFt,
        ceilingHeightFt = ceilingHeightFt,
        exteriorWallAreaSqFt = exteriorWallAreaSqFt,
        wallRValue = wallRValue,
        ceilingRValue = ceilingRValue,
        floorRValue = floorRValue,
        windowAreaSqFt = windowAreaSqFt,
        windowUValue = windowUValue,
        windowShgc = windowShgc,
        primaryWindowOrientationName = primaryWindowOrientation.name,
        shadingMultiplier = shadingMultiplier,
        infiltrationAch = infiltrationAch,
        occupantCount = occupantCount,
        internalWatts = internalWatts,
        hasDedicatedReturn = hasDedicatedReturn,
        canvasX = canvasX,
        canvasY = canvasY,
        sortOrder = sortOrder,
    )

@Dao
interface DuctFlowDao {
    @Query("SELECT * FROM hvac_projects ORDER BY updatedAtEpochMs DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM hvac_projects ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllProjects(): List<ProjectEntity>

    @Query("SELECT COUNT(*) FROM hvac_projects")
    suspend fun getProjectCount(): Int

    @Query("SELECT * FROM room_blocks WHERE projectId = :projectId ORDER BY sortOrder ASC, name ASC")
    fun observeRoomsForProject(projectId: String): Flow<List<RoomBlockEntity>>

    @Query("SELECT * FROM room_blocks WHERE projectId = :projectId ORDER BY sortOrder ASC, name ASC")
    suspend fun getRoomsForProject(projectId: String): List<RoomBlockEntity>

    @Query("SELECT * FROM room_blocks ORDER BY sortOrder ASC")
    suspend fun getAllRooms(): List<RoomBlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjects(projects: List<ProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: RoomBlockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRooms(rooms: List<RoomBlockEntity>)

    @Query("DELETE FROM room_blocks WHERE id = :roomId")
    suspend fun deleteRoomById(roomId: String)

    @Query("DELETE FROM hvac_projects WHERE id = :projectId")
    suspend fun deleteProjectById(projectId: String)
}

@Database(
    entities = [ProjectEntity::class, RoomBlockEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class DuctFlowDatabase : RoomDatabase() {
    abstract fun ductFlowDao(): DuctFlowDao

    companion object {
        @Volatile
        private var instance: DuctFlowDatabase? = null

        fun getInstance(context: Context): DuctFlowDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DuctFlowDatabase::class.java,
                    "ductflow.db",
                ).build().also { instance = it }
            }
    }
}
