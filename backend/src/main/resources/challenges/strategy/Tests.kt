fun main() = suite(
    "Revenue per impression" to {
        val ads = listOf(Ad("a", 10.0, 0.1), Ad("b", 4.0, 0.5))
        check(expectedRevenue(ads.last()) == 2.0)
        check(RankingEngine(::expectedRevenue).winner(ads) == ads.last())
        check(RankingEngine { it.bid }.winner(ads) == ads.first())
    },
    "First candidate wins a tie" to {
        val ads = listOf("a", "b", "c").map { Ad(it, 1.0, 0.1) }
        check(RankingEngine { if (it.id == "a") -2.0 else -1.0 }.winner(ads) == ads[1])
    },
    "No candidates" to {
        check(RankingEngine { error("unexpected score") }.winner(emptyList()) == null)
    }
)
