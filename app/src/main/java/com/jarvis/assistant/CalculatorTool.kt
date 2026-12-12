package com.jarvis.assistant

object CalculatorTool {

    fun calculate(
        firstNumber: Double,
        secondNumber: Double,
        operator: Char
    ): String {

        val result = when (operator) {
            '+' -> firstNumber + secondNumber
            '-' -> firstNumber - secondNumber
            '%' -> (firstNumber / 100) * secondNumber
            '*' -> firstNumber * secondNumber
            '/' -> {
                if (secondNumber == 0.0) {
                    return "Não é possível dividir por zero."
                }
                firstNumber / secondNumber
            }
            else -> return "Operação não reconhecida."
        }

        return "O resultado é ${formatResult(result)}."
    }

    private fun formatResult(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }
}
