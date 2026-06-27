package dev.dashin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

// Scans dev.dashin.* so beans from the shared `common` module (entity,
// repository, LinkCache) are picked up alongside this service's own.
@SpringBootApplication(scanBasePackages = ["dev.dashin"])
@ConfigurationPropertiesScan("dev.dashin")
class RedirectServiceApplication

fun main(args: Array<String>) {
    runApplication<RedirectServiceApplication>(*args)
}
