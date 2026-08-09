package com.example.data

enum class UnitCategory(val displayName: String, val icon: String) {
    LENGTH("Length", "📏"),
    MASS("Mass & Weight", "⚖️"),
    TEMPERATURE("Temperature", "🌡️"),
    AREA("Area", "📐"),
    VOLUME("Volume", "🧪"),
    SPEED("Speed", "🚀"),
    PRESSURE("Pressure", "⏲️"),
    ENERGY("Energy", "⚡"),
    POWER("Power", "💡"),
    DIGITAL("Digital Data", "💾"),
    ANGLE("Angle", "📐"),
    TIME("Time", "⏱️")
}

data class ConversionUnit(
    val name: String,
    val symbol: String,
    val factorToBase: Double = 1.0, // base unit value = val * factorToBase
    val category: UnitCategory
)

object UnitConverterEngine {

    val UNITS_MAP: Map<UnitCategory, List<ConversionUnit>> = mapOf(
        UnitCategory.LENGTH to listOf(
            ConversionUnit("Meter", "m", 1.0, UnitCategory.LENGTH),
            ConversionUnit("Kilometer", "km", 1000.0, UnitCategory.LENGTH),
            ConversionUnit("Centimeter", "cm", 0.01, UnitCategory.LENGTH),
            ConversionUnit("Millimeter", "mm", 0.001, UnitCategory.LENGTH),
            ConversionUnit("Mile", "mi", 1609.344, UnitCategory.LENGTH),
            ConversionUnit("Yard", "yd", 0.9144, UnitCategory.LENGTH),
            ConversionUnit("Foot", "ft", 0.3048, UnitCategory.LENGTH),
            ConversionUnit("Inch", "in", 0.0254, UnitCategory.LENGTH),
            ConversionUnit("Nautical Mile", "NM", 1852.0, UnitCategory.LENGTH)
        ),
        UnitCategory.MASS to listOf(
            ConversionUnit("Kilogram", "kg", 1.0, UnitCategory.MASS),
            ConversionUnit("Gram", "g", 0.001, UnitCategory.MASS),
            ConversionUnit("Milligram", "mg", 0.000001, UnitCategory.MASS),
            ConversionUnit("Metric Ton", "t", 1000.0, UnitCategory.MASS),
            ConversionUnit("Pound", "lb", 0.45359237, UnitCategory.MASS),
            ConversionUnit("Ounce", "oz", 0.028349523125, UnitCategory.MASS),
            ConversionUnit("Stone", "st", 6.35029318, UnitCategory.MASS)
        ),
        UnitCategory.TEMPERATURE to listOf(
            ConversionUnit("Celsius", "°C", 1.0, UnitCategory.TEMPERATURE),
            ConversionUnit("Fahrenheit", "°F", 1.0, UnitCategory.TEMPERATURE),
            ConversionUnit("Kelvin", "K", 1.0, UnitCategory.TEMPERATURE)
        ),
        UnitCategory.AREA to listOf(
            ConversionUnit("Square Meter", "m²", 1.0, UnitCategory.AREA),
            ConversionUnit("Square Kilometer", "km²", 1000000.0, UnitCategory.AREA),
            ConversionUnit("Square Centimeter", "cm²", 0.0001, UnitCategory.AREA),
            ConversionUnit("Hectare", "ha", 10000.0, UnitCategory.AREA),
            ConversionUnit("Acre", "ac", 4046.8564224, UnitCategory.AREA),
            ConversionUnit("Square Foot", "sq ft", 0.09290304, UnitCategory.AREA),
            ConversionUnit("Square Inch", "sq in", 0.00064516, UnitCategory.AREA)
        ),
        UnitCategory.VOLUME to listOf(
            ConversionUnit("Liter", "L", 0.001, UnitCategory.VOLUME), // Base: m³
            ConversionUnit("Milliliter", "mL", 0.000001, UnitCategory.VOLUME),
            ConversionUnit("Cubic Meter", "m³", 1.0, UnitCategory.VOLUME),
            ConversionUnit("Gallon (US)", "gal", 0.003785411784, UnitCategory.VOLUME),
            ConversionUnit("Quart (US)", "qt", 0.000946352946, UnitCategory.VOLUME),
            ConversionUnit("Pint (US)", "pt", 0.000473176473, UnitCategory.VOLUME),
            ConversionUnit("Cup (US)", "cup", 0.0002365882365, UnitCategory.VOLUME),
            ConversionUnit("Fluid Ounce (US)", "fl oz", 0.00002957352956, UnitCategory.VOLUME)
        ),
        UnitCategory.SPEED to listOf(
            ConversionUnit("Meter/second", "m/s", 1.0, UnitCategory.SPEED),
            ConversionUnit("Kilometer/hour", "km/h", 0.2777777778, UnitCategory.SPEED),
            ConversionUnit("Mile/hour", "mph", 0.44704, UnitCategory.SPEED),
            ConversionUnit("Knot", "kn", 0.5144444444, UnitCategory.SPEED),
            ConversionUnit("Foot/second", "ft/s", 0.3048, UnitCategory.SPEED)
        ),
        UnitCategory.PRESSURE to listOf(
            ConversionUnit("Pascal", "Pa", 1.0, UnitCategory.PRESSURE),
            ConversionUnit("Kilopascal", "kPa", 1000.0, UnitCategory.PRESSURE),
            ConversionUnit("Bar", "bar", 100000.0, UnitCategory.PRESSURE),
            ConversionUnit("PSI", "psi", 6894.757293, UnitCategory.PRESSURE),
            ConversionUnit("Standard Atmosphere", "atm", 101325.0, UnitCategory.PRESSURE)
        ),
        UnitCategory.ENERGY to listOf(
            ConversionUnit("Joule", "J", 1.0, UnitCategory.ENERGY),
            ConversionUnit("Kilojoule", "kJ", 1000.0, UnitCategory.ENERGY),
            ConversionUnit("Calorie", "cal", 4.184, UnitCategory.ENERGY),
            ConversionUnit("Kilocalorie", "kcal", 4184.0, UnitCategory.ENERGY),
            ConversionUnit("Watt-hour", "Wh", 3600.0, UnitCategory.ENERGY),
            ConversionUnit("Kilowatt-hour", "kWh", 3600000.0, UnitCategory.ENERGY),
            ConversionUnit("Electronvolt", "eV", 1.602176634e-19, UnitCategory.ENERGY)
        ),
        UnitCategory.POWER to listOf(
            ConversionUnit("Watt", "W", 1.0, UnitCategory.POWER),
            ConversionUnit("Kilowatt", "kW", 1000.0, UnitCategory.POWER),
            ConversionUnit("Megawatt", "MW", 1000000.0, UnitCategory.POWER),
            ConversionUnit("Horsepower", "hp", 745.69987158, UnitCategory.POWER)
        ),
        UnitCategory.DIGITAL to listOf(
            ConversionUnit("Byte", "B", 1.0, UnitCategory.DIGITAL),
            ConversionUnit("Bit", "b", 0.125, UnitCategory.DIGITAL),
            ConversionUnit("Kilobyte", "KB", 1024.0, UnitCategory.DIGITAL),
            ConversionUnit("Megabyte", "MB", 1048576.0, UnitCategory.DIGITAL),
            ConversionUnit("Gigabyte", "GB", 1073741824.0, UnitCategory.DIGITAL),
            ConversionUnit("Terabyte", "TB", 1099511627776.0, UnitCategory.DIGITAL)
        ),
        UnitCategory.ANGLE to listOf(
            ConversionUnit("Degree", "°", 1.0, UnitCategory.ANGLE),
            ConversionUnit("Radian", "rad", 57.295779513, UnitCategory.ANGLE),
            ConversionUnit("Gradian", "grad", 0.9, UnitCategory.ANGLE),
            ConversionUnit("Arcminute", "'", 1.0 / 60.0, UnitCategory.ANGLE),
            ConversionUnit("Arcsecond", "\"", 1.0 / 3600.0, UnitCategory.ANGLE)
        ),
        UnitCategory.TIME to listOf(
            ConversionUnit("Second", "s", 1.0, UnitCategory.TIME),
            ConversionUnit("Minute", "min", 60.0, UnitCategory.TIME),
            ConversionUnit("Hour", "h", 3600.0, UnitCategory.TIME),
            ConversionUnit("Day", "d", 86400.0, UnitCategory.TIME),
            ConversionUnit("Week", "wk", 604800.0, UnitCategory.TIME),
            ConversionUnit("Month", "mo", 2629746.0, UnitCategory.TIME),
            ConversionUnit("Year", "yr", 31557600.0, UnitCategory.TIME)
        )
    )

