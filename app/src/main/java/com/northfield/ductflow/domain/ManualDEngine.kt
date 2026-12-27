package com.northfield.ductflow.domain

import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure-Kotlin ACCA Manual D equal-friction air duct sizing engine.
 */
object ManualDEngine {
    private const val FRICTION_CONSTANT = 0.109136
    private const val CFM_EXPONENT = 1.9
    private const val DIAMETER_EXPONENT = 5.02
    private const val RECT_CONSTANT = 1.30
    private const val RECT_PROD_EXP = 0.625
    private const val RECT_SUM_EXP = 0.25

    val standardRoundSizesInches: List<Int> = listOf(4, 5, 6, 7, 8, 9, 10, 12, 14, 16, 18, 20, 22, 24)

    fun frictionLossPer100Ft(
        cfm: Double,
        diameterInches: Double,
    ): Double {
        val safeCfm = cfm.coerceAtLeast(1.0)
        val safeDiameter = diameterInches.coerceAtLeast(2.0)
        return FRICTION_CONSTANT * safeCfm.pow(CFM_EXPONENT) / safeDiameter.pow(DIAMETER_EXPONENT)
    }

    fun exactEquivalentDiameterIn(
        cfm: Double,
        frictionRatePer100Ft: Double,
    ): Double {
        val safeCfm = cfm.coerceAtLeast(1.0)
        val safeFriction = frictionRatePer100Ft.coerceIn(0.02, 0.60)
        return (FRICTION_CONSTANT * safeCfm.pow(CFM_EXPONENT) / safeFriction)
            .pow(1.0 / DIAMETER_EXPONENT)
    }

    fun rectangularEquivalentDiameter(
        widthInches: Double,
        heightInches: Double,
    ): Double {
        val a = widthInches.coerceAtLeast(2.0)
        val b = heightInches.coerceAtLeast(2.0)
        return RECT_CONSTANT * (a * b).pow(RECT_PROD_EXP) / (a + b).pow(RECT_SUM_EXP)
    }

    fun velocityFpm(
        cfm: Double,
        diameterInches: Double,
    ): Double {
        val radiusFt = (diameterInches.coerceAtLeast(2.0) / 2.0) / 12.0
        val areaSqFt = PI * radiusFt * radiusFt
        return cfm.coerceAtLeast(0.0) / areaSqFt
    }

    fun velocityZone(
        velocityFpm: Int,
        isTrunk: Boolean,
    ): DuctVelocityZone =
        if (isTrunk) {
            when {
                velocityFpm <= 700 -> DuctVelocityZone.QUIET
                velocityFpm <= 900 -> DuctVelocityZone.OPTIMAL
                velocityFpm <= 1100 -> DuctVelocityZone.CAUTION
                else -> DuctVelocityZone.NOISY
            }
        } else {
            when {
                velocityFpm <= 600 -> DuctVelocityZone.QUIET
                velocityFpm <= 750 -> DuctVelocityZone.OPTIMAL
                velocityFpm <= 900 -> DuctVelocityZone.CAUTION
                else -> DuctVelocityZone.NOISY
            }
        }

    fun nearestStandardRoundDiameter(exactDiameterIn: Double): Int {
        val threshold = exactDiameterIn - 0.15
        return standardRoundSizesInches.firstOrNull { it >= threshold }
            ?: standardRoundSizesInches.last()
    }

    fun solveRectangularWidth(
        targetDiameterIn: Double,
        fixedHeightInches: Int,
    ): Int {
        val safeHeight = fixedHeightInches.coerceIn(4, 24)
        for (width in 4..60) {
            if (rectangularEquivalentDiameter(width.toDouble(), safeHeight.toDouble()) >= targetDiameterIn) {
                return width
            }
        }
        return 60
    }

    fun sizeDuct(
        cfm: Int,
        frictionRate: Double,
        rectangularHeightIn: Int = 8,
        isTrunk: Boolean = false,
    ): DuctSizingResult {
        val safeCfm = cfm.coerceIn(10, 5_000)
        val safeFriction = frictionRate.coerceIn(0.02, 0.50)
        val safeHeight = rectangularHeightIn.coerceIn(4, 24)

        val exactRound = exactEquivalentDiameterIn(safeCfm.toDouble(), safeFriction)
        val standardRound = nearestStandardRoundDiameter(exactRound)
        val rectWidth = solveRectangularWidth(standardRound.toDouble(), safeHeight)
        val rectDe = rectangularEquivalentDiameter(rectWidth.toDouble(), safeHeight.toDouble())
        val velocity = velocityFpm(safeCfm.toDouble(), standardRound.toDouble()).roundToInt()
        val actualFriction = frictionLossPer100Ft(safeCfm.toDouble(), standardRound.toDouble())
        val zone = velocityZone(velocity, isTrunk)

        return DuctSizingResult(
            cfm = safeCfm,
            frictionRatePer100Ft = safeFriction,
            exactRoundDiameterIn = (exactRound * 100.0).roundToInt() / 100.0,
            standardRoundDiameterIn = standardRound,
            rectangularWidthIn = rectWidth,
            rectangularHeightIn = safeHeight,
            equivalentRectDiameterIn = (rectDe * 100.0).roundToInt() / 100.0,
            velocityFpm = velocity,
            actualFrictionPer100Ft = (actualFriction * 1000.0).roundToInt() / 1000.0,
            velocityZone = zone,
        )
    }
}
