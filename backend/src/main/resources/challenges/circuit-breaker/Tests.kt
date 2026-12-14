private fun CircuitBreaker.failRequest() {
    val failure = Exception()
    check(runCatching { call { throw failure } }.exceptionOrNull() === failure)
}

private fun CircuitBreaker.expectBlocked() {
    var called = false
    val error = runCatching { call { called = true } }.exceptionOrNull()
    check(!called && error is IllegalStateException)
}

fun main() = suite(
    "Only Exception counts and null is success" to {
        var time = 0L
        val breaker = CircuitBreaker(1, 5) { time }
        val fatal = AssertionError()
        check(runCatching { breaker.call { throw fatal } }.exceptionOrNull() === fatal)
        breaker.failRequest()
        breaker.expectBlocked()
        time = 5
        check(breaker.call<String?> { null } == null)
        check(breaker.call { 1 } == 1)
    },
    "Validate limits" to {
        for ((limit, delay) in listOf(0 to 1L, 1 to 0L, -1 to 1L, 1 to -1L)) {
            val result = runCatching { CircuitBreaker(limit, delay) { 0L } }
            check(result.exceptionOrNull() is IllegalArgumentException)
        }
    },
    "Only consecutive failures count" to {
        val breaker = CircuitBreaker(2, 10) { 0L }
        breaker.failRequest()
        check(breaker.call { 42 } == 42)
        breaker.failRequest()
        check(breaker.call { "ok" } == "ok")
    },
    "Cooldown and failed probe" to {
        var time = 0L
        val breaker = CircuitBreaker(2, 10) { time }
        breaker.failRequest()
        time = 3
        breaker.failRequest()
        time = 12
        breaker.expectBlocked()
        time = 13
        breaker.failRequest()
        time = 22
        breaker.expectBlocked()
        time = 23
        check(breaker.call { true })
        breaker.failRequest()
        check(breaker.call { true })
    }
)
