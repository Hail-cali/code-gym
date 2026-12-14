data class Order(val id: String, val amount: Long)
data class Event(val id: String, val order: Order)

interface Transaction {
    fun insert(order: Order): Boolean
    fun enqueue(event: Event)
}

interface Store {
    fun transaction(block: Transaction.() -> Unit)
    fun pending(limit: Int): List<Event>
    fun markSent(id: String)
}

class Orders(private val store: Store, private val publish: (Event) -> Unit) {
    fun place(order: Order) {
        store.transaction {
            if (insert(order)) enqueue(Event("created:${order.id}", order))
        }
    }

    fun flush(limit: Int): Int {
        require(limit > 0)
        val batch = store.pending(limit)
        for (event in batch) {
            publish(event)
            store.markSent(event.id)
        }
        return batch.size
    }
}
