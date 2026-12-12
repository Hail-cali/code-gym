data class Ad(val type: String, val bid: Double, val ctr: Double)
fun interface RankingStrategy { fun score(ad: Ad): Double }
class RankingEngine(private val strategies: Map<String, RankingStrategy>) {
    fun score(ad: Ad): Double = requireNotNull(strategies[ad.type]) { "Unsupported type: ${ad.type}" }.score(ad)
}
fun defaultStrategies() = mapOf(
    "CPC" to RankingStrategy { it.bid * it.ctr },
    "CPM" to RankingStrategy { it.bid / 1000.0 }
)
