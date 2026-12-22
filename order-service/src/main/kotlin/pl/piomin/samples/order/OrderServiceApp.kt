package pl.piomin.samples.order

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.loadbalancer.LoadBalanced
import org.springframework.context.annotation.Bean
import org.springframework.web.client.RestClient

@SpringBootApplication
class OrderServiceApp {

    @LoadBalanced
    @Bean
    fun restClientBuilder(): RestClient.Builder = RestClient.builder()

    @Bean
    fun restClient(@LoadBalanced builder: RestClient.Builder): RestClient = builder.build()

}

fun main(args: Array<String>) {
    runApplication<OrderServiceApp>(*args)
}
