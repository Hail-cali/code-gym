data class Request(val path: String, val token: String = "", val user: String? = null)
data class Response(val status: Int, val body: String)

typealias Endpoint = (Request) -> Response
typealias Filter = (Request, Endpoint) -> Response

fun chain(filters: List<Filter>, endpoint: Endpoint): Endpoint = TODO()

fun authorize(resolve: (String) -> String?): Filter = TODO()
