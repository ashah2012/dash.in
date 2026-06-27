package dev.dashin.link

import dev.dashin.config.AppProperties
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/links")
class LinkController(
    private val linkService: LinkService,
    private val appProperties: AppProperties,
) {

    @PostMapping
    fun create(@RequestBody request: CreateLinkRequest): ResponseEntity<CreateLinkResponse> {
        val link = linkService.shorten(request.longUrl.trim(), request.title)
        val response = CreateLinkResponse(
            key = link.shortKey,
            shortUrl = "${appProperties.baseUrl.trimEnd('/')}/${link.shortKey}",
            longUrl = link.longUrl,
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }
}
