package gym

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import org.springframework.http.HttpStatus

data class Challenge(val id: String, val title: String, val pattern: String, val minutes: Int, val description: String, val requirements: List<String>, val notes: String, val hint: String = "")
data class Exercise(val challenge: Challenge, val starter: String)
data class Submission(val source: String)
data class Solution(val source: String, val notes: String)

@Service
class ChallengeBank(mapper: ObjectMapper) {
    private val suite = ClassPathResource("challenges/Suite.kt").inputStream.bufferedReader().use { it.readText() }
    fun tests(id: String) = read(id, "Tests.kt") + "\n" + suite
    val challenges: List<Challenge> = ClassPathResource("challenges/index.json").inputStream.use { mapper.readValue(it) }
    fun get(id: String): Challenge = challenges.firstOrNull { it.id == id }
        ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown challenge")
    fun read(id: String, name: String): String {
        get(id)
        return ClassPathResource("challenges/$id/$name").inputStream.bufferedReader().use { it.readText() }
    }
}

@RestController
@RequestMapping("/api/challenges")
class ChallengeController(private val bank: ChallengeBank, private val runner: DockerRunner) {
    @GetMapping
    fun list() = bank.challenges
    @GetMapping("/{id}")
    fun exercise(@PathVariable id: String) = Exercise(bank.get(id), bank.read(id, "Starter.kt"))
    @GetMapping("/{id}/solution")
    fun solution(@PathVariable id: String) = Solution(bank.read(id, "Solution.kt"), bank.get(id).notes)
    @PostMapping("/{id}/run")
    fun run(@PathVariable id: String, @RequestBody request: Submission): RunResult {
        if (request.source.toByteArray(Charsets.UTF_8).size > 32_768)
            throw ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Source exceeds 32 KiB")
        return runner.run(request.source, bank.tests(id))
    }
}
