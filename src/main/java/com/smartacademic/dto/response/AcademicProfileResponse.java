package com.smartacademic.dto.response;

import com.smartacademic.util.BorrowStatus;
import com.smartacademic.util.CompetencyLevel;
import com.smartacademic.util.SessionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Builder
public class AcademicProfileResponse {

    // Thông tin buổi tư vấn
    private Long sessionId;
    private String lecturerName;
    private String departmentName;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String topic;
    private SessionStatus sessionStatus;

    // Đánh giá (có thể null nếu chưa đánh giá)
    private Byte score;
    private CompetencyLevel competencyLevel;
    private String comments;
    private String recommendations;

    // Danh sách thiết bị đã mượn (có thể rỗng)
    private BorrowStatus borrowStatus;
    private List<BorrowingDetailResponse> borrowedEquipments;
}