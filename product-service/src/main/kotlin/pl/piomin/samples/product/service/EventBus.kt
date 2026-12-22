package pl.piomin.samples.product.service

import pl.piomin.samples.product.client.DistributedTransaction
import pl.piomin.samples.product.listener.ProductTransactionEvent
import java.util.concurrent.CopyOnWriteArraySet

class EventBus(private val transactions: MutableSet<DistributedTransaction> = CopyOnWriteArraySet(),
               private val events: MutableSet<ProductTransactionEvent> = CopyOnWriteArraySet()) {

    fun sendTransaction(event: DistributedTransaction) = transactions.add(event)

    fun receiveTransaction(eventId: String): DistributedTransaction {
        while (true) {
            transactions.find { it.id == eventId }?.let {
                transactions.remove(it)
                return it
            }
            Thread.sleep(10)
        }
    }

    fun sendEvent(event: ProductTransactionEvent) = events.add(event)

    fun receiveEvent(eventId: String): ProductTransactionEvent {
        while (true) {
            events.find { it.transactionId == eventId }?.let {
                events.remove(it)
                return it
            }
            Thread.sleep(10)
        }
    }

}
