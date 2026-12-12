package com.jarvis.assistant

data class CalculationRequest(
    val firstNumber: Double,
    val secondNumber: Double,
    val operator: Char
)

object CalculatorCommandParser {

    private val expressionRegex = Regex(
        """^(-?\d+(?:[.,]\d+)?)\s*([+\-*/x×÷^])\s*(-?\d+(?:[.,]\d+)?)$"""
    )

    private val percentageRegex = Regex(
        """^(-?\d+(?:[.,]\d+)?)\s*%\s*de\s*(-?\d+(?:[.,]\d+)?)$"""
    )

    private val rootRegex = Regex(
        """^raiz(?: quadrada)? de\s*(-?\d+(?:[.,]\d+)?)$"""
    )

    private val powerTextRegex = Regex(
        """^(-?\d+(?:[.,]\d+)?)\s+elevado a\s*(-?\d+(?:[.,]\d+)?)$"""
    )

    fun parse(message: String): CalculationRequest? {
        var text = message.trim().lowercase()

        text = text
            .removePrefix("quanto é")
            .removePrefix("quanto e")
            .removePrefix("calcule")
            .trim()
            .removeSuffix("?")
            .trim()

        val rootMatch = rootRegex.matchEntire(text)

        if (rootMatch != null) {
            val number = rootMatch.groupValues[1]
                .replace(',', '.')
                .toDoubleOrNull() ?: return null

            return CalculationRequest(number, 0.0, '√')
        }

        val powerTextMatch = powerTextRegex.matchEntire(text)

        if (powerTextMatch != null) {
            val base = powerTextMatch.groupValues[1]
                .replace(',', '.')
                .toDoubleOrNull() ?: return null

            val exponent = powerTextMatch.groupValues[2]
                .replace(',', '.')
                .toDoubleOrNull() ?: return null

            return CalculationRequest(base, exponent, '^')
        }

        val percentageMatch = percentageRegex.matchEntire(text)

        if (percentageMatch != null) {
            val percentage = percentageMatch.groupValues[1]
                .replace(',', '.')
                .toDoubleOrNull() ?: return null

            val value = percentageMatch.groupValues[2]
                .replace(',', '.')
                .toDoubleOrNull() ?: return null

            return CalculationRequest(percentage, value, '%')
        }

        val match = expressionRegex.matchEntire(text)
            ?: return null

        val firstNumber = match.groupValues[1]
            .replace(',', '.')
            .toDoubleOrNull() ?: return null

        val operator = when (match.groupValues[2]) {
            "x", "×" -> '*'
            "÷" -> '/'
            else -> match.groupValues[2][0]
        }

        val secondNumber = match.groupValues[3]
            .replace(',', '.')
            .toDoubleOrNull() ?: return null

        return CalculationRequest(firstNumber, secondNumber, operator)
    }
}
