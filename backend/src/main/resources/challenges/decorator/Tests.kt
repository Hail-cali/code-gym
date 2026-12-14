fun main() = suite(
    "One request includes two waits and three attempts" to {
        var time = 50L
        val events = mutableListOf<String>()
        val attempts = mutableListOf<Metric>()
        val requests = mutableListOf<Metric>()
        val sender = delivery(Sender {
            events.add(it)
            time += 7
            if (attempts.size < 2) throw TemporaryFailure()
        }, { events.add("wait $it"); time += it }, { time }, { attempts.add(it) }, { requests.add(it) })
        sender.send("a")
        sender.send("b")
        check(events == listOf("a", "wait 100", "a", "wait 200", "a", "b"))
        check(attempts == listOf(false, false, true, true).map { Metric(it, 7) })
        check(requests == listOf(Metric(true, 321), Metric(true, 7)))
    },
    "Capped backoff resets on each send and preserves last failure" to {
        val waits = mutableListOf<Long>()
        val failures = mutableListOf<TemporaryFailure>()
        val sender = Sender { throw TemporaryFailure().also { failures.add(it) } }
            .retrying(6) { waits.add(it) }
        repeat(2) {
            val thrown = runCatching { sender.send("a") }.exceptionOrNull()
            check(thrown === failures.last())
        }
        val expected = listOf(100L, 200L, 400L, 800L, 800L)
        check(waits == expected + expected && failures.size == 12)
    },
    "Permanent failure and broken metrics" to {
        val failure = IllegalArgumentException()
        var sends = 0
        val metrics = mutableListOf<Metric>()
        val record: (Metric) -> Unit = { metrics.add(it); throw TemporaryFailure() }
        val sender = delivery(Sender { sends++; if (it == "bad") throw failure },
            { error("unexpected retry") }, { 0L }, record, record)
        check(runCatching { sender.send("bad") }.exceptionOrNull() === failure)
        sender.send("ok")
        check(sends == 2 && metrics == listOf(false, false, true, true).map { Metric(it, 0) })
    },
    "Final failure is recorded once" to {
        val failure = TemporaryFailure()
        var sends = 0
        val metrics = mutableListOf<Metric>()
        val sender = delivery(Sender { sends++; throw failure }, {}, { 1L }, {}, { metrics.add(it) })
        check(runCatching { sender.send("x") }.exceptionOrNull() === failure)
        check(sends == 3 && metrics == listOf(Metric(false, 0)))
    },
    "Validate at composition and respect a single attempt" to {
        val failure = TemporaryFailure()
        val sender = Sender { throw failure }
        for (n in listOf(0, -1)) {
            check(runCatching { sender.retrying(n) {} }.exceptionOrNull() is IllegalArgumentException)
        }
        val once = sender.retrying(1) { error("unexpected wait") }
        check(runCatching { once.send("x") }.exceptionOrNull() === failure)
    }
)
