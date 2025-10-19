package com.example.demo.parking

import java.time.Instant

interface Accessor {
    val parkingLotId: Long
    val licensePlateNumber: LicensePlateNumber
    val direction: Direction
    val accessedAt: Instant

    companion object {
        fun of(
            parkingLotId: Long,
            licensePlateNumber: LicensePlateNumber,
            direction: Direction,
            accessedAt: Instant,
        ): Accessor = SimpleAccessor(parkingLotId, licensePlateNumber, direction, accessedAt)
    }

    private class SimpleAccessor(
        override val parkingLotId: Long,
        override val licensePlateNumber: LicensePlateNumber,
        override val direction: Direction,
        override val accessedAt: Instant,
    ) : Accessor

    fun normalizeIdentifierAsString(): String =
        "${this.parkingLotId}:${this.direction}:${this.licensePlateNumber.value}:${this.accessedAt.epochSecond}"
}
