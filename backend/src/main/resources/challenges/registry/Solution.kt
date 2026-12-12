interface Handler { val type: String; fun handle(payload: String): String }
class Registry(handlers: List<Handler>) {
    private val byType = handlers.associateBy { it.type }
    init { require(byType.size == handlers.size) { "Duplicate type" } }
    fun dispatch(type: String, payload: String): String = requireNotNull(byType[type]) { "Unknown type: $type" }.handle(payload)
}
