private class MemoryStore : Store {
    val orders = mutableSetOf<String>()
    val queue = mutableListOf<Event>()
    var writeError: Exception? = null
    var ackError: Exception? = null
    var transactions = 0

    override fun transaction(block: Transaction.() -> Unit) {
        transactions++
        val staged = orders.toMutableSet()
        val events = mutableListOf<Event>()
        val tx = object : Transaction {
            override fun insert(order: Order) = staged.add(order.id)
            override fun enqueue(event: Event) {
                writeError?.let { throw it }
                events.add(event)
            }
        }
        tx.block()
        orders.addAll(staged)
        queue.addAll(events)
    }

    override fun pending(limit: Int) = queue.take(limit)
    override fun markSent(id: String) {
        ackError?.let { throw it }
        check(queue.removeAt(0).id == id)
    }
}

fun main() = suite(
    "Rollback then replay the order without duplicate events" to {
        val store = MemoryStore()
        val orders = Orders(store) { error("publish only in flush") }
        val order = Order("x", 12)
        val failure = Exception()
        store.writeError = failure
        check(runCatching { orders.place(order) }.exceptionOrNull() === failure)
        check(store.orders.isEmpty() && store.queue.isEmpty())
        store.writeError = null
        repeat(2) { orders.place(order) }
        check(store.transactions == 3 && store.orders == setOf("x"))
        check(store.queue == listOf(Event("created:x", order)))
    },
    "Stop at first failed publication and resume in order" to {
        val store = MemoryStore()
        val sent = mutableListOf<Event>()
        val failure = Exception()
        val orders = Orders(store) {
            sent.add(it)
            if (sent.size == 2) throw failure
        }
        for (id in listOf("c", "b", "a")) orders.place(Order(id, 1))
        val batch = store.queue.toList()
        check(batch.size == 3)
        check(runCatching { orders.flush(3) }.exceptionOrNull() === failure)
        check(sent == batch.take(2) && store.queue == batch.drop(1))
        check(orders.flush(1) == 1 && store.queue == batch.drop(2))
        check(orders.flush(9) == 1 && orders.flush(1) == 0)
        check(sent == batch.take(2) + batch.drop(1))
    },
    "Lost acknowledgement allows redelivery with the same ID" to {
        val store = MemoryStore()
        val sent = mutableListOf<Event>()
        val orders = Orders(store) { sent.add(it) }
        orders.place(Order("x", 42))
        val failure = Exception()
        store.ackError = failure
        check(runCatching { orders.flush(1) }.exceptionOrNull() === failure)
        store.ackError = null
        check(orders.flush(1) == 1)
        check(sent == List(2) { Event("created:x", Order("x", 42)) })
    },
    "Reject invalid limits" to {
        val orders = Orders(MemoryStore()) {}
        for (limit in listOf(0, -1)) {
            check(runCatching { orders.flush(limit) }.exceptionOrNull() is IllegalArgumentException)
        }
    }
)
