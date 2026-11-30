package com.noctuai.reportingservice.entity

import jakarta.persistence.Column
import jakarta.persistence.EntityListeners
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import jakarta.persistence.Version
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.OffsetDateTime
import java.util.UUID

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
abstract class BaseEntity {
    @Id
    val id: UUID = UUID.randomUUID()

    @Version
    val version: Long? = null

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private var _createdAt: OffsetDateTime? = null
    val createdAt get() = _createdAt

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private var _updatedAt: OffsetDateTime? = null
    val updatedAt get() = _updatedAt

    final override fun equals(other: Any?): Boolean = other is BaseEntity && other.id == this.id

    final override fun hashCode(): Int = id.hashCode()
}
