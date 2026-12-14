class CircuitBreaker(
    private val threshold: Int,
    private val cooldownMs: Long,
    private val now: () -> Long
) {
    private sealed interface State {
        data class Closed(val failures: Int) : State
        data class Open(val since: Long) : State
    }

    private var state: State = State.Closed(0)

    init {
        require(threshold > 0 && cooldownMs > 0)
    }

    fun <T> call(request: () -> T): T {
        val current = state
        if (current is State.Open) {
            check(now() - current.since >= cooldownMs) { "Circuit open" }
            // This sequential call is the half-open probe.
        }

        return runCatching(request)
            .onSuccess { state = State.Closed(0) }
            .onFailure { if (it is Exception) state = afterFailure(current) }
            .getOrThrow()
    }

    private fun afterFailure(previous: State): State = when (previous) {
        is State.Closed -> {
            val failures = previous.failures + 1
            if (failures >= threshold) State.Open(now()) else State.Closed(failures)
        }
        is State.Open -> State.Open(now())
    }
}
