package com.noctuai.reportingservice.util

import com.noctuai.reportingservice.entity.BaseEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

fun <T : BaseEntity> T.saveIn(repository: JpaRepository<T, *>): T = repository.save(this)

fun <T : BaseEntity> Iterable<T>.saveAllIn(repository: JpaRepository<T, *>): List<T> = repository.saveAll(this)

fun String.toUUID(): UUID = UUID.fromString(this)

inline fun <T, K, R> Iterable<T>.flatGroupBy(
    crossinline keySelector: (T) -> Sequence<K>,
    valueTransform: (T) -> R
): Map<K, List<R>> =
    this.asSequence()
        .flatMap { value -> keySelector(value).map { it to value } }
        .groupBy(
            keySelector = { (key, _) -> key },
            valueTransform = { (_, value) -> valueTransform(value) }
        )
