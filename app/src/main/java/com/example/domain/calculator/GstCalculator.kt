package com.example.domain.calculator

import java.math.BigDecimal
import java.math.RoundingMode

enum class GstMode {
    ADD_GST,
    REMOVE_GST
}

data class GstResult(
    val originalAmount: BigDecimal,
    val gstAmount: BigDecimal,
    val cgstAmount: BigDecimal,
    val sgstAmount: BigDecimal,
    val finalAmount: BigDecimal,
    val ratePercent: Int
)

object GstCalculator {
    val supportedRates = listOf(0, 5, 12, 18, 28)

    fun calculate(amount: BigDecimal, ratePercent: Int, mode: GstMode): GstResult? {
        if (amount < BigDecimal.ZERO || ratePercent < 0) return null

        val hundred = BigDecimal(100)
        val rate = BigDecimal(ratePercent)
        val two = BigDecimal(2)

        return when (mode) {
            GstMode.ADD_GST -> {
                val original = amount.setScale(2, RoundingMode.HALF_UP)
                val gst = amount.multiply(rate).divide(hundred, 2, RoundingMode.HALF_UP)
                val finalAmount = original.add(gst).setScale(2, RoundingMode.HALF_UP)
                val halfGst = gst.divide(two, 2, RoundingMode.HALF_UP)
                GstResult(
                    originalAmount = original,
                    gstAmount = gst,
                    cgstAmount = halfGst,
                    sgstAmount = halfGst,
                    finalAmount = finalAmount,
                    ratePercent = ratePercent
                )
            }
            GstMode.REMOVE_GST -> {
                val finalAmount = amount.setScale(2, RoundingMode.HALF_UP)
                val divisor = hundred.add(rate)
                val original = amount.multiply(hundred).divide(divisor, 2, RoundingMode.HALF_UP)
                val gst = finalAmount.subtract(original).setScale(2, RoundingMode.HALF_UP)
                val halfGst = gst.divide(two, 2, RoundingMode.HALF_UP)
                GstResult(
                    originalAmount = original,
                    gstAmount = gst,
                    cgstAmount = halfGst,
                    sgstAmount = halfGst,
                    finalAmount = finalAmount,
                    ratePercent = ratePercent
                )
            }
        }
    }
}
