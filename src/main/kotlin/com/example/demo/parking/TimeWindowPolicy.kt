package com.example.demo.parking

import com.example.demo.parking.TimeWindowGenerationStrategy.FIXED
import com.example.demo.parking.TimeWindowGenerationStrategy.RELATIVE
import java.time.Duration
import java.time.Instant
import java.time.Instant.ofEpochSecond

data class TimeWindowPolicy(
    override val parkingLotId: Long,
    val timeWindowGenerationStrategy: TimeWindowGenerationStrategy = RELATIVE,
    val duration: Duration,
    val offset: Duration = Duration.ZERO,
) : ParkingPolicy {
    private val durationInSeconds: Long
    private val alignedOffsetInSeconds: Long

    init {
        require(duration.isPositive) { "duration must be positive" }
        require(duration.toMillis() % 1000L == 0L) { "duration must be whole seconds" }
        require(offset.toMillis() % 1000L == 0L) { "offset must be whole seconds" }
        durationInSeconds = duration.seconds

        if (timeWindowGenerationStrategy == RELATIVE) {
            require(offset.isZero) { "offset is not applicable when using RELATIVE strategy" }
            alignedOffsetInSeconds = 0L
        } else {
            alignedOffsetInSeconds = ((offset.seconds % durationInSeconds) + durationInSeconds) % durationInSeconds
        }
    }

    fun generate(accessor: Accessor): TimeWindow = generate(accessor.accessedAt)

    fun generate(at: Instant): TimeWindow =
        when (timeWindowGenerationStrategy) {
            FIXED -> {
                val base = at.epochSecond - alignedOffsetInSeconds
                val s = ofEpochSecond((base / durationInSeconds) * durationInSeconds + alignedOffsetInSeconds)
                val e = s.plusSeconds(durationInSeconds)
                TimeWindow(s, e)
            }

            RELATIVE -> {
                TimeWindow(at, at.plusSeconds(durationInSeconds))
            }
        }
}
