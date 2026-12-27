package com.northfield.ductflow.data.local

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.northfield.ductflow.domain.ClimateZonePreset
import com.northfield.ductflow.domain.HvacProject
import com.northfield.ductflow.domain.RoomBlock
import com.northfield.ductflow.domain.WindowOrientation
import com.northfield.ductflow.widget.DuctFlowWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class DuctFlowRepository(
    private val context: Context,
    private val dao: DuctFlowDao,
    private val preferences: PreferencesRepository,
) {
    fun observeProjects(): Flow<List<HvacProject>> =
        dao.observeProjects().map { list -> list.map { it.toDomain() } }

    fun observeRooms(projectId: String): Flow<List<RoomBlock>> =
        dao.observeRoomsForProject(projectId).map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeededAndResolveActiveProject(): String =
        withContext(Dispatchers.IO) {
            val count = dao.getProjectCount()
            if (count == 0) {
                val seedProjectId = "proj-oakridge-ranch"
                val now = System.currentTimeMillis()
                val seedProject = HvacProject(
                    id = seedProjectId,
                    name = "Oakridge Ranch · 2,140 sf",
                    address = "412 Maple Ridge Ct",
                    climateZone = ClimateZonePreset.ZONE_4_MIXED,
                    summerOutdoorF = 92.0,
                    winterOutdoorF = 18.0,
                    indoorCoolingF = 75.0,
                    indoorHeatingF = 70.0,
                    designGrainsDiff = 42.0,
                    targetFrictionRate = 0.08,
                    targetStaticPressureWc = 0.50,
                    trunkHeightInches = 8,
                    updatedAtEpochMs = now,
                )
                val seedRooms = listOf(
                    RoomBlock(
                        id = "room-great-room",
                        projectId = seedProjectId,
                        name = "Great Room",
                        floorAreaSqFt = 540.0,
                        ceilingHeightFt = 10.0,
                        exteriorWallAreaSqFt = 260.0,
                        wallRValue = 15.0,
                        ceilingRValue = 38.0,
                        floorRValue = 19.0,
                        windowAreaSqFt = 88.0,
                        windowUValue = 0.32,
                        windowShgc = 0.30,
                        primaryWindowOrientation = WindowOrientation.WEST,
                        shadingMultiplier = 0.85,
                        infiltrationAch = 0.35,
                        occupantCount = 3,
                        internalWatts = 450.0,
                        hasDedicatedReturn = true,
                        canvasX = 40f,
                        canvasY = 40f,
                        sortOrder = 0,
                    ),
                    RoomBlock(
                        id = "room-kitchen-nook",
                        projectId = seedProjectId,
                        name = "Kitchen & Nook",
                        floorAreaSqFt = 360.0,
                        ceilingHeightFt = 9.0,
                        exteriorWallAreaSqFt = 180.0,
                        wallRValue = 15.0,
                        ceilingRValue = 38.0,
                        floorRValue = 19.0,
                        windowAreaSqFt = 42.0,
                        windowUValue = 0.32,
                        windowShgc = 0.30,
                        primaryWindowOrientation = WindowOrientation.SOUTH,
                        shadingMultiplier = 0.85,
                        infiltrationAch = 0.40,
                        occupantCount = 2,
                        internalWatts = 1100.0,
                        hasDedicatedReturn = true,
                        canvasX = 330f,
                        canvasY = 40f,
                        sortOrder = 1,
                    ),
                    RoomBlock(
                        id = "room-primary-suite",
                        projectId = seedProjectId,
                        name = "Primary Suite",
                        floorAreaSqFt = 410.0,
                        ceilingHeightFt = 9.0,
                        exteriorWallAreaSqFt = 240.0,
                        wallRValue = 15.0,
                        ceilingRValue = 38.0,
                        floorRValue = 19.0,
                        windowAreaSqFt = 54.0,
                        windowUValue = 0.30,
                        windowShgc = 0.28,
                        primaryWindowOrientation = WindowOrientation.EAST,
                        shadingMultiplier = 0.80,
                        infiltrationAch = 0.30,
                        occupantCount = 2,
                        internalWatts = 240.0,
                        hasDedicatedReturn = true,
                        canvasX = 40f,
                        canvasY = 230f,
                        sortOrder = 2,
                    ),
                    RoomBlock(
                        id = "room-north-bed",
                        projectId = seedProjectId,
                        name = "North Bedroom",
                        floorAreaSqFt = 260.0,
                        ceilingHeightFt = 8.5,
                        exteriorWallAreaSqFt = 150.0,
                        wallRValue = 15.0,
                        ceilingRValue = 38.0,
                        floorRValue = 19.0,
                        windowAreaSqFt = 28.0,
                        windowUValue = 0.32,
                        windowShgc = 0.32,
                        primaryWindowOrientation = WindowOrientation.NORTH,
                        shadingMultiplier = 0.90,
                        infiltrationAch = 0.30,
                        occupantCount = 1,
                        internalWatts = 180.0,
                        hasDedicatedReturn = true,
                        canvasX = 330f,
                        canvasY = 230f,
                        sortOrder = 3,
                    ),
                )
                dao.upsertProject(seedProject.toEntity())
                dao.upsertRooms(seedRooms.map { it.toEntity() })
                preferences.setActiveProjectId(seedProjectId)
                refreshWidgetsSafely()
                return@withContext seedProjectId
            }

            val savedActive = preferences.getSnapshot().activeProjectId
            val allProjects = dao.getAllProjects()
            val resolved = allProjects.firstOrNull { it.id == savedActive }?.id
                ?: allProjects.first().id
            if (resolved != savedActive) {
                preferences.setActiveProjectId(resolved)
            }
            resolved
        }

    suspend fun saveProject(project: HvacProject) {
        withContext(Dispatchers.IO) {
            dao.upsertProject(project.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
        }
        refreshWidgetsSafely()
    }

    suspend fun createProject(
        name: String,
        address: String,
        climateZone: ClimateZonePreset,
    ): HvacProject =
        withContext(Dispatchers.IO) {
            val project = HvacProject(
                id = "proj-${UUID.randomUUID().toString().take(8)}",
                name = name.trim().ifBlank { "New Residence" },
                address = address.trim(),
                climateZone = climateZone,
                summerOutdoorF = climateZone.summerOutdoorF,
                winterOutdoorF = climateZone.winterOutdoorF,
                designGrainsDiff = climateZone.designGrainsDiff,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertProject(project.toEntity())
            preferences.setActiveProjectId(project.id)
            refreshWidgetsSafely()
            project
        }

    suspend fun deleteProject(projectId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteProjectById(projectId)
            val remaining = dao.getAllProjects()
            if (remaining.isEmpty()) {
                ensureSeededAndResolveActiveProject()
            } else {
                preferences.setActiveProjectId(remaining.first().id)
            }
        }
        refreshWidgetsSafely()
    }

    suspend fun saveRoom(room: RoomBlock) {
        withContext(Dispatchers.IO) {
            dao.upsertRoom(room.toEntity())
            val proj = dao.getAllProjects().firstOrNull { it.id == room.projectId }
            if (proj != null) {
                dao.upsertProject(proj.copy(updatedAtEpochMs = System.currentTimeMillis()))
            }
        }
        refreshWidgetsSafely()
    }

    suspend fun deleteRoom(roomId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteRoomById(roomId)
        }
        refreshWidgetsSafely()
    }

    suspend fun importBackup(
        projects: List<HvacProject>,
        rooms: List<RoomBlock>,
    ) {
        withContext(Dispatchers.IO) {
            dao.upsertProjects(projects.map { it.toEntity() })
            dao.upsertRooms(rooms.map { it.toEntity() })
            projects.firstOrNull()?.let { preferences.setActiveProjectId(it.id) }
        }
        refreshWidgetsSafely()
    }

    suspend fun getAllProjectsSnapshot(): List<HvacProject> =
        withContext(Dispatchers.IO) { dao.getAllProjects().map { it.toDomain() } }

    suspend fun getAllRoomsSnapshot(): List<RoomBlock> =
        withContext(Dispatchers.IO) { dao.getAllRooms().map { it.toDomain() } }

    suspend fun getRoomsForProjectSnapshot(projectId: String): List<RoomBlock> =
        withContext(Dispatchers.IO) { dao.getRoomsForProject(projectId).map { it.toDomain() } }

    private suspend fun refreshWidgetsSafely() {
        runCatching {
            DuctFlowWidget().updateAll(context)
        }
    }
}
