package com.example.worldclock.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ClockFormatTest {

  private val shanghai = ZoneId.of("Asia/Shanghai")
  private val instant: Instant = Instant.parse("2026-12-24T02:40:33Z")
  private val local: ZonedDateTime = instant.atZone(shanghai)

  @Test
  fun localClockUsesPadded24HourTimeAndChineseDate() {
    assertEquals("10:40", ClockFormat.hourMinute(local))
    assertEquals("33", ClockFormat.second(local))
    assertEquals("12月24日 周四", ClockFormat.dateShort(local))
    assertEquals("12月24日 星期四", ClockFormat.dateLong(local))
    assertEquals("UTC+08:00", ClockFormat.utcOffsetLabel(shanghai, instant))
  }

  @Test
  fun singleDigitFieldsAreZeroPadded() {
    val morning = Instant.parse("2026-01-05T01:02:03Z").atZone(shanghai)
    assertEquals("09:02", ClockFormat.hourMinute(morning))
    assertEquals("03", ClockFormat.second(morning))
    assertEquals("1月5日 周一", ClockFormat.dateShort(morning))
  }

  @Test
  fun tokyoIsOneHourAheadAndOnTheSameDate() {
    val tokyo = ZoneId.of("Asia/Tokyo")
    val cityTime = instant.atZone(tokyo)

    assertEquals("11:40", ClockFormat.hourMinute(cityTime))
    assertEquals("今天", ClockFormat.dayRelation(cityTime.toLocalDate(), local.toLocalDate()))
    assertEquals("比本地快 1 小时", ClockFormat.offsetRelation(tokyo, shanghai, instant))
    assertEquals("UTC+09:00", ClockFormat.utcOffsetLabel(tokyo, instant))
  }

  @Test
  fun newYorkIsThirteenHoursBehindAndOnThePreviousDate() {
    val newYork = ZoneId.of("America/New_York")
    val cityTime = instant.atZone(newYork)

    assertEquals("21:40", ClockFormat.hourMinute(cityTime))
    assertEquals("12月23日 周三", ClockFormat.dateShort(cityTime))
    assertEquals("昨天", ClockFormat.dayRelation(cityTime.toLocalDate(), local.toLocalDate()))
    assertEquals("比本地慢 13 小时", ClockFormat.offsetRelation(newYork, shanghai, instant))
    assertEquals("UTC-05:00", ClockFormat.utcOffsetLabel(newYork, instant))
  }

  @Test
  fun sydneyIsThreeHoursAheadInDecember() {
    val sydney = ZoneId.of("Australia/Sydney")
    assertEquals("13:40", ClockFormat.hourMinute(instant.atZone(sydney)))
    assertEquals("比本地快 3 小时", ClockFormat.offsetRelation(sydney, shanghai, instant))
  }

  @Test
  fun daylightSavingIsAppliedFromThePlatformTimeZoneRules() {
    val london = ZoneId.of("Europe/London")
    val winter = Instant.parse("2026-12-24T02:40:33Z")
    val summer = Instant.parse("2026-07-01T12:00:00Z")

    assertEquals("比本地慢 8 小时", ClockFormat.offsetRelation(london, shanghai, winter))
    assertEquals("比本地慢 7 小时", ClockFormat.offsetRelation(london, shanghai, summer))
    assertEquals("UTC+00:00", ClockFormat.utcOffsetLabel(london, winter))
    assertEquals("UTC+01:00", ClockFormat.utcOffsetLabel(london, summer))
  }

  @Test
  fun fractionalHourOffsetsAreDescribedInHoursAndMinutes() {
    assertEquals(
      "比本地慢 2 小时 30 分钟",
      ClockFormat.offsetRelation(ZoneId.of("Asia/Kolkata"), shanghai, instant),
    )
    assertEquals(
      "比本地慢 2 小时 15 分钟",
      ClockFormat.offsetRelation(ZoneId.of("Asia/Kathmandu"), shanghai, instant),
    )
  }

  @Test
  fun sameZoneHasNoDifference() {
    assertEquals("与本地时间相同", ClockFormat.offsetRelation(shanghai, shanghai, instant))
  }

  @Test
  fun dayRelationHandlesNearAndDistantDates() {
    val today = LocalDate.of(2026, 12, 24)
    assertEquals("今天", ClockFormat.dayRelation(today, today))
    assertEquals("明天", ClockFormat.dayRelation(today.plusDays(1), today))
    assertEquals("昨天", ClockFormat.dayRelation(today.minusDays(1), today))
    assertEquals("2 天后", ClockFormat.dayRelation(today.plusDays(2), today))
    assertEquals("3 天前", ClockFormat.dayRelation(today.minusDays(3), today))
  }

  @Test
  fun utcOffsetLabelsCoverZeroAndNegativeOffsets() {
    assertEquals("UTC+00:00", ClockFormat.utcOffsetLabel(ZoneOffset.UTC, instant))
    assertEquals("UTC+05:30", ClockFormat.utcOffsetLabel(ZoneOffset.ofHoursMinutes(5, 30), instant))
    assertEquals("UTC-03:30", ClockFormat.utcOffsetLabel(ZoneOffset.ofHoursMinutes(-3, -30), instant))
  }
}
