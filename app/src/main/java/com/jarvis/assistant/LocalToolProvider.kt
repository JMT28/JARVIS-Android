
package com.jarvis.assistant

class LocalToolProvider {

    suspend fun execute(
    message: String,
    reminderHandler: ReminderCommandHandler? = null
): String? {

        val text = message.trim().lowercase()

        reminderHandler?.handle(message)?.let {
    return it
        }

        val calculationText = text
            .removePrefix("calcule")
            .removePrefix("quanto é")
            .removePrefix("quanto e")
            .trim()

        // Potências complexas
        val complexPower =
            ComplexNumberCommandParser.parsePower(calculationText)

        if (complexPower != null) {
            return try {
                val result = complexPower.first.pow(complexPower.second)
                "O resultado é ${result.format()}."
            } catch (e: ArithmeticException) {
                "Não é possível calcular essa potência."
            }
        }

        // Operações complexas
        val complexCalculation =
            ComplexNumberCommandParser.parse(calculationText)

        if (complexCalculation != null) {

            val result = when (complexCalculation.operator) {

                '+' -> complexCalculation.firstNumber +
                    complexCalculation.secondNumber

                '-' -> complexCalculation.firstNumber -
                    complexCalculation.secondNumber

                '*' -> complexCalculation.firstNumber *
                    complexCalculation.secondNumber

                '/' -> {
                    try {
                        complexCalculation.firstNumber /
                            complexCalculation.secondNumber
                    } catch (e: ArithmeticException) {
                        return "Não é possível dividir por zero."
                    }
                }

                else -> return null
            }

            return "O resultado é ${result.format()}."
        }

        // Data e hora
        return when {

            text.contains("que horas são") ||
            text.contains("que horas sao") ->
                DateTimeTool.getCurrentTime()

            text.contains("que dia é hoje") ||
            text.contains("que dia e hoje") ->
                DateTimeTool.getCurrentDate()

            // Calculadora convencional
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
