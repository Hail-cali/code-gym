interface Handler {
    val type: String
    fun handle(payload: String): String
}

class Registry(handlers: List<Handler>) {
    private val byType = handlers.associateBy(Handler::type)

    init {
        require(byType.size == handlers.size) { "Duplicate type" }
    }

    fun dispatch(type: String, payload: String): String {
        val handler = requireNotNull(byType[type]) { "Unknown type: $type" }
        return handler.handle(payload)
    }
}
