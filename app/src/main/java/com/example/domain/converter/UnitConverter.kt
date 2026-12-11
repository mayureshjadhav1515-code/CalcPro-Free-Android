package com.example.domain.converter

import androidx.annotation.StringRes
import com.example.R

enum class UnitCategory(@StringRes val labelRes: Int) {
    LENGTH(R.string.unit_cat_length),
    WEIGHT(R.string.unit_cat_weight),
    TEMPERATURE(R.string.unit_cat_temperature),
    AREA(R.string.unit_cat_area),
    VOLUME(R.string.unit_cat_volume),
    TIME(R.string.unit_cat_time),
    DATA(R.string.unit_cat_data)
}

enum class MeasureUnit(
    val category: UnitCategory,
    @StringRes val labelRes: Int,
    val symbol: String,
    val factorToBase: Double
) {
    // Length (Base: Meter)
    MILLIMETER(UnitCategory.LENGTH, R.string.unit_mm, "mm", 0.001),
    CENTIMETER(UnitCategory.LENGTH, R.string.unit_cm, "cm", 0.01),
    METER(UnitCategory.LENGTH, R.string.unit_m, "m", 1.0),
    KILOMETER(UnitCategory.LENGTH, R.string.unit_km, "km", 1000.0),
    INCH(UnitCategory.LENGTH, R.string.unit_in, "in", 0.0254),
    FOOT(UnitCategory.LENGTH, R.string.unit_ft, "ft", 0.3048),
    YARD(UnitCategory.LENGTH, R.string.unit_yd, "yd", 0.9144),
    MILE(UnitCategory.LENGTH, R.string.unit_mi, "mi", 1609.344),

    // Weight (Base: Kilogram)
    MILLIGRAM(UnitCategory.WEIGHT, R.string.unit_mg, "mg", 1e-6),
    GRAM(UnitCategory.WEIGHT, R.string.unit_g, "g", 0.001),
    KILOGRAM(UnitCategory.WEIGHT, R.string.unit_kg, "kg", 1.0),
    TONNE(UnitCategory.WEIGHT, R.string.unit_t, "t", 1000.0),
    POUND(UnitCategory.WEIGHT, R.string.unit_lb, "lb", 0.45359237),
    OUNCE(UnitCategory.WEIGHT, R.string.unit_oz, "oz", 0.028349523125),

    // Temperature (Special formula)
    CELSIUS(UnitCategory.TEMPERATURE, R.string.unit_c, "°C", 1.0),
    FAHRENHEIT(UnitCategory.TEMPERATURE, R.string.unit_f, "°F", 1.0),
    KELVIN(UnitCategory.TEMPERATURE, R.string.unit_k, "K", 1.0),

    // Area (Base: Square meter)
    SQUARE_METER(UnitCategory.AREA, R.string.unit_sqm, "m²", 1.0),
    SQUARE_KILOMETER(UnitCategory.AREA, R.string.unit_sqkm, "km²", 1_000_000.0),
    SQUARE_FOOT(UnitCategory.AREA, R.string.unit_sqft, "ft²", 0.09290304),
    ACRE(UnitCategory.AREA, R.string.unit_acre, "acre", 4046.8564224),
    HECTARE(UnitCategory.AREA, R.string.unit_ha, "ha", 10_000.0),

    // Volume (Base: Liter)
    MILLILITER(UnitCategory.VOLUME, R.string.unit_ml, "mL", 0.001),
    LITER(UnitCategory.VOLUME, R.string.unit_l, "L", 1.0),
    CUBIC_METER(UnitCategory.VOLUME, R.string.unit_cum, "m³", 1000.0),
    GALLON(UnitCategory.VOLUME, R.string.unit_gal, "gal", 3.785411784),

    // Time (Base: Second)
    SECOND(UnitCategory.TIME, R.string.unit_sec, "s", 1.0),
    MINUTE(UnitCategory.TIME, R.string.unit_min, "min", 60.0),
    HOUR(UnitCategory.TIME, R.string.unit_hr, "hr", 3600.0),
    DAY(UnitCategory.TIME, R.string.unit_day, "day", 86_400.0),
    WEEK(UnitCategory.TIME, R.string.unit_week, "wk", 604_800.0),

    // Data (Base: Byte, binary 1024)
    BYTE(UnitCategory.DATA, R.string.unit_byte, "B", 1.0),
    KILOBYTE(UnitCategory.DATA, R.string.unit_kb, "KB", 1024.0),
    MEGABYTE(UnitCategory.DATA, R.string.unit_mb, "MB", 1024.0 * 1024.0),
    GIGABYTE(UnitCategory.DATA, R.string.unit_gb, "GB", 1024.0 * 1024.0 * 1024.0),
    TERABYTE(UnitCategory.DATA, R.string.unit_tb, "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0);

    companion object {
        fun unitsForCategory(category: UnitCategory): List<MeasureUnit> {
            return entries.filter { it.category == category }
        }
    }
}

object UnitConverter {
    fun convert(value: Double, from: MeasureUnit, to: MeasureUnit): Double {
        require(from.category == to.category) { "Cannot convert between different categories" }
        if (from == to) return value

        if (from.category == UnitCategory.TEMPERATURE) {
            val celsius = when (from) {
                MeasureUnit.CELSIUS -> value
                MeasureUnit.FAHRENHEIT -> (value - 32.0) * 5.0 / 9.0
                MeasureUnit.KELVIN -> value - 273.15
                else -> value
            }
            return when (to) {
                MeasureUnit.CELSIUS -> celsius
                MeasureUnit.FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
                MeasureUnit.KELVIN -> celsius + 273.15
                else -> celsius
            }
        }

        val inBase = value * from.factorToBase
        return inBase / to.factorToBase
    }
}
