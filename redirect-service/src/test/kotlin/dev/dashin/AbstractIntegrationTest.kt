package dev.dashin

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

/**
 * Boots the redirect service against throwaway Postgres + Redis containers.
 *
 * Containers are started eagerly in the static initializer (rather than via the
 * @Testcontainers extension) so they're guaranteed up before Spring loads the
 * context and @ServiceConnection reads their mapped ports. They're shared across
 * the suite and reaped on JVM exit.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class AbstractIntegrationTest {

    companion object {
        @JvmStatic
        @ServiceConnection
        val postgres: PostgreSQLContainer<*> =
            PostgreSQLContainer("postgres:16").apply { start() }

        // @ServiceConnection recognises the `redis` image and wires spring.data.redis.*
        @JvmStatic
        @ServiceConnection("redis")
        val redis: GenericContainer<*> =
            GenericContainer(DockerImageName.parse("redis:7")).withExposedPorts(6379).apply { start() }
    }
}
