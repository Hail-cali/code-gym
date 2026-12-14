fun main() = suite(
    "Reject invalid TTL" to {
        for (ttl in listOf(0L, -1L)) {
            check(runCatching { ProductLookup(ttl, { 0L }) { null } }.exceptionOrNull() is IllegalArgumentException)
        }
    },
    "Fixed TTL starts after loading" to {
        var time = 0L
        var calls = 0
        val lookup = ProductLookup(10, { time }) {
            time += 3
            "v${++calls}"
        }
        check(lookup.find("a") == "v1")
        time = 12
        check(lookup.find("a") == "v1" && calls == 1)
        time = 13
        check(lookup.find("a") == "v2" && calls == 2)
    },
    "Invalidate only one key" to {
        var calls = 0
        val lookup = ProductLookup(10, { 0L }) { "$it-${++calls}" }
        check(lookup.find("a") == "a-1")
        check(lookup.find("b") == "b-2")
        repeat(2) { lookup.invalidate("a") }
        check(lookup.find("b") == "b-2")
        check(lookup.find("a") == "a-3")
    },
    "No stale fallback or negative caching" to {
        var time = 0L
        var reads = 0
        val failure = Exception()
        val lookup = ProductLookup(1, { time }) {
            when (++reads) {
                1 -> "old"
                2 -> throw failure
                3 -> null
                else -> "new"
            }
        }
        check(lookup.find("1") == "old")
        time++
        check(runCatching { lookup.find("1") }.exceptionOrNull() === failure)
        check(lookup.find("1") == null)
        check(lookup.find("1") == "new" && reads == 4)
    }
)
