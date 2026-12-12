fun handler(key: String, fn: (String) -> String) = object: Handler { override val type = key; override fun handle(payload: String) = fn(payload) }
fun main() = suite(
    "Dispatch" to { val r = Registry(listOf(handler("click") { "C:$it" }, handler("view") { "V:$it" })); check(r.dispatch("view", "42") == "V:42") },
    "Duplicate" to { check(runCatching { Registry(listOf(handler("x") { it }, handler("x") { it })) }.exceptionOrNull() is IllegalArgumentException) },
    "Unknown" to { check(runCatching { Registry(emptyList()).dispatch("x", "") }.exceptionOrNull() is IllegalArgumentException) },
    "Exception propagation" to { val e = IllegalStateException(); check(runCatching { Registry(listOf(handler("x") { throw e })).dispatch("x", "") }.exceptionOrNull() === e) }
)
