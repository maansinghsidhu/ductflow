package com.northfield.ductflow.domain

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure-Kotlin ACCA Manual J-aligned residential block-load heat-gain and heat-loss engine.
 */
object ManualJEngine {
    private const val AIR_SENSIBLE_CONSTANT = 1.08
    private const val AIR_LATENT_CONSTANT = 0.68
    private const val COOLING_COIL_DELTA_T = 20.0
    private const val HEATING_BONNET_DELTA_T = 42.0
    private const val ATTIC_CEILING_DELTA_T_ADDER = 15.0
    private const val SLAB_COOLING_FACTOR = 0.35
    private const val SLAB_HEATING_FACTOR = 0.65
    private const val OCCUPANT_SENSIBLE_BTU = 230.0
    private const val OCCUPANT_LATENT_BTU = 200.0
    private const val WATTS_TO_BTU = 3.412
    private const val BTU_PER_TON = 12_000.0
    private const val MAX_CFM_PER_REGISTER = 140

    fun calculateRoomLoad(
        project: HvacProject,
        room: RoomBlock,
    ): RoomLoadResult {
        val safeArea = room.floorAreaSqFt.coerceIn(16.0, 10_000.0)
        val safeHeight = room.ceilingHeightFt.coerceIn(6.0, 30.0)
        val safeWindowArea = room.windowAreaSqFt.coerceIn(0.0, 2_500.0)
        val safeWallGross = room.exteriorWallAreaSqFt.coerceIn(0.0, 8_000.0)
        val netWallArea = max(0.0, safeWallGross - safeWindowArea)

        val coolingDeltaT = max(0.0, project.summerOutdoorF - project.indoorCoolingF)
        val heatingDeltaT = max(0.0, project.indoorHeatingF - project.winterOutdoorF)

        val wallU = 1.0 / room.wallRValue.coerceIn(1.0, 60.0)
        val ceilingU = 1.0 / room.ceilingRValue.coerceIn(1.0, 80.0)
        val floorU = 1.0 / room.floorRValue.coerceIn(1.0, 60.0)
        val glassU = room.windowUValue.coerceIn(0.15, 1.30)

        val wallCltd = coolingDeltaT + room.primaryWindowOrientation.wallCltdAdderF
        val wallCool = netWallArea * wallU * wallCltd
        val wallHeat = netWallArea * wallU * heatingDeltaT

        val ceilingCool = safeArea * ceilingU * (coolingDeltaT + ATTIC_CEILING_DELTA_T_ADDER)
        val ceilingHeat = safeArea * ceilingU * heatingDeltaT

        val floorCool = safeArea * floorU * (coolingDeltaT * SLAB_COOLING_FACTOR)
        val floorHeat = safeArea * floorU * (heatingDeltaT * SLAB_HEATING_FACTOR)

        val glassCoolCond = safeWindowArea * glassU * coolingDeltaT
        val glassHeatCond = safeWindowArea * glassU * heatingDeltaT

        val shgc = room.windowShgc.coerceIn(0.10, 0.90)
        val shading = room.shadingMultiplier.coerceIn(0.20, 1.0)
        val solarGain =
            safeWindowArea * shgc * room.primaryWindowOrientation.solarFactorBtuPerSqFt * shading

        val volumeCuFt = safeArea * safeHeight
        val infiltrationCfm = (volumeCuFt * room.infiltrationAch.coerceIn(0.05, 2.50)) / 60.0
        val infSensibleCool = AIR_SENSIBLE_CONSTANT * infiltrationCfm * coolingDeltaT
        val infHeat = AIR_SENSIBLE_CONSTANT * infiltrationCfm * heatingDeltaT
        val infLatentCool =
            AIR_LATENT_CONSTANT * infiltrationCfm * project.designGrainsDiff.coerceAtLeast(0.0)

        val safeOccupants = room.occupantCount.coerceIn(0, 50)
        val safeWatts = room.internalWatts.coerceIn(0.0, 25_000.0)
        val internalSensible = safeOccupants * OCCUPANT_SENSIBLE_BTU + safeWatts * WATTS_TO_BTU
        val internalLatent = safeOccupants * OCCUPANT_LATENT_BTU

        val sensibleCooling =
            (wallCool + ceilingCool + floorCool + glassCoolCond + solarGain + infSensibleCool + internalSensible)
                .roundToInt()
                .coerceAtLeast(0)
        val latentCooling = (infLatentCool + internalLatent).roundToInt().coerceAtLeast(0)
        val totalCooling = sensibleCooling + latentCooling
        val heating = (wallHeat + ceilingHeat + floorHeat + glassHeatCond + infHeat)
            .roundToInt()
            .coerceAtLeast(0)

        val coolingCfm = sensibleCooling / (AIR_SENSIBLE_CONSTANT * COOLING_COIL_DELTA_T)
        val heatingCfm = heating / (AIR_SENSIBLE_CONSTANT * HEATING_BONNET_DELTA_T)
        val rawCfm = max(coolingCfm, heatingCfm)
        val supplyCfm = (((rawCfm / 5.0).roundToInt()) * 5).coerceAtLeast(25)
        val returnCfm = if (room.hasDedicatedReturn) {
            (((supplyCfm * 1.05 / 5.0).roundToInt()) * 5).coerceAtLeast(supplyCfm)
        } else {
            0
        }

        val registerCount = ((supplyCfm + MAX_CFM_PER_REGISTER - 1) / MAX_CFM_PER_REGISTER)
            .coerceAtLeast(1)
        val cfmPerRegister = (supplyCfm.toDouble() / registerCount).roundToInt().coerceAtLeast(15)

        val branchDuct = ManualDEngine.sizeDuct(
            cfm = supplyCfm,
            frictionRate = project.targetFrictionRate,
            rectangularHeightIn = project.trunkHeightInches,
            isTrunk = false,
        )
        val perRegisterDuct = ManualDEngine.sizeDuct(
            cfm = cfmPerRegister,
            frictionRate = project.targetFrictionRate,
            rectangularHeightIn = project.trunkHeightInches,
            isTrunk = false,
        )

        return RoomLoadResult(
            room = room,
            sensibleCoolingBtu = sensibleCooling,
            latentCoolingBtu = latentCooling,
            totalCoolingBtu = totalCooling,
            heatingBtu = heating,
            supplyCfm = supplyCfm,
            returnCfm = returnCfm,
            registerCount = registerCount,
            cfmPerRegister = cfmPerRegister,
            branchDuct = branchDuct,
            perRegisterDuct = perRegisterDuct,
        )
    }

