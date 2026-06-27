package dev.dashin.link

data class CreateLinkRequest(
    val longUrl: String,
    val title: String? = null,
)

data class CreateLinkResponse(
    val key: String,
    val shortUrl: String,
    val longUrl: String,
)
