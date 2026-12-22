package pl.piomin.samples.product

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.loadbalancer.LoadBalanced
import org.springframework.context.annotation.Bean
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.web.client.RestClient
import pl.piomin.samples.product.service.EventBus

@SpringBootApplication
@EnableAsync
class ProductServiceApp {

    @LoadBalanced
    @Bean
    fun restClientBuilder(): RestClient.Builder = RestClient.builder()

    @Bean
    fun restClient(@LoadBalanced builder: RestClient.Builder): RestClient = builder.build()

    @Bean
    fun eventBus(): EventBus = EventBus()

}

fun main(args: Array<String>) {
    runApplication<ProductServiceApp>(*args)
}