package com.re.smartacademic.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LecturerStatsResponse {
    private Long lecturerId;
    private String lecturerName;
    private String departmentName;
    private long totalSessions;
    private double avgScore;
}