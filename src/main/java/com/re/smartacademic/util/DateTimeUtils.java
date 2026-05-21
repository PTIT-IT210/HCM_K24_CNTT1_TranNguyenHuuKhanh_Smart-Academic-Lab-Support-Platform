package com.re.smartacademic.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class DateTimeUtils {

    private DateTimeUtils() {}

    /**
     * CORE-05: Kiểm tra ngày/giờ đặt lịch có nằm trong quá khứ không.
     * Trả về true nếu sessionDate + startTime <= thời điểm hiện tại.
     */
    public static boolean isPast(LocalDate date, LocalTime time) {
        return LocalDateTime.of(date, time).isBefore(LocalDateTime.now());
    }

    /**
     * CORE-09: Kiểm tra còn đủ thời gian để hủy lịch không.
     * Mặc định: phải hủy trước ít nhất 24 giờ so với giờ bắt đầu.
     */
    public static boolean isCancellable(LocalDate date, LocalTime time) {
        return isCancellable(date, time, 24);
    }

    /**
     * CORE-09: Overload cho phép tuỳ chỉnh số giờ tối thiểu.
     */
    public static boolean isCancellable(LocalDate date, LocalTime time, int hoursBeforeSession) {
        LocalDateTime sessionStart = LocalDateTime.of(date, time);
        LocalDateTime deadline     = sessionStart.minusHours(hoursBeforeSession);
        return LocalDateTime.now().isBefore(deadline);
    }
}