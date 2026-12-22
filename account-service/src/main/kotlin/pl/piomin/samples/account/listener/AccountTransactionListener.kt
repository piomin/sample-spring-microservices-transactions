package pl.piomin.samples.account.listener

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.client.RestClient
import pl.piomin.samples.account.client.DistributedTransactionStatus
import pl.piomin.samples.account.exception.AccountProcessingException
import pl.piomin.samples.account.service.EventBus

@Component
class AccountTransactionListener(val restClient: RestClient,
                                 val eventBus: EventBus) {

    val logger: Logger = LoggerFactory.getLogger("AccountTransactionListener")

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    @Throws(AccountProcessingException::class)
    fun handleEvent(event: AccountTransactionEvent) {
        eventBus.sendEvent(event)
        logger.info("Event sent: {}", event)
        val transaction = eventBus.receiveTransaction(event.transactionId)
        logger.info("Response received: {}", transaction)
        if (transaction.status != DistributedTransactionStatus.CONFIRMED)
            throw AccountProcessingException()
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    fun handleAfterRollback(event: AccountTransactionEvent) {
        updateParticipantStatus("TO_ROLLBACK")
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMPLETION)
    fun handleAfterCompletion(event: AccountTransactionEvent) {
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
