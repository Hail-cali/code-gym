class PaymentService(private val charge: (Long) -> String) {
    fun pay(key: String, amount: Long): String = TODO()
}
