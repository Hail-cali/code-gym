class QuoteReader(
    private val fetch: (String) -> String,
    private val decode: (String) -> Long
) {
    fun read(symbol: String): Result<Long> =
        runCatching { fetch(symbol) }
            .mapCatching(decode)
            .onFailure { if (it !is Exception) throw it }
}
