class CircuitBreaker(
    private val threshold: Int,
    private val cooldownMs: Long,
    private val now: () -> Long
) {
    fun <T> call(request: () -> T): T = TODO()
}
