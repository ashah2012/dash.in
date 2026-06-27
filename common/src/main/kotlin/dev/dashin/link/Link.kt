package dev.dashin.link

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime

@Entity
@Table(name = "link")
class Link(
    @Column(name = "short_key", nullable = false, unique = true)
    var shortKey: String,

    @Column(name = "long_url", nullable = false)
    var longUrl: String,

    @Column(name = "user_id")
    var userId: Long? = null,

    @Column(name = "title")
    var title: String? = null,

    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,

    @Column(name = "expires_at")
    var expiresAt: OffsetDateTime? = null,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Long? = null,

    // Populated by the DB default; read-only on the entity.
    @Column(name = "created_at", insertable = false, updatable = false)
    var createdAt: OffsetDateTime? = null,
)
