data class Ad(val type: String, val bid: Double, val ctr: Double)

fun interface RankingStrategy {
    fun score(ad: Ad): Double
}

class RankingEngine(private val strategies: Map<String, RankingStrategy>) {
    fun score(ad: Ad): Double {
        val strategy = requireNotNull(strategies[ad.type]) {
            "Unsupported type: ${ad.type}"
        }
        return strategy.score(ad)
    }
}

fun defaultStrategies(): Map<String, RankingStrategy> = mapOf(
    "CPC" to RankingStrategy { it.bid * it.ctr },
    "CPM" to RankingStrategy { it.bid / 1000.0 }
)
