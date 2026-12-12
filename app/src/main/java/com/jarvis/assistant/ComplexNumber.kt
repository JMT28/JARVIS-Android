package com.jarvis.assistant

data class ComplexNumber(
    val real: Double,
    val imaginary: Double
) {

    operator fun plus(other: ComplexNumber): ComplexNumber {
        return ComplexNumber(
            real + other.real,
            imaginary + other.imaginary
        )
    }

    fun pow(exponent: Int): ComplexNumber {
    if (exponent == 0) {
        return ComplexNumber(1.0, 0.0)
    }

    if (exponent < 0) {
        val positivePower = pow(-exponent)

        return ComplexNumber(1.0, 0.0) / positivePower
    }

    var result = ComplexNumber(1.0, 0.0)

    repeat(exponent) {
        result *= this
    }

    return result
    }

    operator fun minus(other: ComplexNumber): ComplexNumber {
        return ComplexNumber(
            real - other.real,
            imaginary - other.imaginary
        )
    }

    operator fun times(other: ComplexNumber): ComplexNumber {
        return ComplexNumber(
            real * other.real - imaginary * other.imaginary,
            real * other.imaginary + imaginary * other.real
        )
    }
    operator fun div(other: ComplexNumber): ComplexNumber {
    val denominator =
        other.real * other.real +
        other.imaginary * other.imaginary

    if (denominator == 0.0) {
        throw ArithmeticException("Divisão por zero.")
    }

    return ComplexNumber(
        real = (real * other.real +
                imaginary * other.imaginary) / denominator,

        imaginary = (imaginary * other.real -
                     real * other.imaginary) / denominator
    )
    }
    fun squareRoot(): ComplexNumber {
    val magnitude = kotlin.math.sqrt(
        real * real + imaginary * imaginary
    )

    val realPart = kotlin.math.sqrt(
        (magnitude + real) / 2
    )

    val imaginaryPart = kotlin.math.sqrt(
        (magnitude - real) / 2
    )

    val signedImaginary = if (imaginary < 0) {
        -imaginaryPart
    } else {
        imaginaryPart
    }

    return ComplexNumber(realPart, signedImaginary)
    }

    fun format(): String {
        if (imaginary == 0.0) return formatNumber(real)

        if (real == 0.0) {
            return "${formatNumber(imaginary)}i"
        }

        val sign = if (imaginary >= 0) " + " else " - "

        return formatNumber(real) +
            sign +
            formatNumber(kotlin.math.abs(imaginary)) + "i"
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }
}
