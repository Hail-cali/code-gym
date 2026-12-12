interface Handler {
    val type: String
    fun handle(payload: String): String
}

class Registry(handlers: List<Handler>) {
    fun dispatch(type: String, payload: String): String = TODO()
}
