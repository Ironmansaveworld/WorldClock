package com.example.worldclock.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Pure formatting helpers. Every city time is calculated from one instant with [ZoneId] rules,
 * so daylight saving time, half-hour offsets and date changes are handled by the platform tzdb.
 */
object ClockFormat {

  private val weekdayShort = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
  private val weekdayLong = listOf("星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日")

  fun hourMinute(time: ZonedDateTime): String = "${twoDigits(time.hour)}:${twoDigits(time.minute)}"

  fun second(time: ZonedDateTime): String = twoDigits(time.second)

  fun dateShort(time: ZonedDateTime): String =
    "${time.monthValue}月${time.dayOfMonth}日 ${weekdayShort[time.dayOfWeek.value - 1]}"

  fun dateLong(time: ZonedDateTime): String =
    "${time.monthValue}月${time.dayOfMonth}日 ${weekdayLong[time.dayOfWeek.value - 1]}"

  fun dayRelation(cityDate: LocalDate, localDate: LocalDate): String =
    when (val days = ChronoUnit.DAYS.between(localDate, cityDate)) {
      0L -> "今天"
      1L -> "明天"
      -1L -> "昨天"
      else -> if (days > 0) "$days 天后" else "${-days} 天前"
    }

  fun utcOffsetLabel(zone: ZoneId, instant: Instant): String {
    val offset: ZoneOffset = zone.rules.getOffset(instant)
    val id = offset.id
    return "UTC" + if (id == "Z") "+00:00" else id
  }

  fun offsetRelation(cityZone: ZoneId, localZone: ZoneId, instant: Instant): String {
    val cityOffset = cityZone.rules.getOffset(instant).totalSeconds
    val localOffset = localZone.rules.getOffset(instant).totalSeconds
    val difference = cityOffset - localOffset
    if (difference == 0) return "与本地时间相同"

    val absolute = abs(difference)
    val hours = absolute / 3600
    val minutes = (absolute % 3600) / 60
    val duration = buildString {
      if (hours > 0) append("$hours 小时")
      if (minutes > 0) {
        if (isNotEmpty()) append(" ")
        append("$minutes 分钟")
      }
    }
    return "比本地${if (difference > 0) "快" else "慢"} $duration"
  }

  private fun twoDigits(value: Int): String = value.toString().padStart(2, '0')
}
