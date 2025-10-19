package com.example.demo.parking

@JvmInline
value class LicensePlateNumber(
    val value: String,
) {
    override fun toString(): String = this.value
}
