package com.xiaoai.islandnotify;

import android.content.SharedPreferences;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;

/** 以学校上次对时的本地日期为基准，正数表示铃声晚于课表。 */
final class CourseTimeCalibration {
    static final String KEY = "course_time_calibration";
    static final CourseTimeCalibration NONE = new CourseTimeCalibration(LocalDate.ofEpochDay(0), 0, 0);
    static final int MAX_DAILY_SECONDS = 60;
    private static final int MAX_OFFSET_SECONDS = 24 * 60 * 60 - 1;

    private final LocalDate baseDate;
    private final int baseSeconds;
    final int dailySeconds;

    private CourseTimeCalibration(LocalDate baseDate, int baseSeconds, int dailySeconds) {
        this.baseDate = baseDate;
        this.baseSeconds = baseSeconds;
        this.dailySeconds = dailySeconds;
    }

    static CourseTimeCalibration read(SharedPreferences prefs) {
        try {
            return decode(PrefsAccess.readConfigString(prefs, KEY, ""));
        } catch (ClassCastException ignored) {
            return NONE;
        }
    }

    // 三个值一次写入，跨进程监听器只会读到完整的一次校准。
    String encode() {
        return baseDate + "," + baseSeconds + "," + dailySeconds;
    }

    static CourseTimeCalibration decode(String value) {
        if (value == null || value.isEmpty()) return NONE;
        String[] parts = value.split(",", -1);
        if (parts.length != 3) return NONE;
        try {
            LocalDate date = LocalDate.parse(parts[0]);
            int base = Integer.parseInt(parts[1]);
            int daily = Integer.parseInt(parts[2]);
            if (Math.abs((long) daily) > MAX_DAILY_SECONDS || Math.abs((long) base) > MAX_OFFSET_SECONDS) return NONE;
            return new CourseTimeCalibration(date, base, daily);
        } catch (DateTimeException | NumberFormatException ignored) {
            return NONE;
        }
    }

    int offsetOn(LocalDate day) {
        long days = Math.max(0, day.toEpochDay() - baseDate.toEpochDay());
        long seconds = baseSeconds + days * dailySeconds;
        return (int) Math.max(-MAX_OFFSET_SECONDS, Math.min(MAX_OFFSET_SECONDS, seconds));
    }

    CourseTimeCalibration withOffset(LocalDate today, int seconds) {
        return new CourseTimeCalibration(today, seconds, dailySeconds);
    }

    CourseTimeCalibration withDailyOffset(LocalDate today, int seconds) {
        return new CourseTimeCalibration(today, offsetOn(today), seconds);
    }

    /** 仅捕获校时前尚未到点、校时后已经到点的事件，避免重放更早的提醒。 */
    static boolean crossedTrigger(long triggerMs, long nowMs, long advancedMs) {
        return triggerMs <= nowMs && triggerMs + advancedMs > nowMs;
    }

    static long timeMillis(LocalDate day, String time, int offsetSeconds) {
        if (time == null || time.isEmpty()) return -1;
        String[] parts = time.split(":");
        if (parts.length < 2) return -1;
        try {
            int hour = Integer.parseInt(parts[0].trim());
            int minute = Integer.parseInt(parts[1].trim());
            if (hour == 24 && minute == 0) {
                day = day.plusDays(1);
                hour = 0;
            }
            return day.atTime(hour, minute).atZone(ZoneId.systemDefault())
                    .plusSeconds(offsetSeconds).toInstant().toEpochMilli();
        } catch (DateTimeException | NumberFormatException ignored) {
            return -1;
        }
    }
}
