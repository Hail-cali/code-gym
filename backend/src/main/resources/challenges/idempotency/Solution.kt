class PaymentService(private val charge: (String, Long) -> String) {
    private data class Payment(val amount: Long, val receipt: String)
    private val completed = mutableMapOf<String, Payment>()

    fun pay(key: String, amount: Long): String {
        completed[key]?.let { payment ->
            require(payment.amount == amount) { "Conflicting payment amount" }
            return payment.receipt
        }
        return charge(key, amount).also { receipt ->
            completed[key] = Payment(amount, receipt)
        }
    }
}
