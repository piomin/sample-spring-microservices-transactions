package pl.piomin.samples.account

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.loadbalancer.LoadBalanced
import org.springframework.context.annotation.Bean
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.web.client.RestClient
import pl.piomin.samples.account.service.EventBus


@SpringBootApplication
@EnableAsync
class AccountServiceApp {

    @LoadBalanced
    @Bean
    fun restClientBuilder(): RestClient.Builder = RestClient.builder()

    @Bean
    fun restClient(@LoadBalanced builder: RestClient.Builder): RestClient = builder.build()

    @Bean
    fun eventBus(): EventBus = EventBus()

}

fun main(args: Array<String>) {
    runApplication<AccountServiceApp>(*args)
}