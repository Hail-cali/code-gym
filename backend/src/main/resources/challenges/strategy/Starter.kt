data class Ad(val type: String, val bid: Double, val ctr: Double)

fun interface RankingStrategy {
    fun score(ad: Ad): Double
}

class RankingEngine(private val strategies: Map<String, RankingStrategy>) {
    fun score(ad: Ad): Double = TODO()
}

fun defaultStrategies(): Map<String, RankingStrategy> = TODO()
