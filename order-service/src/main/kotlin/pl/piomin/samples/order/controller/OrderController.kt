package pl.piomin.samples.order.controller

import org.springframework.context.ApplicationEventPublisher
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import pl.piomin.samples.order.client.Account
import pl.piomin.samples.order.client.DistributedTransaction
import pl.piomin.samples.order.client.Product
import pl.piomin.samples.order.domain.Order
import pl.piomin.samples.order.exception.OrderProcessingException
import pl.piomin.samples.order.listener.OrderTransactionEvent
import pl.piomin.samples.order.repository.OrderRepository
import kotlin.random.Random

@RestController
@RequestMapping("/orders")
class OrderController(val repository: OrderRepository,
                      val restClient: RestClient,
                      val applicationEventPublisher: ApplicationEventPublisher) {

    @PostMapping
    @Transactional
    @Throws(OrderProcessingException::class)
    fun addAndRollback(@RequestBody order: Order) {
        val transaction = restClient.post()
            .uri("http://transaction-server/transactions")
            .body(DistributedTransaction())
            .retrieve()
            .body<DistributedTransaction>()
        val orderSaved = repository.save(order)
        val product = updateProduct(transaction!!.id!!, order)
        val totalPrice = product.price * product.count
        val accounts = restClient.get()
            .uri("http://account-service/accounts/customer/{customerId}", order.customerId)
            .retrieve()
            .body<Array<Account>>()
        val account  = accounts!!.first { it.balance >= totalPrice}
        updateAccount(transaction.id!!, account.id, totalPrice)
        val r = Random.nextInt(100)
        applicationEventPublisher.publishEvent(OrderTransactionEvent(transaction.id!!))
        if (r % 2 == 0)
            throw OrderProcessingException()
    }

    fun updateProduct(transactionId: String, order: Order): Product =
        restClient.put()
            .uri("http://product-service/products/{id}/count/{count}", order.id, order.count)
            .header("X-Transaction-ID", transactionId)
            .retrieve()
            .body<Product>()!!

    fun updateAccount(transactionId: String, accountId: Int, totalPrice: Int): Account =
        restClient.put()
            .uri("http://account-service/accounts/{id}/withdrawal/{amount}", accountId, totalPrice)
            .header("X-Transaction-ID", transactionId)
            .retrieve()
            .body<Account>()!!
}
