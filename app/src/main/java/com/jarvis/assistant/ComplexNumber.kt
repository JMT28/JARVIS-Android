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
