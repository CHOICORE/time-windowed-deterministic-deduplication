package com.example.demo.parking

import java.time.Duration
import java.time.Instant

data class TimeWindow(
    val startInclusive: Instant,
    val endExclusive: Instant,
) {
    val duration: Duration = Duration.between(startInclusive, endExclusive)

    operator fun contains(instant: Instant): Boolean = instant in startInclusive..<endExclusive
}
