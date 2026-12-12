fun main() = suite(
    "Delegate exactly once" to { val sent = mutableListOf<String>(); var count = 0; MeteredSender(Sender { sent.add(it) }) { count++ }.send("hello"); check(sent == listOf("hello") && count == 1) },
    "Failure propagation" to { var count = 0; val failure = IllegalStateException("down"); val thrown = runCatching { MeteredSender(Sender { throw failure }) { count++ }.send("hello") }.exceptionOrNull(); check(thrown === failure && count == 0) },
    "Composable" to { var count = 0; MeteredSender(MeteredSender(Sender {}) { count++ }) { count++ }.send("x"); check(count == 2) }
)
