package com.example.spmmanager.domain.calculation

import kotlin.math.abs

/**
 * Inputs for EVM (Earned Value Management) calculation.
 */
data class EvmInputs(
    val bac: Double,              // Budget at Completion
    val plannedPercentComplete: Double,  // Planned % complete (0-100)
    val actualPercentComplete: Double,   // Actual % complete (0-100)
    val actualCost: Double        // Actual Cost to date
)

/**
 * Result of EVM calculation containing key performance indicators.
 */
data class EvmResult(
    val pv: Double,              // Planned Value
    val ev: Double,              // Earned Value
    val ac: Double,              // Actual Cost
    val cv: Double,              // Cost Variance (EV - AC)
    val sv: Double,              // Schedule Variance (EV - PV)
    val cpi: Double,             // Cost Performance Index (EV / AC)
    val spi: Double,             // Schedule Performance Index (EV / PV)
    val etc: Double,             // Estimate to Complete
    val eac: Double,             // Estimate at Completion
    val vac: Double,             // Variance at Completion (BAC - EAC)
    val tcpi: Double             // To Complete Performance Index
)

/**
 * EVM Calculator implementation.
 * Calculates Earned Value Management metrics for project performance analysis.
 */
object EvmCalculator {
    
    /**
     * Calculate EVM metrics from project inputs.
     * 
     * @param inputs EVM input parameters
     * @return EvmResult containing all calculated metrics
     */
    fun calculate(inputs: EvmInputs): EvmResult {
        val bac = inputs.bac
        val plannedPercent = inputs.plannedPercentComplete.coerceIn(0.0, 100.0) / 100.0
        val actualPercent = inputs.actualPercentComplete.coerceIn(0.0, 100.0) / 100.0
        val ac = inputs.actualCost
        
        // Planned Value (PV) = BAC × Planned % Complete
        val pv = bac * plannedPercent
        
        // Earned Value (EV) = BAC × Actual % Complete
        val ev = bac * actualPercent
        
        // Cost Variance (CV) = EV - AC
        val cv = ev - ac
        
        // Schedule Variance (SV) = EV - PV
        val sv = ev - pv
        
        // Cost Performance Index (CPI) = EV / AC
        val cpi = if (ac != 0.0) ev / ac else 0.0
        
        // Schedule Performance Index (SPI) = EV / PV
        val spi = if (pv != 0.0) ev / pv else 0.0
        
        // Estimate to Complete (ETC)
        // Using typical formula: ETC = (BAC - EV) / CPI (if CPI > 0)
        val etc = if (cpi > 0.0) {
            (bac - ev) / cpi
        } else {
            bac - ev  // Fallback if CPI is 0 or negative
        }
        
        // Estimate at Completion (EAC) = AC + ETC
        val eac = ac + etc
        
        // Variance at Completion (VAC) = BAC - EAC
        val vac = bac - eac
        
        // To Complete Performance Index (TCPI)
        // TCPI = (BAC - EV) / (BAC - AC)
        val remainingWork = bac - ev
        val remainingBudget = bac - ac
        val tcpi = if (remainingBudget != 0.0 && remainingBudget > 0) {
            remainingWork / remainingBudget
        } else {
            0.0
        }
        
        return EvmResult(
            pv = pv,
            ev = ev,
            ac = ac,
            cv = cv,
            sv = sv,
            cpi = cpi,
            spi = spi,
            etc = etc,
            eac = eac,
            vac = vac,
            tcpi = tcpi
        )
    }
}

