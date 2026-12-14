fun interface Sender {
    fun send(message: String)
}

class TemporaryFailure : Exception()
data class Metric(val success: Boolean, val elapsedMs: Long)

fun Sender.retrying(maxAttempts: Int, waitMs: (Long) -> Unit): Sender {
    require(maxAttempts > 0)
    return Sender { message ->
        var delay = 100L
        for (attempt in 1..maxAttempts) {
            try {
                send(message)
                break
            } catch (failure: TemporaryFailure) {
                if (attempt == maxAttempts) throw failure
                waitMs(delay)
                delay = (delay * 2).coerceAtMost(800L)
            }
        }
    }
}

fun Sender.metered(now: () -> Long, record: (Metric) -> Unit): Sender = Sender { message ->
    val start = now()
    val result = runCatching { send(message) }
    val metric = Metric(result.isSuccess, now() - start)
    try {
        record(metric)
    } catch (_: Exception) {
        // Metrics are best effort. A logging failure must not trigger redelivery.
    }
    result.getOrThrow()
}

fun delivery(
    transport: Sender,
    waitMs: (Long) -> Unit,
    now: () -> Long,
    attempt: (Metric) -> Unit,
    request: (Metric) -> Unit
): Sender = transport
    .metered(now, attempt)
    .retrying(3, waitMs)
    .metered(now, request)
