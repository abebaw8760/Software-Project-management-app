package com.example.spmmanager.domain.calculation

/**
 * Risk levels shown to the user.
 * This hides statistics and gives clear decisions.
 */
enum class RiskLevel {
    GOOD,
    ACCEPTABLE,
    BAD
}

/**
 * Uses normalized uncertainty (Coefficient of Variation).
 * This is NOT a PMI formula, but a standard statistical practice.
 *
 * riskIndex = σ / TE
 */
object RiskClassifier {

    fun classify(
        expectedDuration: Double,
        standardDeviation: Double,
        isCritical: Boolean
    ): RiskLevel {

        if (expectedDuration <= 0) return RiskLevel.ACCEPTABLE

        val riskIndex = standardDeviation / expectedDuration

        return when {
            // Critical task + high uncertainty = BAD
            isCritical && riskIndex > 0.20 -> RiskLevel.BAD

            // Low uncertainty
            riskIndex <= 0.10 -> RiskLevel.GOOD

            // Medium uncertainty
            riskIndex <= 0.20 -> RiskLevel.ACCEPTABLE

            // High uncertainty
            else -> RiskLevel.BAD
        }
    }
}

