package com.re.smartacademic.service;

import com.re.smartacademic.dto.request.EvaluationRequest;
import com.re.smartacademic.entity.*;
import com.re.smartacademic.repository.AcademicEvaluationRepository;
import com.re.smartacademic.repository.BorrowingRecordRepository;
import com.re.smartacademic.repository.EquipmentRepository;
import com.re.smartacademic.repository.MentoringSessionRepository;
import com.re.smartacademic.entity.*;
import com.re.smartacademic.exception.ResourceNotFoundException;
import com.re.smartacademic.repository.*;
import com.re.smartacademic.util.BorrowStatus;
import com.re.smartacademic.util.SessionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final MentoringSessionRepository sessionRepository;
    private final AcademicEvaluationRepository evaluationRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;
    private final EquipmentRepository equipmentRepository;

    /**
     * CORE-06: Giảng viên đánh giá buổi tư vấn.
     * Trong cùng transaction:
     *   1. Chuyển session status → COMPLETED
     *   2. Lưu đánh giá (AcademicEvaluation)
     *   3. Tạo phiếu mượn thiết bị nếu có (BorrowingRecord + BorrowingDetail)
     */
    @Transactional
    public void submitEvaluation(Long sessionId, EvaluationRequest request) {
        MentoringSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch tư vấn ID: " + sessionId));

        // Chuyển trạng thái session
        session.setStatus(SessionStatus.COMPLETED);
        sessionRepository.save(session);

        // Lưu đánh giá
        AcademicEvaluation evaluation = AcademicEvaluation.builder()
                .session(session)
                .score(request.getScore())
                .competencyLevel(request.getCompetencyLevel())
                .comments(request.getComments())
                .recommendations(request.getRecommendations())
                .build();
        evaluationRepository.save(evaluation);

        // Tạo phiếu mượn thiết bị nếu giảng viên chỉ định
        if (request.getBorrowingDetails() != null && !request.getBorrowingDetails().isEmpty()) {
            BorrowingRecord record = BorrowingRecord.builder()
                    .session(session)
                    .status(BorrowStatus.PENDING_ALLOCATION)
                    .build();

            request.getBorrowingDetails().forEach(detailReq -> {
                Equipment equipment = equipmentRepository.findById(detailReq.getEquipmentId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Không tìm thấy thiết bị ID: " + detailReq.getEquipmentId()));

                BorrowingDetail detail = BorrowingDetail.builder()
                        .borrowingRecord(record)
                        .equipment(equipment)
                        .quantityRequested(detailReq.getQuantityRequested())
                        .build();

                record.getDetails().add(detail);
            });

            borrowingRecordRepository.save(record);
        }
    }
}
