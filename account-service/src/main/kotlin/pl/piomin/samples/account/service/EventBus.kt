package pl.piomin.samples.account.service

import pl.piomin.samples.account.client.DistributedTransaction
import pl.piomin.samples.account.listener.AccountTransactionEvent
import java.util.concurrent.CopyOnWriteArraySet

class EventBus(private val transactions: MutableSet<DistributedTransaction> = CopyOnWriteArraySet(),
               private val events: MutableSet<AccountTransactionEvent> = CopyOnWriteArraySet()) {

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

    fun sendEvent(event: AccountTransactionEvent) = events.add(event)

    fun receiveEvent(eventId: String): AccountTransactionEvent {
        while (true) {
            events.find { it.transactionId == eventId }?.let {
                events.remove(it)
                return it
            }
            Thread.sleep(10)
        }
    }

}
