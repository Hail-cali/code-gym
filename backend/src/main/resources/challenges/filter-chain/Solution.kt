data class Request(val path: String, val token: String = "", val user: String? = null)
data class Response(val status: Int, val body: String)

typealias Endpoint = (Request) -> Response
typealias Filter = (Request, Endpoint) -> Response

fun chain(filters: List<Filter>, endpoint: Endpoint): Endpoint =
    filters.foldRight(endpoint) { filter, next ->
        { request -> filter(request, next) }
    }

fun authorize(resolve: (String) -> String?): Filter = { request, next ->
    when (val user = resolve(request.token)) {
        null -> Response(401, "unauthorized")
        else -> next(request.copy(user = user))
    }
}
