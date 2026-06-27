package dev.dashin.api

data class CreateLinkRequest(
    val longUrl: String,
    val title: String? = null,
)

data class CreateLinkResponse(
    val key: String,
    val shortUrl: String,
    val longUrl: String,
)

/** Partial update — any null field is left unchanged. */
data class UpdateLinkRequest(
    val longUrl: String? = null,
    val isActive: Boolean? = null,
)
