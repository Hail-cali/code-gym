fun main() = suite(
    "Replay original receipt" to {
        var calls = 0
        val service = PaymentService { "$it-${++calls}" }
        repeat(2) { check(service.pay("a", 50) == "50-1") }
        check(service.pay("b", 50) == "50-2")
        check(service.pay("a", 50) == "50-1" && calls == 2)
    },
    "Reject conflicting payload before charge" to {
        var calls = 0
        val service = PaymentService { (++calls).toString() }
        service.pay("a", 1)
        val error = runCatching { service.pay("a", 2) }.exceptionOrNull()
        check(error is IllegalArgumentException && calls == 1)
        check(service.pay("a", 1) == "1")
    },
    "Retry after failure" to {
        var calls = 0
        val failure = Exception()
        val service = PaymentService { if (++calls == 1) throw failure else "ok" }
        check(runCatching { service.pay("a", 1) }.exceptionOrNull() === failure)
        check(service.pay("a", 1) == "ok")
    }
)
