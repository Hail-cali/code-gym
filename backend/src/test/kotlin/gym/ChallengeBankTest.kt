package gym

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.web.server.ResponseStatusException

class ChallengeBankTest {
    private val bank = ChallengeBank(jacksonObjectMapper())

    @Test fun catalogueHasUniqueIdsAndRunnableResources() {
        val ids = bank.challenges.map { it.id }
        assertTrue(ids.isNotEmpty())
        assertEquals(ids.size, ids.toSet().size)
        for (id in ids) {
            assertTrue(id.matches(Regex("[a-z][a-z0-9-]*")))
            assertNotEquals(bank.exercise(id).starter, bank.solution(id).source)
            assertTrue(bank.tests(id).contains("fun main("))
            assertEquals(1, Regex("fun suite\\(").findAll(bank.tests(id)).count())
        }
    }

    @Test fun rejectsUnknownExercisesBeforeReadingResources() {
        assertThrows(UnknownChallenge::class.java) { bank.tests("../unknown") }
    }

    @Test fun systemDesignCoversEveryDifficulty() {
        val levels = bank.challenges.filter { it.category == Category.SYSTEM_DESIGN }
            .map { it.difficulty }.toSet()
        assertEquals(Difficulty.entries.toSet(), levels)
    }

    @Test fun limitsUtf8BytesBeforeInvokingRunner() {
        val controller = ChallengeController(bank) { source, tests ->
            assertEquals(bank.tests("strategy"), tests)
            RunResult("PASSED", source)
        }
        val limit = "한".repeat(10922) + "ab"
        assertEquals(limit, controller.run("strategy", Submission(limit)).output)
        val error = assertThrows(ResponseStatusException::class.java) {
            controller.run("strategy", Submission(limit + "x"))
        }
        assertEquals(413, error.statusCode.value())
    }
}
