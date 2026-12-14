data class Ad(val id: String, val bid: Double, val ctr: Double)

fun expectedRevenue(ad: Ad): Double = TODO()

class RankingEngine(private val score: (Ad) -> Double) {
    fun winner(candidates: List<Ad>): Ad? = TODO()
}
