fun main() = suite(
    "Replay original receipt" to {
        var calls = 0
        val service = PaymentService { key, amount -> "$key-$amount-${++calls}" }
        repeat(2) { check(service.pay("a", 50) == "a-50-1") }
        check(service.pay("b", 50) == "b-50-2")
        check(service.pay("a", 50) == "a-50-1" && calls == 2)
    },
    "Reject conflicting payload before charge" to {
        var calls = 0
        val service = PaymentService { _, _ -> (++calls).toString() }
        service.pay("a", 1)
        val error = runCatching { service.pay("a", 2) }.exceptionOrNull()
        check(error is IllegalArgumentException && calls == 1)
        check(service.pay("a", 1) == "1")
    },
    "Retry after failure" to {
        var calls = 0
        val failure = Exception()
        val service = PaymentService { key, amount ->
            check(key == "a" && amount == 1L)
            if (++calls == 1) throw failure else "ok"
        }
        check(runCatching { service.pay("a", 1) }.exceptionOrNull() === failure)
        repeat(2) { check(service.pay("a", 1) == "ok") }
        check(calls == 2)
    }
)
