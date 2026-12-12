fun main() = suite(
    "CPC score" to { check(RankingEngine(defaultStrategies()).score(Ad("CPC", 100.0, .2)) == 20.0) },
    "CPM score" to { check(RankingEngine(defaultStrategies()).score(Ad("CPM", 3000.0, .1)) == 3.0) },
    "Unknown type" to { check(runCatching { RankingEngine(defaultStrategies()).score(Ad("X", 1.0, .1)) }.exceptionOrNull() is IllegalArgumentException) },
    "New strategy" to { check(RankingEngine(mapOf("CPA" to RankingStrategy { 7.0 })).score(Ad("CPA", 1.0, .1)) == 7.0) }
)
