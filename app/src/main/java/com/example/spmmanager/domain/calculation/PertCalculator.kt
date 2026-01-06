package com.example.spmmanager.domain.calculation

import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Input for PERT calculation (three-point estimate).
 */
data class PertInput(
    val optimisticDays: Int?,
    val mostLikelyDays: Int?,
    val pessimisticDays: Int?
)

/**
 * Result of PERT calculation.
 */
data class PertResult(
    val expectedDuration: Double,
    val variance: Double,
    val standardDeviation: Double
)

/**
 * PERT Calculator implementation.
 * Uses the three-point estimation technique to calculate expected duration
 * and uncertainty measures.
 * 
 * Formula:
 * - Expected Duration (TE) = (Optimistic + 4×MostLikely + Pessimistic) / 6
 * - Variance (σ²) = ((Pessimistic - Optimistic) / 6)²
 * - Standard Deviation (σ) = √Variance
 */
object PertCalculator {
    
    /**
     * Calculate PERT metrics from three-point estimates.
     * 
     * @param input Three-point estimate (optimistic, most likely, pessimistic)
     * @return PertResult if all three values are provided, null otherwise
     */
    fun calculate(input: PertInput): PertResult? {
        val optimistic = input.optimisticDays ?: return null
        val mostLikely = input.mostLikelyDays ?: return null
        val pessimistic = input.pessimisticDays ?: return null
        
        // Validate inputs
        if (optimistic < 0 || mostLikely < 0 || pessimistic < 0) {
            return null
        }
        
        if (optimistic > pessimistic) {
            return null
        }
        
        if (mostLikely < optimistic || mostLikely > pessimistic) {
            return null
        }
        
        // Calculate expected duration (TE)
        val expectedDuration = (optimistic + 4.0 * mostLikely + pessimistic) / 6.0
        
        // Calculate variance
        val variance = ((pessimistic - optimistic) / 6.0).pow(2)
        
        // Calculate standard deviation
        val standardDeviation = sqrt(variance)
        
        return PertResult(
            expectedDuration = expectedDuration,
            variance = variance,
            standardDeviation = standardDeviation
        )
    }
}

