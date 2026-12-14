data class Ad(val id: String, val bid: Double, val ctr: Double)

fun expectedRevenue(ad: Ad): Double = ad.bid * ad.ctr

class RankingEngine(private val score: (Ad) -> Double) {
    fun winner(candidates: List<Ad>): Ad? = candidates.maxByOrNull(score)
}
