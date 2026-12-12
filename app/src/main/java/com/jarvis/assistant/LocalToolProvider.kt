package com.jarvis.assistant

class LocalToolProvider {

    fun execute(message: String): String? {

        val text = message.trim().lowercase()

        return when {
            text.contains("que horas são") ||
            text.contains("que horas sao") ->
                DateTimeTool.getCurrentTime()

            text.contains("que dia é hoje") ||
            text.contains("que dia e hoje") ->
                DateTimeTool.getCurrentDate()

            else -> {
                val calculation =
                    CalculatorCommandParser.parse(message)
                        ?: return null

                CalculatorTool.calculate(
                    firstNumber = calculation.firstNumber,
                    secondNumber = calculation.secondNumber,
                    operator = calculation.operator
                )
            }
        }
    }
}
