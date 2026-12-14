sealed interface Outcome<out T> {
    data class Alive<T>(val value: T) : Outcome<T>
    data class Dropped(val reason: String) : Outcome<Nothing>
}

fun <T, R> Outcome<T>.then(next: (T) -> Outcome<R>): Outcome<R> = TODO()


fun selectCandidate(
    id: String,
    lookup: (String) -> Outcome<Int>,
    reserve: (Int) -> Outcome<String>
): Outcome<String> = TODO()
