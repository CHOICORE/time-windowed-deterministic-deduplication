package com.example.demo.parking

import org.springframework.stereotype.Service

@Service
class TimeWindowProvider(
    private val timeWindowPolicyRegistry: TimeWindowPolicyRegistry,
) {
    fun get(accessor: Accessor): TimeWindow = timeWindowPolicyRegistry.get(accessor.parkingLotId).generate(accessor.accessedAt)
}
