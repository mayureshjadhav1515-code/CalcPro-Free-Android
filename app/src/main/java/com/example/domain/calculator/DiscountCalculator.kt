package com.example.domain.calculator

import java.math.BigDecimal
import java.math.RoundingMode

data class DiscountResult(
    val originalPrice: BigDecimal,
    val discountAmount: BigDecimal,
    val finalPrice: BigDecimal,
    val savings: BigDecimal,
    val effectiveDiscountPercent: BigDecimal
)

object DiscountCalculator {
    fun calculate(
        originalPrice: BigDecimal,
        firstDiscountPercent: BigDecimal,
        secondDiscountPercent: BigDecimal = BigDecimal.ZERO
    ): DiscountResult? {
        val hundred = BigDecimal(100)
        if (originalPrice < BigDecimal.ZERO) return null
        if (firstDiscountPercent < BigDecimal.ZERO || firstDiscountPercent > hundred) return null
        if (secondDiscountPercent < BigDecimal.ZERO || secondDiscountPercent > hundred) return null

        val firstFactor = BigDecimal.ONE.subtract(
            firstDiscountPercent.divide(hundred, 8, RoundingMode.HALF_UP)
        )
        val secondFactor = BigDecimal.ONE.subtract(
            secondDiscountPercent.divide(hundred, 8, RoundingMode.HALF_UP)
        )

        val finalRaw = originalPrice.multiply(firstFactor).multiply(secondFactor)
        val finalPrice = finalRaw.setScale(2, RoundingMode.HALF_UP)
        val originalRounded = originalPrice.setScale(2, RoundingMode.HALF_UP)
        val discountAmount = originalRounded.subtract(finalPrice).setScale(2, RoundingMode.HALF_UP)

        val effectivePercent = if (originalRounded > BigDecimal.ZERO) {
            discountAmount.multiply(hundred)
                .divide(originalRounded, 2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        }

        return DiscountResult(
            originalPrice = originalRounded,
            discountAmount = discountAmount,
            finalPrice = finalPrice,
            savings = discountAmount,
            effectiveDiscountPercent = effectivePercent
        )
    }
}