    fun convert(value: Double, from: ConversionUnit, to: ConversionUnit): Double {
        if (from.category != to.category) return 0.0
        if (from.name == to.name) return value

        if (from.category == UnitCategory.TEMPERATURE) {
            // Convert to Celsius first
            val celsius = when (from.name) {
                "Celsius" -> value
                "Fahrenheit" -> (value - 32.0) * 5.0 / 9.0
                "Kelvin" -> value - 273.15
                else -> value
            }
            // Convert Celsius to destination
            return when (to.name) {
                "Celsius" -> celsius
                "Fahrenheit" -> celsius * 9.0 / 5.0 + 32.0
                "Kelvin" -> celsius + 273.15
                else -> celsius
            }
        }

        // Standard multiplicative factor conversion
        val baseValue = value * from.factorToBase
        return baseValue / to.factorToBase
    }

    fun getFormula(from: ConversionUnit, to: ConversionUnit): String {
        if (from.category == UnitCategory.TEMPERATURE) {
            return when {
                from.name == "Celsius" && to.name == "Fahrenheit" -> "°F = °C × 9/5 + 32"
                from.name == "Fahrenheit" && to.name == "Celsius" -> "°C = (°F - 32) × 5/9"
                from.name == "Celsius" && to.name == "Kelvin" -> "K = °C + 273.15"
                from.name == "Kelvin" && to.name == "Celsius" -> "°C = K - 273.15"
                from.name == "Fahrenheit" && to.name == "Kelvin" -> "K = (°F - 32) × 5/9 + 273.15"
                from.name == "Kelvin" && to.name == "Fahrenheit" -> "°F = (K - 273.15) × 9/5 + 32"
                else -> "1 ${from.symbol} = 1 ${to.symbol}"
            }
        }
        val ratio = from.factorToBase / to.factorToBase
        val formattedRatio = com.example.math.MathEvaluator.formatResult(ratio)
        return "1 ${from.symbol} = $formattedRatio ${to.symbol}"
    }
}
