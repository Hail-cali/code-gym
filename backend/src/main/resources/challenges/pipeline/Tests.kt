fun main() = suite(
    "Do not rewrite lookup results" to {
        for (value in listOf(0, -1, 42)) {
            val result = selectCandidate("id", { Outcome.Alive(value) }, { Outcome.Alive("v$it") })
            check(result == Outcome.Alive("v$value"))
        }
    },
    "Transform across types" to {
        var calls = 0
        val result = Outcome.Alive(2).then { calls++; Outcome.Alive(it.toString()) }
        check(result == Outcome.Alive("2") && calls == 1)
    },
    "Skip remaining stages" to {
        val dropped: Outcome<Int> = Outcome.Dropped("inactive")
        check(dropped.then<Int, String> { error("unexpected stage") } == dropped)
        check(selectCandidate("a", { dropped }, { error("unexpected reservation") }) == dropped)
    },
    "Reserve with lookup result" to {
        val events = mutableListOf<String>()
        val result = selectCandidate("ad", { events.add(it); Outcome.Alive(7) }, {
            events.add("reserve $it")
            Outcome.Alive("ok")
        })
        check(events == listOf("ad", "reserve 7") && result == Outcome.Alive("ok"))
    },
    "Keep reservation rejection" to {
        val result = selectCandidate("a", { Outcome.Alive(1) }, { Outcome.Dropped("budget") })
        check(result == Outcome.Dropped("budget"))
    }
)
