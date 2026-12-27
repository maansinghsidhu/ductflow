package com.northfield.ductflow.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualJAndDEngineTest {
    @Test
    fun westGlassHasHigherCoolingLoadThanNorthGlass() {
        val project = HvacProject(
            id = "p1",
            name = "Test House",
            climateZone = ClimateZonePreset.ZONE_4_MIXED,
            summerOutdoorF = 95.0,
            winterOutdoorF = 18.0,
        )
        val baseRoom = RoomBlock(
            id = "r1",
            projectId = "p1",
            name = "Living Room",
            floorAreaSqFt = 350.0,
            windowAreaSqFt = 60.0,
            windowShgc = 0.35,
            primaryWindowOrientation = WindowOrientation.NORTH,
        )
        val northLoad = ManualJEngine.calculateRoomLoad(project, baseRoom)
        val westLoad = ManualJEngine.calculateRoomLoad(
            project,
            baseRoom.copy(primaryWindowOrientation = WindowOrientation.WEST),
        )

        assertTrue(westLoad.totalCoolingBtu > northLoad.totalCoolingBtu)
        assertTrue(westLoad.supplyCfm >= northLoad.supplyCfm)
        assertTrue(westLoad.heatingBtu > 0)
    }

    @Test
    fun extremeZeroOrNegativeInputsAreSafelyClamped() {
        val project = HvacProject(id = "p1", name = "Clamp Test")
        val badRoom = RoomBlock(
            id = "r-bad",
            projectId = "p1",
            name = "Closet",
            floorAreaSqFt = -50.0,
            ceilingHeightFt = 1.0,
            wallRValue = 0.0,
            ceilingRValue = 0.0,
            exteriorWallAreaSqFt = -20.0,
            windowAreaSqFt = -10.0,
            occupantCount = -2,
            internalWatts = -500.0,
        )
        val result = ManualJEngine.calculateRoomLoad(project, badRoom)
        assertTrue(result.supplyCfm >= 25)
        assertTrue(result.totalCoolingBtu >= 0)
        assertTrue(result.heatingBtu >= 0)
        assertTrue(result.registerCount >= 1)
    }

    @Test
    fun manualDRoundAndRectangularEquivalentMatchAshraePhysics() {
        val duct = ManualDEngine.sizeDuct(
            cfm = 350,
            frictionRate = 0.08,
            rectangularHeightIn = 8,
            isTrunk = false,
        )
        assertTrue(duct.exactRoundDiameterIn in 9.4..10.1)
        assertEquals(10, duct.standardRoundDiameterIn)
        assertTrue(duct.velocityFpm in 600..700)
        assertEquals(DuctVelocityZone.OPTIMAL, duct.velocityZone)

        val de = ManualDEngine.rectangularEquivalentDiameter(
            widthInches = duct.rectangularWidthIn.toDouble(),
            heightInches = duct.rectangularHeightIn.toDouble(),
        )
        assertTrue(de >= duct.standardRoundDiameterIn.toDouble())
    }

    @Test
    fun velocityZonesClassifyQuietThroughNoisy() {
        assertEquals(DuctVelocityZone.QUIET, ManualDEngine.velocityZone(520, isTrunk = false))
        assertEquals(DuctVelocityZone.OPTIMAL, ManualDEngine.velocityZone(700, isTrunk = false))
        assertEquals(DuctVelocityZone.CAUTION, ManualDEngine.velocityZone(850, isTrunk = false))
        assertEquals(DuctVelocityZone.NOISY, ManualDEngine.velocityZone(1020, isTrunk = false))
        assertEquals(DuctVelocityZone.OPTIMAL, ManualDEngine.velocityZone(850, isTrunk = true))
    }

    @Test
    fun projectSummaryComputesTotalsAndEquipmentComparison() {
        val project = HvacProject(id = "p1", name = "Summary House")
        val rooms = listOf(
            RoomBlock(id = "r1", projectId = "p1", name = "Living", floorAreaSqFt = 450.0),
            RoomBlock(id = "r2", projectId = "p1", name = "Primary", floorAreaSqFt = 320.0),
        )
        val summary = ManualJEngine.calculateProjectSummary(project, rooms)
        assertEquals(2, summary.roomResults.size)
        assertEquals(
            summary.roomResults.sumOf { it.totalCoolingBtu },
            summary.totalCoolingBtu,
        )
        assertEquals(
            summary.roomResults.sumOf { it.supplyCfm },
            summary.totalSupplyCfm,
        )
        assertEquals(3, summary.equipmentComparison.size)
        assertTrue(summary.designTons > 0.5)
    }
}
