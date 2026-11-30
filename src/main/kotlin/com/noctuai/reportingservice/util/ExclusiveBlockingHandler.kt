package com.noctuai.reportingservice.util

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class ExclusiveBlockingHandler<K : Any> {
    private val locks = ConcurrentHashMap<K, ReentrantLock>()

    fun <T> runExclusiveTask(lockKey: K, block: () -> T): T =
        locks.getOrPut(lockKey) { ReentrantLock() }
            .withLock(block)
            .also { locks.computeIfPresent(lockKey) { _, lock -> lock.takeIf { it.isLocked } } }
}
