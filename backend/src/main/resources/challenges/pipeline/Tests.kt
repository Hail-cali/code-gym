fun main() = suite(
    "Transform value" to { check(Outcome.Alive(2).then { Outcome.Alive(it.toString()) } == Outcome.Alive("2")) },
    "Short circuit" to { var calls = 0; val dropped: Outcome<Int> = Outcome.Dropped("inactive"); check(dropped.then { calls++; Outcome.Alive(it) } == dropped && calls == 0) },
    "Drop in middle" to { val result: Outcome<Int> = Outcome.Alive(1).then<Int, Int> { Outcome.Dropped("budget") }.then { error("must not run") }; check(result == Outcome.Dropped("budget")) }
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
