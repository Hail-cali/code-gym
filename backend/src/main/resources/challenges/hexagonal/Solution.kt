fun interface RewardPort {
    fun credit(userId: String, amount: Long): Long
}

class RewardService(private val port: RewardPort) {
    fun credit(userId: String, amount: Long): Long {
        require(amount > 0) { "Amount must be positive" }
        return port.credit(userId, amount)
    }
}

data class LedgerEntry(val account: String, val delta: Long)
data class LedgerReply(val balance: Long)

fun interface LedgerClient {
    fun post(entry: LedgerEntry): LedgerReply
}

class LedgerAdapter(private val client: LedgerClient) : RewardPort {
    override fun credit(userId: String, amount: Long): Long =
        client.post(LedgerEntry(userId, amount)).balance
}
