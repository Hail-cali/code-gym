fun suite(vararg cases: Pair<String, () -> Unit>) {
    var failed = 0
    for ((name, test) in cases) {
        try { test(); println("PASS  $name") }
        catch (e: Throwable) { failed++; println("FAIL  $name: ${e.message ?: e.javaClass.simpleName}") }
    }
    println("${cases.size - failed}/${cases.size} passed")
    if (failed > 0) kotlin.system.exitProcess(1)
}
