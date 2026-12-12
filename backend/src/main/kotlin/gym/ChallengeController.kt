package gym

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

private const val MAX_SOURCE_BYTES = 32 * 1024

@RestController
@RequestMapping("/api/challenges")
class ChallengeController(
    private val bank: ChallengeBank,
    private val runner: SubmissionRunner
) {
    @GetMapping
    fun list() = bank.challenges

    @GetMapping("/{id}")
    fun exercise(@PathVariable id: String) = bank.exercise(id)

    @GetMapping("/{id}/solution")
    fun solution(@PathVariable id: String) = bank.solution(id)

    @PostMapping("/{id}/run")
    fun run(@PathVariable id: String, @RequestBody request: Submission): RunResult {
        if (request.source.toByteArray().size > MAX_SOURCE_BYTES) {
            throw ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Source exceeds 32 KiB")
        }
        return runner.run(request.source, bank.tests(id))
    }

    @ExceptionHandler(UnknownChallenge::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun unknownChallenge() = mapOf("message" to "Unknown challenge")
}
