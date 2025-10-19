package com.example.demo.parking

import java.util.UUID
import java.util.UUID.randomUUID

@JvmInline
value class IdempotencyKey(
    val value: String,
) {
    companion object {
        fun generate(): IdempotencyKey {
            val uuid = randomUUID()
            return IdempotencyKey("$uuid")
        }

        fun from(value: String): IdempotencyKey {
            val uuid = UUID.nameUUIDFromBytes(value.toByteArray())
            return IdempotencyKey("$uuid")
        }
    }
}
