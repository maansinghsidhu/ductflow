package com.northfield.ductflow.domain

import kotlinx.serialization.Serializable

@Serializable
enum class WindowOrientation(
    val label: String,
    val solarFactorBtuPerSqFt: Double,
    val wallCltdAdderF: Double,
) {
    NORTH("North", 28.0, 2.0),
    EAST("East", 118.0, 8.0),
    SOUTH("South", 74.0, 6.0),
    WEST("West", 142.0, 11.0),
}

@Serializable
enum class ClimateZonePreset(
    val code: String,
    val label: String,
    val summerOutdoorF: Double,
    val winterOutdoorF: Double,
    val designGrainsDiff: Double,
) {
    ZONE_2_HOT_HUMID("CZ2", "Zone 2 · Hot-Humid (Houston)", 96.0, 32.0, 58.0),
    ZONE_3_WARM_DRY("CZ3", "Zone 3 · Warm-Dry (Phoenix)", 108.0, 38.0, 12.0),
    ZONE_4_MIXED("CZ4", "Zone 4 · Mixed (Baltimore)", 92.0, 18.0, 42.0),
    ZONE_5_COOL("CZ5", "Zone 5 · Cool (Chicago)", 89.0, 2.0, 34.0),
    ZONE_6_COLD("CZ6", "Zone 6 · Cold (Minneapolis)", 88.0, -12.0, 30.0),
}

@Serializable
enum class DuctVelocityZone(val label: String) {
    QUIET("Quiet"),
    OPTIMAL("Optimal"),
    CAUTION("Caution"),
    NOISY("Noisy"),
}

@Serializable
data class HvacProject(
    val id: String,
    val name: String,
    val address: String = "",
    val climateZone: ClimateZonePreset = ClimateZonePreset.ZONE_4_MIXED,
    val summerOutdoorF: Double = 92.0,
    val winterOutdoorF: Double = 18.0,
    val indoorCoolingF: Double = 75.0,
    val indoorHeatingF: Double = 70.0,
    val designGrainsDiff: Double = 42.0,
    val targetFrictionRate: Double = 0.08,
    val targetStaticPressureWc: Double = 0.50,
    val trunkHeightInches: Int = 8,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class RoomBlock(
    val id: String,
    val projectId: String,
    val name: String,
    val floorAreaSqFt: Double,
    val ceilingHeightFt: Double = 9.0,
    val exteriorWallAreaSqFt: Double = 180.0,
    val wallRValue: Double = 13.0,
    val ceilingRValue: Double = 38.0,
    val floorRValue: Double = 19.0,
    val windowAreaSqFt: Double = 36.0,
    val windowUValue: Double = 0.34,
    val windowShgc: Double = 0.32,
    val primaryWindowOrientation: WindowOrientation = WindowOrientation.WEST,
    val shadingMultiplier: Double = 0.85,
    val infiltrationAch: Double = 0.35,
    val occupantCount: Int = 2,
    val internalWatts: Double = 350.0,
    val hasDedicatedReturn: Boolean = true,
    val canvasX: Float = 0f,
    val canvasY: Float = 0f,
    val sortOrder: Int = 0,
)

data class DuctSizingResult(
    val cfm: Int,
    val frictionRatePer100Ft: Double,
    val exactRoundDiameterIn: Double,
    val standardRoundDiameterIn: Int,
    val rectangularWidthIn: Int,
    val rectangularHeightIn: Int,
    val equivalentRectDiameterIn: Double,
    val velocityFpm: Int,
    val actualFrictionPer100Ft: Double,
    val velocityZone: DuctVelocityZone,
)

data class RoomLoadResult(
    val room: RoomBlock,
    val sensibleCoolingBtu: Int,
    val latentCoolingBtu: Int,
    val totalCoolingBtu: Int,
    val heatingBtu: Int,
    val supplyCfm: Int,
    val returnCfm: Int,
    val registerCount: Int,
    val cfmPerRegister: Int,
    val branchDuct: DuctSizingResult,
    val perRegisterDuct: DuctSizingResult,
)

data class HeatPumpComparisonRow(
    val stageName: String,
    val ratedTons: Double,
    val partLoadCfm: Int,
    val staticPressureHeadroomWc: Double,
    val latentRemovalScore: String,
    val annualEnergyDelta: String,
)

data class ProjectLoadSummary(
    val project: HvacProject,
    val roomResults: List<RoomLoadResult>,
    val totalSensibleCoolingBtu: Int,
    val totalLatentCoolingBtu: Int,
    val totalCoolingBtu: Int,
    val totalHeatingBtu: Int,
    val designTons: Double,
    val totalSupplyCfm: Int,
    val totalReturnCfm: Int,
    val mainTrunkDuct: DuctSizingResult,
    val mainReturnDuct: DuctSizingResult,
    val equipmentComparison: List<HeatPumpComparisonRow>,
)

@Serializable
data class ExtractedRoomSpec(
    val name: String,
    val floorAreaSqFt: Double,
    val ceilingHeightFt: Double = 9.0,
    val exteriorWallAreaSqFt: Double = 160.0,
    val wallRValue: Double = 15.0,
    val ceilingRValue: Double = 38.0,
    val windowAreaSqFt: Double = 32.0,
    val windowShgc: Double = 0.30,
    val orientation: WindowOrientation = WindowOrientation.SOUTH,
    val occupantCount: Int = 1,
    val ductBalancingNote: String = "",
)

@Serializable
data class AiBlueprintAnalysis(
    val sourceLabel: String,
    val isLiveModel: Boolean,
    val summaryNote: String,
    val rooms: List<ExtractedRoomSpec>,
)

@Serializable
data class ProjectBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val projects: List<HvacProject>,
    val rooms: List<RoomBlock>,
)
