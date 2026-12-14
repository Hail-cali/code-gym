fun main() = suite(
    "Record after each successful send" to {
        val events = mutableListOf<String>()
        val sender = MeteredSender(Sender { events.add(it) }) { events.add("success") }
        sender.send("a")
        sender.send("b")
        check(events == listOf("a", "success", "b", "success"))
    },
    "Skip failed sends" to {
        var count = 0
        var calls = 0
        val failure = IllegalStateException("down")
        val sender = MeteredSender(Sender { calls++; throw failure }) { count++ }
        check(runCatching { sender.send("hello") }.exceptionOrNull() === failure)
        check(count == 0 && calls == 1)
    },
    "Nested decorators" to {
        val events = mutableListOf<String>()
        val inner = MeteredSender(Sender { events.add(it) }) { events.add("inner") }
        MeteredSender(inner) { events.add("outer") }.send("x")
        check(events == listOf("x", "inner", "outer"))
    }
)
