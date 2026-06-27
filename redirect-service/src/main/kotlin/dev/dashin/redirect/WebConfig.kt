package dev.dashin.redirect

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig(
    private val rateLimitInterceptor: RateLimitInterceptor,
) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        // The only mapped endpoint is GET /{key}, so guard everything.
        registry.addInterceptor(rateLimitInterceptor).addPathPatterns("/**")
    }
}
