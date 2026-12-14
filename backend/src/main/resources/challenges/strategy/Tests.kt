fun main() = suite(
    "Different policies choose different winners" to {
        val ads = listOf(Ad("a", 10.0, 0.1), Ad("b", 4.0, 0.5))
        check(expectedRevenue(ads.last()) == 2.0)
        check(RankingEngine(::expectedRevenue).rank(ads, 1) == listOf(ads.last()))
        check(RankingEngine { it.bid }.rank(ads, 1) == listOf(ads.first()))
    },
    "Score each candidate once before deduplicating and limiting" to {
        val ads = listOf(Ad("a", 2.5, 0.1), Ad("b", 2.0, 0.2), Ad("a", 3.0, 0.3), Ad("c", 0.0, 0.0))
        val calls = mutableListOf<Ad>()
        val result = RankingEngine { calls.add(it); it.bid }.rank(ads, 2)
        check(result == listOf(ads[2], ads[1]))
        check(calls.size == ads.size && calls.toSet() == ads.toSet())
    },
    "Stable ties across negative scores" to {
        val ads = listOf("z", "a", "b", "z").mapIndexed { i, id -> Ad(id, i.toDouble(), 0.1) }
        val result = RankingEngine { if (it.bid == 0.0) -2.0 else -1.0 }.rank(ads, 9)
        check(result == ads.drop(1))
    },
    "Validate before scoring" to {
        val engine = RankingEngine { error("unexpected score") }
        val ads = listOf(Ad("a", 1.0, 0.1))
        check(engine.rank(emptyList(), 1).isEmpty())
        check(engine.rank(ads, 0).isEmpty())
        check(runCatching { engine.rank(ads, -1) }.exceptionOrNull() is IllegalArgumentException)
    }
)
