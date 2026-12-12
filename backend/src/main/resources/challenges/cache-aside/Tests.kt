fun main() = suite(
    "Hit skips storage" to {
        val lookup = ProductLookup(mutableMapOf("1" to "shoe")) { error("Unexpected read") }
        check(lookup.find("1") == "shoe")
    },
    "Populate only the requested key" to {
        val cache = mutableMapOf<String, String>()
        var reads = 0
        val lookup = ProductLookup(cache) { reads++; "item-$it" }
        repeat(2) { check(lookup.find("a") == "item-a") }
        check(cache["a"] == "item-a" && reads == 1)
        check(lookup.find("b") == "item-b")
    },
    "Retry misses and failures" to {
        var reads = 0
        val failure = Exception()
        val lookup = ProductLookup(mutableMapOf()) {
            when (++reads) {
                1 -> throw failure
                2 -> null
                else -> "new"
            }
        }
        check(runCatching { lookup.find("1") }.exceptionOrNull() === failure)
        check(lookup.find("1") == null)
        check(lookup.find("1") == "new")
    }
)
