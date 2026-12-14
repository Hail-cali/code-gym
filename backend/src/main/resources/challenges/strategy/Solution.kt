data class Ad(val id: String, val bid: Double, val ctr: Double)

fun expectedRevenue(ad: Ad): Double = ad.bid * ad.ctr

class RankingEngine(private val score: (Ad) -> Double) {
    fun rank(candidates: List<Ad>, limit: Int): List<Ad> {
        require(limit >= 0)
        if (limit == 0) return emptyList()
        return candidates
            .map { it to score(it) }
            .sortedByDescending { it.second }
            .distinctBy { it.first.id }
            .take(limit)
            .map { it.first }
    }
}
