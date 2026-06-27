package dev.dashin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class DashinApplication

fun main(args: Array<String>) {
    runApplication<DashinApplication>(*args)
}
