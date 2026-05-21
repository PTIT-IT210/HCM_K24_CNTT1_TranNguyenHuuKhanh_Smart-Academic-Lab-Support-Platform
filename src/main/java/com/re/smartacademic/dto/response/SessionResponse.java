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
    private String studentName;
    private String lecturerName;
    private String departmentName;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String topic;
    private SessionStatus status;
    private String cancelReason;
}