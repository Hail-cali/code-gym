package gym

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service

class UnknownChallenge(id: String) : NoSuchElementException(id)

@Service
class ChallengeBank(mapper: ObjectMapper) {
    private data class Entry(val exercise: Exercise, val solution: Solution, val tests: String)

    val challenges: List<Challenge> = mapper.readValue(resource("index.json"))
    private val suite = resource("Suite.kt")
    private val entries = challenges.associate { challenge ->
        val id = challenge.id
        id to Entry(
            Exercise(challenge, resource("$id/Starter.kt")),
            Solution(resource("$id/Solution.kt"), challenge.notes),
            resource("$id/Tests.kt") + "\n" + suite
        )
    }

    init {
        require(entries.isNotEmpty() && entries.size == challenges.size) {
            "Expected a nonempty catalogue with unique IDs"
        }
    }

    fun exercise(id: String) = entry(id).exercise
    fun solution(id: String) = entry(id).solution
    fun tests(id: String) = entry(id).tests

    private fun entry(id: String) = entries[id] ?: throw UnknownChallenge(id)

    private fun resource(path: String) = ClassPathResource("challenges/$path")
        .inputStream.bufferedReader().use { it.readText() }
}
