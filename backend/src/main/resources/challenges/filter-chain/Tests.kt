fun main() = suite(
    "Nested order and response transformation" to {
        val trace = mutableListOf<String>()
        fun around(name: String): Filter = { req, next ->
            trace.add("+$name")
            val result = next(req)
            trace.add("-$name")
            result.copy(body = result.body + name)
        }
        val filters = mutableListOf(around("A"), around("B"))
        val route = chain(filters) { trace.add(it.path); Response(200, "ok") }
        filters.clear()
        repeat(2) { check(route(Request("/")) == Response(200, "okBA")) }
        val expected = listOf("+A", "+B", "/", "-B", "-A")
        check(trace == expected + expected)
    },
    "Authentication replaces untrusted user or short circuits" to {
        var resolutions = 0
        val auth = authorize { resolutions++; if (it == "valid") "kim" else null }
        val seen = mutableListOf<Request>()
        val audit: Filter = { req, next -> seen.add(req); next(req) }
        val route = chain(listOf(auth, audit)) { Response(201, it.user.orEmpty()) }
        check(route(Request("/private", "bad", "admin")) == Response(401, "unauthorized"))
        check(route(Request("/ok", "valid", "admin")) == Response(201, "kim"))
        check(seen == listOf(Request("/ok", "valid", "kim")) && resolutions == 2)
    },
    "Empty chain and exception identity" to {
        val failure = Exception()
        val endpoint: Endpoint = { throw failure }
        val pass: Filter = { req, next -> next(req) }
        for (filters in listOf(emptyList(), listOf(pass))) {
            check(runCatching { chain(filters, endpoint)(Request("/")) }.exceptionOrNull() === failure)
        }
    }
)
