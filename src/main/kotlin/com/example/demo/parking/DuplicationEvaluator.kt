package com.example.demo.parking

import org.jetbrains.exposed.sql.and
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DuplicationEvaluator(
    private val timeWindowProvider: TimeWindowProvider,
) {
    @Transactional
    fun evaluate(accessor: Accessor) {
        val parkingLotId = accessor.parkingLotId
        val licensePlateNumber = accessor.licensePlateNumber
        val direction = accessor.direction
        val accessedAt = accessor.accessedAt

        val found =
            AccessKeyTimeWindowAnchorTable
                .select(AccessKeyTimeWindowAnchorTable.accessKey)
                .forUpdate()
                .where {
                    (AccessKeyTimeWindowAnchorTable.parkingLotId eq parkingLotId) and
                        (AccessKeyTimeWindowAnchorTable.lpn eq licensePlateNumber.value) and
                        (AccessKeyTimeWindowAnchorTable.direction eq direction) and
                        (
                            (AccessKeyTimeWindowAnchorTable.startInclusive lessEq accessedAt.epochSecond) and
                                (AccessKeyTimeWindowAnchorTable.endExclusive greater accessedAt.epochSecond)
                        ) and
                        (AccessKeyTimeWindowAnchorTable.active eq true)
                }.singleOrNull()

        TODO("Not yet implemented")
    }
}
