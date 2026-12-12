package com.jarvis.assistant

data class CalculationRequest(
    val firstNumber: Double,
    val secondNumber: Double,
    val operator: Char
)

object CalculatorCommandParser {

    private val expressionRegex = Regex(
        """^(-?\d+(?:[.,]\d+)?)\s*([+\-*/x×÷])\s*(-?\d+(?:[.,]\d+)?)$"""
    )

    fun parse(message: String): CalculationRequest? {
        var text = message.trim().lowercase()

        text = text
            .removePrefix("quanto é")
            .removePrefix("calcule")
            .trim()
            .removeSuffix("?")
            .trim()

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

        return CalculationRequest(
            firstNumber,
            secondNumber,
            operator
        )
    }
}
