fun main() = suite(
    "Port delegation and balance" to { val calls = mutableListOf<Pair<String,Long>>(); val service = RewardService(RewardPort { id, amount -> calls.add(id to amount); 100L + amount }); check(service.credit("u", 10) == 110L && calls == listOf("u" to 10L)) },
    "Invalid amount" to { var calls = 0; val service = RewardService(RewardPort { _, _ -> calls++; 0L }); for (amount in listOf(0L, -1L)) check(runCatching { service.credit("u", amount) }.exceptionOrNull() is IllegalArgumentException); check(calls == 0) },
    "Port failure" to { val e = IllegalStateException(); check(runCatching { RewardService(RewardPort { _, _ -> throw e }).credit("u", 1) }.exceptionOrNull() === e) }
)

fun suite(vararg cases: Pair<String, () -> Unit>) {
    var failed = 0
    for ((name, test) in cases) {
        try { test(); println("PASS  $name") }
        catch (e: Throwable) { failed++; println("FAIL  $name: ${e.message ?: e.javaClass.simpleName}") }
    }
    println("${cases.size - failed}/${cases.size} passed")
    if (failed > 0) kotlin.system.exitProcess(1)
}
