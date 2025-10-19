package com.example.demo.parking

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant

class TimeWindowPolicyTests {
    @Test
    @DisplayName("RELATIVE 전략은 [anchor, anchor + duration] 구간을 생성한다")
    fun `relative strategy returns anchor to anchor plus duration`() {
        val anchor = Instant.ofEpochSecond(1_700_000_000)
        val duration = Duration.ofSeconds(90)
        val policy =
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.RELATIVE,
                duration = duration,
            )

        val window = policy.generate(anchor)

        assertThat(window.startInclusive).isEqualTo(anchor)
        assertThat(window.endExclusive).isEqualTo(anchor.plusSeconds(90))
        assertThat(window.duration).isEqualTo(duration)
    }

    @Test
    @DisplayName("FIXED 전략: 오프셋 0초이면 epoch 기준 경계로 정렬한다")
    fun `fixed strategy aligns to duration boundaries with zero offset`() {
        val anchor = Instant.ofEpochSecond(1_700_000_165) // 45s into the minute
        val duration = Duration.ofSeconds(60)
        val policy =
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.FIXED,
                duration = duration,
                offset = Duration.ZERO,
            )

        val window = policy.generate(anchor)

        val expectedStart = Instant.ofEpochSecond(1_700_000_160) // aligned to epoch-based 60s boundary
        val expectedEnd = expectedStart.plusSeconds(60)

        assertThat(window.startInclusive).isEqualTo(expectedStart)
        assertThat(window.endExclusive).isEqualTo(expectedEnd)
        assertThat(window.duration).isEqualTo(duration)
    }

    @Test
    @DisplayName("RELATIVE 전략: 오프셋이 0이 아니면 IllegalArgumentException 발생")
    fun `fixed strategy throws when offset is non zero`() {
        val duration = Duration.ofSeconds(60)
        assertThatThrownBy {
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.RELATIVE,
                duration = duration,
                offset = Duration.ofSeconds(30),
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("offset is not applicable when using RELATIVE strategy")
    }

    @Test
    @DisplayName("RELATIVE 전략: 음수 오프셋도 허용되지 않으며 IllegalArgumentException 발생")
    fun `fixed strategy throws when offset is negative`() {
        val duration = Duration.ofSeconds(60)
        assertThatThrownBy {
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.RELATIVE,
                duration = duration,
                offset = Duration.ofSeconds(-30),
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("offset is not applicable when using RELATIVE strategy")
    }

    @Test
    @DisplayName("Accessor 기반 generate는 Instant 기반 generate에 위임한다")
    fun `generate using Accessor delegates to generate using Instant`() {
        val anchor = Instant.ofEpochSecond(1_700_000_010)
        val duration = Duration.ofSeconds(20)
        val policy =
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.RELATIVE,
                duration = duration,
            )

        val accessor =
            Accessor.of(
                parkingLotId = 1L,
                licensePlateNumber = LicensePlateNumber("12가3456"),
                direction = Direction.IN,
                accessedAt = anchor,
            )

        val window = policy.generate(accessor)

        assertThat(window.startInclusive).isEqualTo(anchor)
        assertThat(window.endExclusive).isEqualTo(anchor.plusSeconds(20))
        assertThat(window.duration).isEqualTo(duration)
    }

    @Test
    @DisplayName("유효성: duration은 양수여야 한다 (0 금지)")
    fun `duration must be positive - zero rejected`() {
        assertThatThrownBy {
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.RELATIVE,
                duration = Duration.ZERO,
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("duration must be positive")
    }

    @Test
    @DisplayName("유효성: duration은 양수여야 한다 (음수 금지)")
    fun `duration must be positive - negative rejected`() {
        assertThatThrownBy {
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.RELATIVE,
                duration = Duration.ofSeconds(-1),
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("duration must be positive")
    }

    @Test
    @DisplayName("유효성: duration은 정수 초 단위여야 한다 (밀리초 불가)")
    fun `duration must be whole seconds`() {
        assertThatThrownBy {
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.RELATIVE,
                duration = Duration.ofMillis(1500),
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("duration must be whole seconds")
    }

    @Test
    @DisplayName("유효성: offset은 정수 초 단위여야 한다 (밀리초 불가)")
    fun `offset must be whole seconds`() {
        assertThatThrownBy {
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.FIXED,
                duration = Duration.ofSeconds(60),
                offset = Duration.ofMillis(1500),
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("offset must be whole seconds")
    }

    @Test
    @DisplayName("FIXED 전략: 양수 오프셋이 있으면 해당 오프셋으로 경계가 이동한다")
    fun `fixed strategy aligns with positive non-zero offset`() {
        val anchor = Instant.ofEpochSecond(1_700_000_165) // 45s into the minute
        val duration = Duration.ofSeconds(60)
        val offset = Duration.ofSeconds(15)
        val policy =
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.FIXED,
                duration = duration,
                offset = offset,
            )

        val window = policy.generate(anchor)

        val expectedStart = Instant.ofEpochSecond(1_700_000_115) // boundary shifted by +15s
        val expectedEnd = expectedStart.plusSeconds(60)

        assertThat(window.startInclusive).isEqualTo(expectedStart)
        assertThat(window.endExclusive).isEqualTo(expectedEnd)
    }

    @Test
    @DisplayName("FIXED 전략: 음수 오프셋은 정규화되어 동일한 양수 오프셋과 동일하게 동작한다")
    fun `fixed strategy normalizes negative offset`() {
        val anchor = Instant.ofEpochSecond(1_700_000_165) // 45s into the minute
        val duration = Duration.ofSeconds(60)
        val negOffset = Duration.ofSeconds(-15)
        val posEquivalent = Duration.ofSeconds(45) // -15 mod 60 == 45

        val policyNeg =
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.FIXED,
                duration = duration,
                offset = negOffset,
            )
        val policyPos =
            TimeWindowPolicy(
                parkingLotId = 1L,
                timeWindowGenerationStrategy = TimeWindowGenerationStrategy.FIXED,
                duration = duration,
                offset = posEquivalent,
            )

        val windowNeg = policyNeg.generate(anchor)
        val windowPos = policyPos.generate(anchor)

        assertThat(windowNeg).isEqualTo(windowPos)
    }
}
