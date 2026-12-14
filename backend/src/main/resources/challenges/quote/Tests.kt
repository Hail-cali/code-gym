fun main() = suite(
    "Preserve case and opaque payload across requests" to {
        val reader = QuoteReader({ "raw:$it" }, { if (it == "raw:aBc") 7L else 0L })
        check(reader.read("aBc").getOrThrow() == 7L)
        check(reader.read("ABC").getOrThrow() == 0L)
    },
    "Fetch and decode once" to {
        val events = mutableListOf<String>()
        val reader = QuoteReader({ events.add(it); "42" }, { events.add(it); it.toLong() })
        check(reader.read("ABC").getOrThrow() == 42L)
        check(events == listOf("ABC", "42"))
    },
    "Skip decode on transport failure" to {
        val failure = Exception()
        var calls = 0
        val reader = QuoteReader({ throw failure }, { calls++; 1L })
        check(reader.read("x").exceptionOrNull() === failure && calls == 0)
    },
    "Preserve decoding exception" to {
        val failure = NumberFormatException()
        check(QuoteReader({ "?" }, { throw failure }).read("x").exceptionOrNull() === failure)
    },
    "Propagate errors from either stage" to {
        val fatal = AssertionError()
        val readers = listOf(QuoteReader({ throw fatal }, { 0L }), QuoteReader({ "" }, { throw fatal }))
        for (reader in readers) check(runCatching { reader.read("x") }.exceptionOrNull() === fatal)
    }
)
