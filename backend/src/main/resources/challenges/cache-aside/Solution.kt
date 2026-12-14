class ProductLookup(
    private val ttlMs: Long,
    private val now: () -> Long,
    private val load: (String) -> String?
) {
    private data class Entry(val name: String, val writtenAt: Long)
    private val cache = mutableMapOf<String, Entry>()

    init {
        require(ttlMs > 0)
    }

    fun find(id: String): String? {
        val entry = cache[id]
        if (entry != null && now() - entry.writtenAt < ttlMs) return entry.name

        cache.remove(id)
        return load(id)?.also { cache[id] = Entry(it, now()) }
    }

    fun invalidate(id: String) {
        cache.remove(id)
    }
}
