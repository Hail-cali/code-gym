class QuoteReader(
    private val fetch: (String) -> String,
    private val decode: (String) -> Long
) {
    fun read(symbol: String): Result<Long> = TODO()
}
