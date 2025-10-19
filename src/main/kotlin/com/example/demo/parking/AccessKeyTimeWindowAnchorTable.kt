package com.example.demo.parking

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.javatime.datetime

object AccessKeyTimeWindowAnchorTable :
    LongIdTable("access_key_time_window_anchor", "access_key_time_window_anchor_id") {
    val parkingLotId = long("parking_lot_id")
    val lpn = varchar("lpn", 9)
    val direction = enumerationByName("direction", 4, Direction::class)
    val duration = long("duration")
    val startInclusive = long("start_inclusive")
    val endExclusive = long("end_exclusive")
    val accessKey = varchar("access_key", 36)
    val active = bool("active").default(true)
    val registeredAt = datetime("registered_at")
    val lastModifiedAt = datetime("last_modified_at")
}
