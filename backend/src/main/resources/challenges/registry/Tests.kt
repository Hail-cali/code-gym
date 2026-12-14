private fun handler(key: String, fn: (String) -> String) = object : Handler {
    override val type = key
    override fun handle(payload: String) = fn(payload)
}

fun main() = suite(
    "Unknown key cannot fall back to a registered handler" to {
        var calls = 0
        val registry = Registry(listOf(handler("view") { calls++; it }))
        val failure = runCatching { registry.dispatch("click", "42") }.exceptionOrNull()
        check(failure is IllegalArgumentException && calls == 0)
    },
    "Dispatch once from the registration snapshot" to {
        var calls = 0
        val handlers = mutableListOf(handler("click") { error("wrong handler") },
            handler("view") { calls++; "V:$it" })
        val registry = Registry(handlers)
        handlers.clear()
        check(registry.dispatch("view", "42") == "V:42" && calls == 1)
    },
    "Reject duplicate at registration" to {
        val result = runCatching { Registry(listOf(handler("x") { it }, handler("x") { it })) }
        check(result.exceptionOrNull() is IllegalArgumentException)
    },
    "Reject unknown type" to {
        val result = runCatching { Registry(emptyList()).dispatch("x", "") }
        check(result.exceptionOrNull() is IllegalArgumentException)
    },
    "Propagate handler exception" to {
        val failure = IllegalStateException()
        val registry = Registry(listOf(handler("x") { throw failure }))
        check(runCatching { registry.dispatch("x", "") }.exceptionOrNull() === failure)
    }
)
