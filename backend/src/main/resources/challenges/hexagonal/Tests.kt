fun main() = suite(
    "Service works with a fake port" to {
        val calls = mutableListOf<Pair<String, Long>>()
        val service = RewardService { id, amount ->
            calls.add(id to amount)
            73L
        }
        check(service.credit("u", 10) == 73L && calls == listOf("u" to 10L))
    },
    "Validate before writing" to {
        var calls = 0
        val service = RewardService { _, _ -> calls++; 0L }
        for (amount in listOf(0L, -1L)) {
            check(runCatching { service.credit("u", amount) }.exceptionOrNull() is IllegalArgumentException)
        }
        check(calls == 0)
    },
    "Translate request and response" to {
        val entries = mutableListOf<LedgerEntry>()
        val service = RewardService(LedgerAdapter { entries.add(it); LedgerReply(92) })
        check(service.credit("kim", 8) == 92L)
        check(entries == listOf(LedgerEntry("kim", 8)))
    },
    "No automatic retry" to {
        val failure = Exception()
        var calls = 0
        val service = RewardService(LedgerAdapter { calls++; throw failure })
        check(runCatching { service.credit("u", 1) }.exceptionOrNull() === failure)
        check(calls == 1)
    }
)
