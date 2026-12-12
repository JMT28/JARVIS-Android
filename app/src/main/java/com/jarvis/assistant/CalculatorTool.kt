package com.jarvis.assistant

import kotlin.math.pow
import kotlin.math.sqrt

object CalculatorTool {

    fun calculate(
        firstNumber: Double,
        secondNumber: Double,
        operator: Char
    ): String {

        val result = when (operator) {
            '+' -> firstNumber + secondNumber
            '-' -> firstNumber - secondNumber
            '*' -> firstNumber * secondNumber
            '/' -> {
                if (secondNumber == 0.0) {
                    return "Não é possível dividir por zero."
                }
                firstNumber / secondNumber
            }
            '%' -> (firstNumber / 100) * secondNumber
            '^' -> firstNumber.pow(secondNumber)

            '√' -> sqrt(firstNumber)
            }

            else -> return "Operação não reconhecida."
        }

        if (!result.isFinite()) {
            return "Não foi possível calcular esse resultado."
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
