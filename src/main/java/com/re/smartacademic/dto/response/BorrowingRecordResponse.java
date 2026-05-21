package com.re.smartacademic.dto.response;

import com.re.smartacademic.util.BorrowStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class BorrowingRecordResponse {
    private Long id;
    private Long sessionId;
    private String studentName;
    private String lecturerName;
    private BorrowStatus status;
    private LocalDateTime allocatedAt;
    private LocalDateTime returnedAt;
    private String notes;
    private List<BorrowingDetailResponse> details;
}