package dev.dashin.api

import dev.dashin.config.AppProperties
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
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
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(link.shortKey, link.longUrl))
    }

    /** Update a link's URL and/or active flag; evicts the redirect cache. */
    @PatchMapping("/{key}")
    fun update(
        @PathVariable key: String,
        @RequestBody request: UpdateLinkRequest,
    ): ResponseEntity<CreateLinkResponse> {
        val link = linkService.update(key, request.longUrl, request.isActive)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(toResponse(link.shortKey, link.longUrl))
    }

    @DeleteMapping("/{key}")
    fun delete(@PathVariable key: String): ResponseEntity<Void> =
        if (linkService.delete(key)) ResponseEntity.noContent().build()
        else ResponseEntity.notFound().build()

    private fun toResponse(key: String, longUrl: String) = CreateLinkResponse(
        key = key,
        shortUrl = "${appProperties.baseUrl.trimEnd('/')}/$key",
        longUrl = longUrl,
    )
}
