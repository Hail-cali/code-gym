fun interface Sender {
    fun send(message: String)
}

class MeteredSender(
    private val delegate: Sender,
    private val onSuccess: () -> Unit
) : Sender {
    override fun send(message: String) {
        delegate.send(message)
        onSuccess()
    }
}
