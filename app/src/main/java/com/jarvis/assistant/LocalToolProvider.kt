package com.jarvis.assistant

class LocalToolProvider {

    fun execute(message: String): String? {

        val calculation = CalculatorCommandParser.parse(message)
            ?: return null

        return CalculatorTool.calculate(
            firstNumber = calculation.firstNumber,
            secondNumber = calculation.secondNumber,
            operator = calculation.operator
        )
    }
}
