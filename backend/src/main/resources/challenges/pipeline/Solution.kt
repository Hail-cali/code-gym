sealed interface Outcome<out T> {
    data class Alive<T>(val value: T) : Outcome<T>
    data class Dropped(val reason: String) : Outcome<Nothing>
}

fun <T, R> Outcome<T>.then(next: (T) -> Outcome<R>): Outcome<R> = when (this) {
    is Outcome.Alive -> next(value)
    is Outcome.Dropped -> this
}


fun selectCandidate(
    id: String,
    lookup: (String) -> Outcome<Int>,
    reserve: (Int) -> Outcome<String>
): Outcome<String> = lookup(id).then(reserve)
