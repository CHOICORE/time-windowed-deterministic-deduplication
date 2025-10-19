package com.example.demo.parking

import com.example.demo.parking.TimeWindowGenerationStrategy.RELATIVE
import org.springframework.stereotype.Component
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap

@Component
class TimeWindowPolicyRegistry {
    private val registry = ConcurrentHashMap<Long, TimeWindowPolicy>()

    fun get(parkingLotId: Long): TimeWindowPolicy = registry[parkingLotId] ?: DEFAULT_TIME_WINDOW_POLICY.copy(parkingLotId = parkingLotId)

    companion object {
        val DEFAULT_TIME_WINDOW_POLICY =
            TimeWindowPolicy(
                parkingLotId = 0L,
                timeWindowGenerationStrategy = RELATIVE,
                duration = Duration.ofSeconds(150),
                offset = Duration.ZERO,
            )
    }
}
