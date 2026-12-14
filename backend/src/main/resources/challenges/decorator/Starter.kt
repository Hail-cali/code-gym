fun interface Sender {
    fun send(message: String)
}

class TemporaryFailure : Exception()
data class Metric(val success: Boolean, val elapsedMs: Long)

fun Sender.retrying(maxAttempts: Int, waitMs: (Long) -> Unit): Sender = TODO()

fun Sender.metered(now: () -> Long, record: (Metric) -> Unit): Sender = TODO()

fun delivery(
    transport: Sender,
    waitMs: (Long) -> Unit,
    now: () -> Long,
    attempt: (Metric) -> Unit,
    request: (Metric) -> Unit
): Sender = TODO()
