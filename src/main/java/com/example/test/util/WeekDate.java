package com.example.test.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

public class WeekDate {
    public static LocalDate startOfCurrentWeek() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
