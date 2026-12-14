class PaymentService(private val charge: (String, Long) -> String) {
    fun pay(key: String, amount: Long): String = TODO()
}
