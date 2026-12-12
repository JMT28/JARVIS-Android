package com.jarvis.assistant

data class ComplexCalculationRequest(
    val firstNumber: ComplexNumber,
    val secondNumber: ComplexNumber,
    val operator: Char
)

object ComplexNumberCommandParser {

    private val number = """-?\d+(?:[.,]\d+)?"""
    private val component = """\(\s*($number)\s*([+-])\s*($number)i\s*\)"""

    private val expressionRegex = Regex(
        """^$component\s*([+*/-])\s*$component$"""
    )
    private val powerRegex = Regex(
    """^\(\s*(-?\d+(?:[.,]\d+)?)\s*([+-])\s*(\d+(?:[.,]\d+)?)i\s*\)\s*\^\s*(-?\d+)$"""
)

fun parsePower(message: String): Pair<ComplexNumber, Int>? {
    val match = powerRegex.matchEntire(message.trim().lowercase())
        ?: return null

    fun decimal(value: String): Double? =
        value.replace(',', '.').toDoubleOrNull()

    val real = decimal(match.groupValues[1]) ?: return null
    val imaginary = decimal(match.groupValues[3]) ?: return null
    val sign = match.groupValues[2]
    val exponent = match.groupValues[4].toIntOrNull() ?: return null

    if (exponent !in -100..100) return null

    val base = ComplexNumber(
        real,
        if (sign == "-") -imaginary else imaginary
    )

    return Pair(base, exponent)
}

    fun parse(message: String): ComplexCalculationRequest? {
        val text = message.trim().lowercase()
        val match = expressionRegex.matchEntire(text)
            ?: return null

        fun decimal(value: String): Double? =
            value.replace(',', '.').toDoubleOrNull()

        val firstReal = decimal(match.groupValues[1]) ?: return null
        val firstImaginary = decimal(match.groupValues[3]) ?: return null
        val firstImaginarySign = match.groupValues[2]

        val operator = match.groupValues[4][0]

        val secondReal = decimal(match.groupValues[5]) ?: return null
        val secondImaginary = decimal(match.groupValues[7]) ?: return null
        val secondImaginarySign = match.groupValues[6]

        return ComplexCalculationRequest(
            firstNumber = ComplexNumber(
                firstReal,
                if (firstImaginarySign == "-") -firstImaginary else firstImaginary
            ),
            secondNumber = ComplexNumber(
                secondReal,
                if (secondImaginarySign == "-") -secondImaginary else secondImaginary
            ),
            operator = operator
        )
    }
}
