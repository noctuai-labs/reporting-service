package com.noctuai.reportingservice.integrationtest.util

import org.assertj.core.api.AbstractOffsetDateTimeAssert
import org.assertj.core.api.RecursiveComparisonAssert
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit

private val simpleOffsetDateTimeComparator = Comparator<OffsetDateTime> { first, second ->
    ChronoUnit.MILLIS.between(first, second).compareTo(0)
}

inline fun <reified T> RecursiveComparisonAssert<*>.withComparator(
    comparator: Comparator<T>
): RecursiveComparisonAssert<*> = withComparatorForType(comparator, T::class.java)

fun RecursiveComparisonAssert<*>.withSimpleOffsetDateTimeComparator(): RecursiveComparisonAssert<*> =
    withComparator(simpleOffsetDateTimeComparator)

fun AbstractOffsetDateTimeAssert<*>.usingSimpleOffsetDateTimeComparator(): AbstractOffsetDateTimeAssert<*> =
    usingComparator(simpleOffsetDateTimeComparator)
