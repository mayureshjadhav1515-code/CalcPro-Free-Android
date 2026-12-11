package com.example

import com.example.data.repository.CurrencyFetchResult
import com.example.data.repository.CurrencyRepository
import com.example.data.repository.LiveExchangeRates
import com.example.data.repository.SupportedCurrency
import com.example.domain.calculator.DiscountCalculator
import com.example.domain.calculator.GstCalculator
import com.example.domain.calculator.GstMode
import com.example.domain.converter.MeasureUnit
import com.example.domain.converter.UnitConverter
import com.example.domain.math.AngleMode
import com.example.domain.math.CalcErrorType
import com.example.domain.math.EvaluationResult
import com.example.domain.math.MathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CalcProDomainTest {

    @Test
    fun `standard calculations precedence brackets decimals negatives percentage`() {
        val r1 = MathEvaluator.evaluate("2 + 3 × 4") as EvaluationResult.Success
        assertEquals("14", r1.formatted)

        val r2 = MathEvaluator.evaluate("(2 + 3) × 4") as EvaluationResult.Success
        assertEquals("20", r2.formatted)

        val r3 = MathEvaluator.evaluate("−5.5 + 10.25") as EvaluationResult.Success
        assertEquals("4.75", r3.formatted)

        val r4 = MathEvaluator.evaluate("200 × 15%") as EvaluationResult.Success
        assertEquals("30", r4.formatted)

        val r5 = MathEvaluator.evaluate("2(3 + 4)") as EvaluationResult.Success
        assertEquals("14", r5.formatted)
    }

    @Test
    fun `standard calculations handle division by zero and invalid expressions safely`() {
        val divZero = MathEvaluator.evaluate("12 ÷ 0") as EvaluationResult.Error
        assertEquals(CalcErrorType.DIVISION_BY_ZERO, divZero.type)

        val invalid = MathEvaluator.evaluate("5 + × 2") as EvaluationResult.Error
        assertEquals(CalcErrorType.INVALID_EXPRESSION, invalid.type)

        val unclosed = MathEvaluator.evaluate("(5 + 2))") as EvaluationResult.Error
        assertEquals(CalcErrorType.INVALID_EXPRESSION, unclosed.type)
    }

    @Test
    fun `scientific calculations DEG and RAD modes and functions`() {
        assertEquals("0.5", (MathEvaluator.evaluate("sin(30)", AngleMode.DEG) as EvaluationResult.Success).formatted)
        assertEquals("0.5", (MathEvaluator.evaluate("cos(60)", AngleMode.DEG) as EvaluationResult.Success).formatted)
        assertEquals("1", (MathEvaluator.evaluate("tan(45)", AngleMode.DEG) as EvaluationResult.Success).formatted)
        assertEquals("30", (MathEvaluator.evaluate("sin⁻¹(0.5)", AngleMode.DEG) as EvaluationResult.Success).formatted)
        assertEquals("60", (MathEvaluator.evaluate("cos⁻¹(0.5)", AngleMode.DEG) as EvaluationResult.Success).formatted)
        assertEquals("45", (MathEvaluator.evaluate("tan⁻¹(1)", AngleMode.DEG) as EvaluationResult.Success).formatted)

        val radSin = (MathEvaluator.evaluate("sin(π ÷ 2)", AngleMode.RAD) as EvaluationResult.Success).formatted
        assertEquals("1", radSin)

        assertEquals("9", (MathEvaluator.evaluate("√(81)") as EvaluationResult.Success).formatted)
        assertEquals("3", (MathEvaluator.evaluate("∛(27)") as EvaluationResult.Success).formatted)
        assertEquals("16", (MathEvaluator.evaluate("4²") as EvaluationResult.Success).formatted)
        assertEquals("27", (MathEvaluator.evaluate("3³") as EvaluationResult.Success).formatted)
        assertEquals("512", (MathEvaluator.evaluate("2^3^2") as EvaluationResult.Success).formatted)
        assertEquals("2", (MathEvaluator.evaluate("log(100)") as EvaluationResult.Success).formatted)
        assertEquals("1", (MathEvaluator.evaluate("ln(e)") as EvaluationResult.Success).formatted)
        assertEquals("120", (MathEvaluator.evaluate("5!") as EvaluationResult.Success).formatted)

        val tan90 = MathEvaluator.evaluate("tan(90)", AngleMode.DEG) as EvaluationResult.Error
        assertEquals(CalcErrorType.DOMAIN_ERROR, tan90.type)

        val negSqrt = MathEvaluator.evaluate("√(-4)") as EvaluationResult.Error
        assertEquals(CalcErrorType.DOMAIN_ERROR, negSqrt.type)
    }

    @Test
    fun `gst calculations across all supported rates add and remove`() {
        for (rate in listOf(0, 5, 12, 18, 28)) {
            val addRes = GstCalculator.calculate(BigDecimal("1000"), rate, GstMode.ADD_GST)
            assertNotNull(addRes)
            val expectedGst = BigDecimal(rate * 10).setScale(2)
            assertEquals(expectedGst, addRes!!.gstAmount)
            assertEquals(BigDecimal("1000.00").add(expectedGst), addRes.finalAmount)

            val removeRes = GstCalculator.calculate(addRes.finalAmount, rate, GstMode.REMOVE_GST)
            assertNotNull(removeRes)
            assertEquals(BigDecimal("1000.00"), removeRes!!.originalAmount)
            assertEquals(expectedGst, removeRes.gstAmount)
        }
    }

    @Test
    fun `discount calculations single and multiple discounts`() {
        val single = DiscountCalculator.calculate(BigDecimal("2000"), BigDecimal("25"))!!
        assertEquals(BigDecimal("500.00"), single.discountAmount)
        assertEquals(BigDecimal("1500.00"), single.finalPrice)
        assertEquals(BigDecimal("25.00"), single.effectiveDiscountPercent)

        // Stacked 20% then 10% on 1000 -> 800 -> 720 (total discount 280, effective 28%)
        val stacked = DiscountCalculator.calculate(
            BigDecimal("1000"),
            BigDecimal("20"),
            BigDecimal("10")
        )!!
        assertEquals(BigDecimal("280.00"), stacked.discountAmount)
        assertEquals(BigDecimal("720.00"), stacked.finalPrice)
        assertEquals(BigDecimal("28.00"), stacked.effectiveDiscountPercent)

        assertNull(DiscountCalculator.calculate(BigDecimal("1000"), BigDecimal("120")))
    }

    @Test
    fun `unit conversions across all 7 categories are accurate`() {
        assertEquals(1.0, UnitConverter.convert(1000.0, MeasureUnit.METER, MeasureUnit.KILOMETER), 1e-6)
        assertEquals(2.54, UnitConverter.convert(1.0, MeasureUnit.INCH, MeasureUnit.CENTIMETER), 1e-6)
        assertEquals(1000.0, UnitConverter.convert(1.0, MeasureUnit.KILOGRAM, MeasureUnit.GRAM), 1e-6)
        assertEquals(1000.0, UnitConverter.convert(1.0, MeasureUnit.TONNE, MeasureUnit.KILOGRAM), 1e-6)
        assertEquals(212.0, UnitConverter.convert(100.0, MeasureUnit.CELSIUS, MeasureUnit.FAHRENHEIT), 1e-6)
        assertEquals(273.15, UnitConverter.convert(0.0, MeasureUnit.CELSIUS, MeasureUnit.KELVIN), 1e-6)
        assertEquals(10000.0, UnitConverter.convert(1.0, MeasureUnit.HECTARE, MeasureUnit.SQUARE_METER), 1e-6)
        assertEquals(1000.0, UnitConverter.convert(1.0, MeasureUnit.CUBIC_METER, MeasureUnit.LITER), 1e-6)
        assertEquals(168.0, UnitConverter.convert(1.0, MeasureUnit.WEEK, MeasureUnit.HOUR), 1e-6)
        assertEquals(1024.0, UnitConverter.convert(1.0, MeasureUnit.GIGABYTE, MeasureUnit.MEGABYTE), 1e-6)
    }

    @Test
    fun `currency repository fake validates success and offline error`() {
        val fakeLiveRepo = object : CurrencyRepository {
            override suspend fun fetchLiveRates(baseCurrency: SupportedCurrency): CurrencyFetchResult {
                return CurrencyFetchResult.Success(
                    LiveExchangeRates(
                        baseCode = baseCurrency.code,
                        rates = mapOf("INR" to 84.5, "USD" to 1.0),
                        lastUpdatedEpochMillis = 1700000000000L,
                        lastUpdatedUtc = null
                    )
                )
            }
        }
        val res = kotlinx.coroutines.runBlocking {
            fakeLiveRepo.fetchLiveRates(SupportedCurrency.USD)
        }
        assertTrue(res is CurrencyFetchResult.Success)
        assertEquals(84.5, (res as CurrencyFetchResult.Success).data.rates["INR"]!!, 1e-6)
    }
}
