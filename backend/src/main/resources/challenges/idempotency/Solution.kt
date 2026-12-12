class PaymentService(private val charge: (Long) -> String) {
    private data class Payment(val amount: Long, val receipt: String)
    private val completed = mutableMapOf<String, Payment>()

    fun pay(key: String, amount: Long): String {
        completed[key]?.let { payment ->
            require(payment.amount == amount) { "Conflicting payment amount" }
            return payment.receipt
        }
        val receipt = charge(amount)
        completed[key] = Payment(amount, receipt)
        return receipt
    }
}
