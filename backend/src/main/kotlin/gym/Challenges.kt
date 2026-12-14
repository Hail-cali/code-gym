package gym

enum class Category { PATTERN, SYSTEM_DESIGN }
enum class Difficulty { BEGINNER, INTERMEDIATE, ADVANCED }

data class Challenge(
    val id: String,
    val category: Category,
    val difficulty: Difficulty,
    val title: String,
    val pattern: String,
    val minutes: Int,
    val description: String,
    val requirements: List<String>,
    val notes: String,
    val hint: String = "",
    val revision: Int = 1
) {
    init {
        require(id.matches(Regex("[a-z][a-z0-9-]*"))) { "Invalid challenge ID: $id" }
        require(minutes > 0 && requirements.isNotEmpty()) { "Incomplete challenge: $id" }
    }
}

data class Exercise(val challenge: Challenge, val starter: String)
data class Submission(val source: String)
data class Solution(val source: String, val notes: String)
data class RunResult(val status: String, val output: String)

fun interface SubmissionRunner {
    fun run(source: String, tests: String): RunResult
}
