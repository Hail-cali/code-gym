fun interface RewardPort {
    fun credit(userId: String, amount: Long): Long
}

class RewardService(private val port: RewardPort) {
    fun credit(userId: String, amount: Long): Long {
        require(amount > 0) { "Amount must be positive" }
        return port.credit(userId, amount)
    }
}
