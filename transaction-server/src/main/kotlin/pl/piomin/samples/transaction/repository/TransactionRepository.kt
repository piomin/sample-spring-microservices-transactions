package pl.piomin.samples.transaction.repository

import org.springframework.stereotype.Repository
import pl.piomin.samples.transaction.domain.DistributedTransaction
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

@Repository
class TransactionRepository {

    val transactions: MutableList<DistributedTransaction> = CopyOnWriteArrayList()

    fun findById(id: String): DistributedTransaction? {
        return transactions.firstOrNull { it.id == id }
    }

    fun findAll(): List<DistributedTransaction> {
        return transactions
    }

    fun save(transaction: DistributedTransaction): DistributedTransaction {
        transaction.id = UUID.randomUUID().toString()
        transactions.add(transaction)
        return transaction
    }

    fun update(transaction: DistributedTransaction): DistributedTransaction {
        val index = transactions.indexOfFirst { it.id == transaction.id }
        if (index >= 0) {
            transactions[index] = transaction
        }
        return transaction
    }
}
