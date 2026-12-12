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
            assertNotEquals(bank.read(id, "Starter.kt"), bank.read(id, "Solution.kt"))
            assertTrue(bank.tests(id).contains("fun main("))
            assertEquals(1, Regex("fun suite\\(").findAll(bank.tests(id)).count())
        }
    }

    @Test fun rejectsUnknownExercisesBeforeReadingResources() {
        val error = assertThrows(ResponseStatusException::class.java) { bank.tests("../unknown") }
        assertEquals(404, error.statusCode.value())
    }
}
