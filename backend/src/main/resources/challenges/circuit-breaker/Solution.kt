class CircuitBreaker(
    private val threshold: Int,
    private val cooldownMs: Long,
    private val now: () -> Long
) {
    init {
        require(threshold > 0 && cooldownMs > 0)
    }

    private var failures = 0
    private var openedAt: Long? = null

    fun <T> call(request: () -> T): T {
        openedAt?.let { check(now() - it >= cooldownMs) { "Circuit open" } }
        val response = try {
            request()
        } catch (error: Exception) {
            if (failures < threshold) failures++
            if (failures == threshold) openedAt = now()
            throw error
        }
        failures = 0
        openedAt = null
        return response
    }
}
