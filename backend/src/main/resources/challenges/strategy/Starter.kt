data class Ad(val id: String, val bid: Double, val ctr: Double)

fun expectedRevenue(ad: Ad): Double = TODO()

class RankingEngine(private val score: (Ad) -> Double) {
    fun rank(candidates: List<Ad>, limit: Int): List<Ad> = TODO()
}
