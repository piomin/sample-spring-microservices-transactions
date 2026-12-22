package pl.piomin.samples.product.listener

import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.client.RestClient
import pl.piomin.samples.product.client.DistributedTransactionStatus
import pl.piomin.samples.product.exception.ProductProcessingException
import pl.piomin.samples.product.service.EventBus

@Component
class ProductTransactionListener(val restClient: RestClient,
                                 val eventBus: EventBus) {

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    @Throws(ProductProcessingException::class)
    fun handleEvent(event: ProductTransactionEvent) {
        eventBus.sendEvent(event)
        val transaction = eventBus.receiveTransaction(event.transactionId)
        if (transaction.status != DistributedTransactionStatus.CONFIRMED)
            throw ProductProcessingException()
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    fun handleAfterRollback(event: ProductTransactionEvent) {
        updateParticipantStatus("TO_ROLLBACK")
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMPLETION)
    fun handleAfterCompletion(event: ProductTransactionEvent) {
        updateParticipantStatus("CONFIRM")
    }

    private fun updateParticipantStatus(status: String) {
        restClient.put()
            .uri("http://transaction-server/transactions/transactionId/participants/{serviceId}/status/{status}",
                "account-service", status)
            .retrieve()
            .toBodilessEntity()
    }

}