    fun calculateProjectSummary(
        project: HvacProject,
        rooms: List<RoomBlock>,
    ): ProjectLoadSummary {
        val sortedRooms = rooms.sortedWith(compareBy({ it.sortOrder }, { it.name }))
        val roomResults = sortedRooms.map { calculateRoomLoad(project, it) }

        val totalSensible = roomResults.sumOf { it.sensibleCoolingBtu }
        val totalLatent = roomResults.sumOf { it.latentCoolingBtu }
        val totalCooling = totalSensible + totalLatent
        val totalHeating = roomResults.sumOf { it.heatingBtu }
        val totalSupplyCfm = roomResults.sumOf { it.supplyCfm }
        val dedicatedReturnCfm = roomResults.sumOf { it.returnCfm }
        val totalReturnCfm = max(totalSupplyCfm, dedicatedReturnCfm)

        val designTons = (totalCooling / BTU_PER_TON * 100.0).roundToInt() / 100.0
        val mainTrunk = ManualDEngine.sizeDuct(
            cfm = totalSupplyCfm.coerceAtLeast(100),
            frictionRate = project.targetFrictionRate,
            rectangularHeightIn = project.trunkHeightInches,
            isTrunk = true,
        )
        val mainReturn = ManualDEngine.sizeDuct(
            cfm = totalReturnCfm.coerceAtLeast(100),
            frictionRate = (project.targetFrictionRate * 0.75).coerceAtLeast(0.04),
            rectangularHeightIn = project.trunkHeightInches,
            isTrunk = true,
        )

        val equipmentComparison = buildEquipmentComparison(
            totalCoolingBtu = totalCooling,
            totalSupplyCfm = totalSupplyCfm,
            targetStaticWc = project.targetStaticPressureWc,
        )

        return ProjectLoadSummary(
            project = project,
            roomResults = roomResults,
            totalSensibleCoolingBtu = totalSensible,
            totalLatentCoolingBtu = totalLatent,
            totalCoolingBtu = totalCooling,
            totalHeatingBtu = totalHeating,
            designTons = designTons,
            totalSupplyCfm = totalSupplyCfm,
            totalReturnCfm = totalReturnCfm,
            mainTrunkDuct = mainTrunk,
            mainReturnDuct = mainReturn,
            equipmentComparison = equipmentComparison,
        )
    }

    private fun buildEquipmentComparison(
        totalCoolingBtu: Int,
        totalSupplyCfm: Int,
        targetStaticWc: Double,
    ): List<HeatPumpComparisonRow> {
        val rawTons = (totalCoolingBtu / BTU_PER_TON).coerceAtLeast(1.5)
        val nominalTons = (kotlin.math.ceil(rawTons * 2.0) / 2.0).coerceIn(1.5, 5.0)
        return listOf(
            HeatPumpComparisonRow(
                stageName = "1-Stage PSC / ECM",
                ratedTons = nominalTons,
                partLoadCfm = totalSupplyCfm.coerceAtLeast(400),
                staticPressureHeadroomWc = (0.70 - targetStaticWc).coerceAtLeast(0.0),
                latentRemovalScore = "Baseline (SHR 0.78)",
                annualEnergyDelta = "Baseline",
            ),
            HeatPumpComparisonRow(
                stageName = "2-Stage Variable ECM",
                ratedTons = nominalTons,
                partLoadCfm = (totalSupplyCfm * 0.68).roundToInt().coerceAtLeast(320),
                staticPressureHeadroomWc = (0.90 - targetStaticWc).coerceAtLeast(0.0),
                latentRemovalScore = "Enhanced (SHR 0.72)",
                annualEnergyDelta = "-18% kWh/yr",
            ),
            HeatPumpComparisonRow(
                stageName = "Inverter Modulating",
                ratedTons = nominalTons,
                partLoadCfm = (totalSupplyCfm * 0.42).roundToInt().coerceAtLeast(240),
                staticPressureHeadroomWc = (1.05 - targetStaticWc).coerceAtLeast(0.0),
                latentRemovalScore = "Precision (SHR 0.67)",
                annualEnergyDelta = "-31% kWh/yr",
            ),
        )
    }
}
