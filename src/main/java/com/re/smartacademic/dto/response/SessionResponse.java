package com.re.smartacademic.dto.response;

import com.re.smartacademic.util.SessionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Builder
public class SessionResponse {
    private Long id;

    // Thông tin sinh viên — cần cho trang evaluate
    private Long studentId;
    private String studentName;
    private String studentCode;

    // Thông tin giảng viên
    private Long lecturerId;
    private String lecturerName;
    private String departmentName;

    // Thời gian
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;

    // Nội dung
    private String topic;
    private SessionStatus status;
    private String cancelReason;
}