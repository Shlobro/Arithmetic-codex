package com.example.arithmiticpracticecodex.domain

import com.example.arithmiticpracticecodex.model.DifficultyLevel
import com.example.arithmiticpracticecodex.model.GameMode
import com.example.arithmiticpracticecodex.model.Operation
import com.example.arithmiticpracticecodex.model.PracticeQuestion
import com.example.arithmiticpracticecodex.model.PracticeSettings
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

object QuestionGenerator {
    private val fallbackOperations = setOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION, Operation.DIVISION)

    fun generateQuestion(
        settings: PracticeSettings,
        questionIndex: Int,
        comboCount: Int = 0,
        random: Random = Random(System.currentTimeMillis())
    ): PracticeQuestion {
        val operations = settings.operations.ifEmpty { fallbackOperations }
        val range = settings.effectiveRange
        val baseId = System.nanoTime() + questionIndex
        return when (settings.mode) {
            GameMode.Classic -> standardQuestion(baseId, range, operations, settings, random)
            GameMode.Timed -> standardQuestion(baseId, range, operations, settings, random).copy(
                timeLimitSeconds = settings.timeLimitSeconds?.let { max(5, (it / max(1, settings.questionTarget)).coerceAtLeast(6)) },
            )
            GameMode.MissingNumber -> missingNumberQuestion(baseId, range, operations, settings, random)
            GameMode.Survival -> survivalQuestion(baseId, range, operations, settings, comboCount, random)
            GameMode.Lightning -> lightningQuestion(baseId, range, operations, settings, comboCount, random)
        }
    }

    private fun standardQuestion(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        random: Random
    ): PracticeQuestion {
        val op = operations.random(random)
        val (a, b, result, display, hint) = when (op) {
            Operation.ADDITION -> {
                val first = range.random(random)
                val second = range.random(random)
                val total = first + second
                Quintuple(first, second, total, "$first + $second", comboHint(settings.difficulty, op))
            }

            Operation.SUBTRACTION -> {
                val first = range.random(random)
                val second = range.random(random)
                if (!settings.allowNegativeIntermediate && first < second) {
                    return standardQuestion(id, range, operations, settings, random)
                }
                val expression = "$first - $second"
                Quintuple(first, second, first - second, expression, comboHint(settings.difficulty, op))
            }

            Operation.MULTIPLICATION -> {
                val first = range.random(random)
                val second = if (settings.includeMultiplicationAndDivision) range.random(random) else random.nextInt(0, 11)
                val product = first * second
                Quintuple(first, second, product, "$first x $second", comboHint(settings.difficulty, op))
            }

            Operation.DIVISION -> {
                val divisor = randomDivisionDivisor(range, random)
                val quotient = range.random(random).coerceAtLeast(1)
                val dividend = divisor * quotient
                val expression = "$dividend / $divisor"
                Quintuple(dividend, divisor, quotient, expression, "Think about how many times $divisor fits into $dividend")
            }
        }

        return PracticeQuestion(
            id = id,
            prompt = "Solve the expression",
            displayExpression = display,
            correctAnswer = result,
            operations = listOf(op),
            operands = listOf(a, b),
            hint = hint,
            timeLimitSeconds = settings.timePerQuestion(),
            difficultyLevel = settings.difficulty
        )
    }

    private fun missingNumberQuestion(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        random: Random
    ): PracticeQuestion {
        val op = operations.random(random)
        val hideOperandIndex = random.nextBoolean()

        return when (op) {
            Operation.ADDITION -> {
                val a = range.random(random)
                val b = range.random(random)
                val result = a + b
                val expression = if (hideOperandIndex) "__ + $b = $result" else "$a + __ = $result"
                PracticeQuestion(
                    id = id,
                    prompt = "Find the missing number",
                    displayExpression = expression,
                    correctAnswer = if (hideOperandIndex) a else b,
                    operations = listOf(Operation.ADDITION),
                    operands = listOf(a, b, result),
                    missingOperandIndex = if (hideOperandIndex) 0 else 1,
                    hint = "Reverse the operation by subtracting the known value from $result.",
                    timeLimitSeconds = (settings.timePerQuestion()).coerceAtLeast(8),
                    difficultyLevel = settings.difficulty
                )
            }

            Operation.SUBTRACTION -> {
                val result = range.random(random)
                val known = range.random(random)
                val missing = result + known
                val expression = if (hideOperandIndex) "__ - $known = $result" else "$missing - __ = $result"
                PracticeQuestion(
                    id = id,
                    prompt = "Work backwards to recover the blank",
                    displayExpression = expression,
                    correctAnswer = if (hideOperandIndex) missing else known,
                    operations = listOf(Operation.SUBTRACTION),
                    operands = listOf(missing, known, result),
                    missingOperandIndex = if (hideOperandIndex) 0 else 1,
                    hint = "Undo subtraction by adding.",
                    timeLimitSeconds = (settings.timePerQuestion()).coerceAtLeast(8),
                    difficultyLevel = settings.difficulty
                )
            }

            Operation.MULTIPLICATION -> {
                val a = random.nextInt(2, range.last.coerceAtLeast(12))
                val b = random.nextInt(2, range.last.coerceAtLeast(12))
                val product = a * b
                val expression = if (hideOperandIndex) "__ x $b = $product" else "$a x __ = $product"
                PracticeQuestion(
                    id = id,
                    prompt = "Complete the factor",
                    displayExpression = expression,
                    correctAnswer = if (hideOperandIndex) a else b,
                    operations = listOf(Operation.MULTIPLICATION),
                    operands = listOf(a, b, product),
                    missingOperandIndex = if (hideOperandIndex) 0 else 1,
                    hint = "Think of multiplication families or divide $product by the known factor.",
                    timeLimitSeconds = (settings.timePerQuestion()).coerceAtLeast(10),
                    difficultyLevel = settings.difficulty
                )
            }

            Operation.DIVISION -> {
                val divisor = randomDivisionDivisor(range, random)
                val quotient = range.random(random).coerceAtLeast(1)
                val dividend = divisor * quotient
                val expression = if (hideOperandIndex) "__ / $divisor = $quotient" else "$dividend / __ = $quotient"
                PracticeQuestion(
                    id = id,
                    prompt = "Which value completes the equation?",
                    displayExpression = expression,
                    correctAnswer = if (hideOperandIndex) dividend else divisor,
                    operations = listOf(Operation.DIVISION),
                    operands = listOf(dividend, divisor, quotient),
                    missingOperandIndex = if (hideOperandIndex) 0 else 1,
                    hint = "Use inverse operations: multiply $divisor and $quotient.",
                    timeLimitSeconds = (settings.timePerQuestion()).coerceAtLeast(12),
                    difficultyLevel = settings.difficulty
                )
            }
        }
    }

    private fun survivalQuestion(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        comboCount: Int,
        random: Random
    ): PracticeQuestion {
        val rampRange = if (comboCount > 0) {
            val boost = (comboCount / 3) * 5
            IntRange(range.first - boost, range.last + boost)
        } else range
        val adjustedSettings = settings.copy(customRange = rampRange)
        return standardQuestion(id, rampRange, operations, adjustedSettings, random)
    }

    private fun lightningQuestion(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        comboCount: Int,
        random: Random
    ): PracticeQuestion {
        val options = listOf(::patternMultiplyThenAdd, ::patternAddThenMultiply, ::patternSubtractThenMultiply, ::patternStaircase)
        val pattern = options.random(random)
        val question = pattern(id, range, operations, settings, comboCount, random)
        return question.copy(
            timeLimitSeconds = max(10, settings.timePerQuestion() - comboCount.coerceAtMost(5)),
            hint = question.hint ?: "Solve step by step."
        )
    }

    private fun patternMultiplyThenAdd(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        comboCount: Int,
        random: Random
    ): PracticeQuestion {
        val a = range.random(random)
        val b = random.nextInt(2, 11)
        val c = range.random(random)
        val product = a * b
        val total = product + c
        val breakdown = listOf("$a x $b = $product", "$product + $c = $total")
        return PracticeQuestion(
            id = id,
            prompt = "Work the lightning ladder",
            displayExpression = "($a x $b) + $c",
            correctAnswer = total,
            operations = listOf(Operation.MULTIPLICATION, Operation.ADDITION),
            operands = listOf(a, b, c),
            multiStepBreakdown = breakdown,
            hint = "Multiply first, then add the final number.",
            difficultyLevel = settings.difficulty
        )
    }

    private fun patternAddThenMultiply(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        comboCount: Int,
        random: Random
    ): PracticeQuestion {
        val a = range.random(random)
        val b = range.random(random)
        val c = random.nextInt(2, 15)
        val sum = a + b
        val total = sum * c
        val breakdown = listOf("$a + $b = $sum", "$sum x $c = $total")
        return PracticeQuestion(
            id = id,
            prompt = "Finish the ladder",
            displayExpression = "($a + $b) x $c",
            correctAnswer = total,
            operations = listOf(Operation.ADDITION, Operation.MULTIPLICATION),
            operands = listOf(a, b, c),
            multiStepBreakdown = breakdown,
            hint = "Group the parentheses first before multiplying.",
            difficultyLevel = settings.difficulty
        )
    }

    private fun patternSubtractThenMultiply(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        comboCount: Int,
        random: Random
    ): PracticeQuestion {
        val a = range.random(random)
        val b = range.random(random)
        val c = random.nextInt(2, 12)
        if (!settings.allowNegativeIntermediate && a < b) {
            return patternSubtractThenMultiply(id, range, operations, settings, comboCount, random)
        }
        val diff = a - b
        val total = diff * c
        val breakdown = listOf("$a - $b = $diff", "$diff x $c = $total")
        return PracticeQuestion(
            id = id,
            prompt = "Stay focused through each step",
            displayExpression = "($a - $b) x $c",
            correctAnswer = total,
            operations = listOf(Operation.SUBTRACTION, Operation.MULTIPLICATION),
            operands = listOf(a, b, c),
            multiStepBreakdown = breakdown,
            hint = "Subtract before you multiply.",
            difficultyLevel = settings.difficulty
        )
    }

    private fun patternStaircase(
        id: Long,
        range: IntRange,
        operations: Set<Operation>,
        settings: PracticeSettings,
        comboCount: Int,
        random: Random
    ): PracticeQuestion {
        val a = range.random(random)
        val b = range.random(random)
        val c = random.nextInt(2, 9)
        val d = random.nextInt(2, 9)
        val firstStep = a + b
        val secondStep = firstStep * c
        val total = secondStep - d
        val breakdown = listOf(
            "$a + $b = $firstStep",
            "$firstStep x $c = $secondStep",
            "$secondStep - $d = $total"
        )
        return PracticeQuestion(
            id = id,
            prompt = "Climb the staircase",
            displayExpression = "(($a + $b) x $c) - $d",
            correctAnswer = total,
            operations = listOf(Operation.ADDITION, Operation.MULTIPLICATION, Operation.SUBTRACTION),
            operands = listOf(a, b, c, d),
            multiStepBreakdown = breakdown,
            hint = "Keep track of each intermediate result.",
            difficultyLevel = settings.difficulty
        )
    }

    private fun IntRange.random(random: Random): Int {
        if (isEmpty()) return 0
        val start = minOf(first, last)
        val end = max(first, last)
        return random.nextInt(start, end + 1)
    }

    private fun randomDivisionDivisor(range: IntRange, random: Random): Int {
        val positiveRange = max(10, abs(range.last))
        val candidate = random.nextInt(2, positiveRange.coerceAtLeast(3))
        return if (candidate == 0) 2 else candidate
    }

    private data class Quintuple(
        val first: Int,
        val second: Int,
        val result: Int,
        val expression: String,
        val hint: String?
    )

    private fun comboHint(difficulty: DifficultyLevel, operation: Operation): String? = when (operation) {
        Operation.ADDITION -> when (difficulty) {
            DifficultyLevel.FOUNDATION -> "Use friendly numbers or make tens."
            DifficultyLevel.CHALLENGE -> "Look for number bonds that land on multiples of 5 or 10."
            DifficultyLevel.MASTERY -> "Group numbers that cancel each other for quick sums."
        }

        Operation.SUBTRACTION -> when (difficulty) {
            DifficultyLevel.FOUNDATION -> "Count backwards or think of the distance between numbers."
            DifficultyLevel.CHALLENGE -> "Break the second number to subtract in chunks."
            DifficultyLevel.MASTERY -> "Flip to addition: what pairs with the result to get the first number?"
        }

        Operation.MULTIPLICATION -> when (difficulty) {
            DifficultyLevel.FOUNDATION -> "Use arrays or repeated addition."
            DifficultyLevel.CHALLENGE -> "Split into tens and ones to multiply."
            DifficultyLevel.MASTERY -> "Leverage distributive property for speed."
        }

        Operation.DIVISION -> when (difficulty) {
            DifficultyLevel.FOUNDATION -> "How many equal groups fit in the total?"
            DifficultyLevel.CHALLENGE -> "Think multiplication facts in reverse."
            DifficultyLevel.MASTERY -> "Break the dividend into friendly chunks you can divide in your head."
        }
    }
    private fun PracticeSettings.timePerQuestion(): Int = perQuestionTimeLimitSeconds ?: difficulty.baseTimePerQuestionSeconds
}
