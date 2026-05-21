package com.re.smartacademic.service;

import com.re.smartacademic.dto.request.BookSessionRequest;
import com.re.smartacademic.dto.request.CancelSessionRequest;
import com.re.smartacademic.dto.response.AcademicProfileResponse;
import com.re.smartacademic.dto.response.BorrowingDetailResponse;
import com.re.smartacademic.dto.response.SessionResponse;
import com.re.smartacademic.entity.*;
import com.re.smartacademic.repository.*;
import com.re.smartacademic.entity.*;
import com.re.smartacademic.exception.CancellationNotAllowedException;
import com.re.smartacademic.exception.ConflictScheduleException;
import com.re.smartacademic.exception.PastDateException;
import com.re.smartacademic.exception.ResourceNotFoundException;
import com.re.smartacademic.repository.*;
import com.re.smartacademic.util.DateTimeUtils;
import com.re.smartacademic.util.SessionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
@RequiredArgsConstructor
public class MentoringService {

    private final MentoringSessionRepository sessionRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final DepartmentRepository departmentRepository;
    private final AcademicEvaluationRepository evaluationRepository;

    // ----------------------------------------------------------------
    // Lấy danh sách khoa (cho dropdown)
    // ----------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // ----------------------------------------------------------------
    // Lấy danh sách giảng viên theo khoa (CORE-05)
    // ----------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<Lecturer> getLecturersByDepartment(Integer departmentId) {
        return lecturerRepository.findByDepartmentIdWithProfile(departmentId);
    }

    // ----------------------------------------------------------------
    // CORE-05: Đặt lịch tư vấn
    // ----------------------------------------------------------------
    @Transactional
    public void bookSession(Long userId, BookSessionRequest request) {
        // Kiểm tra ngày quá khứ
        if (DateTimeUtils.isPast(request.getSessionDate(), request.getStartTime())) {
            throw new PastDateException("Không thể đặt lịch trong quá khứ.");
        }

        // Kiểm tra xung đột lịch giảng viên
        boolean conflict = sessionRepository.existsByLecturerIdAndSessionDateAndStartTimeAndStatusNot(
                request.getLecturerId(),
                request.getSessionDate(),
                request.getStartTime(),
                SessionStatus.CANCELLED
        );
        if (conflict) {
            throw new ConflictScheduleException("Giảng viên đã có lịch vào thời gian này.");
        }

        // Tìm student theo userId
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ sinh viên."));

        // Tìm lecturer
        Lecturer lecturer = lecturerRepository.findById(request.getLecturerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giảng viên."));

        MentoringSession session = MentoringSession.builder()
                .student(student)
                .lecturer(lecturer)
                .sessionDate(request.getSessionDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .topic(request.getTopic())
                .status(SessionStatus.PENDING)
                .build();

        sessionRepository.save(session);
    }

    // ----------------------------------------------------------------
    // Danh sách lịch tư vấn của sinh viên
    // ----------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<SessionResponse> getSessionsByStudent(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ sinh viên."));

        return sessionRepository.findHistoryByStudentId(student.getId())
                .stream().map(this::toSessionResponse).toList();
    }

    // ----------------------------------------------------------------
    // CORE-09: Hủy lịch tư vấn
    // ----------------------------------------------------------------
    @Transactional
    public void cancelSession(Long userId, Long sessionId, CancelSessionRequest request) {
        MentoringSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch tư vấn."));

        // Kiểm tra quyền: chỉ sinh viên sở hữu mới được hủy
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ sinh viên."));

        if (!session.getStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException("Bạn không có quyền hủy lịch này.");
        }

        // Kiểm tra trạng thái: chỉ hủy được nếu đang PENDING
        if (session.getStatus() != SessionStatus.PENDING) {
            throw new CancellationNotAllowedException("Chỉ có thể hủy lịch đang chờ xác nhận.");
        }

        // Kiểm tra thời gian: phải trước ít nhất 24h
        if (!DateTimeUtils.isCancellable(session.getSessionDate(), session.getStartTime())) {
            throw new CancellationNotAllowedException("Không thể hủy lịch trong vòng 24 giờ trước buổi tư vấn.");
        }

        session.setStatus(SessionStatus.CANCELLED);
        session.setCancelledAt(LocalDateTime.now());
        session.setCancelReason(request.getCancelReason());
        sessionRepository.save(session);
    }

    // ----------------------------------------------------------------
    // CORE-06: Giảng viên xem danh sách session chờ xác nhận
    // ----------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<SessionResponse> getPendingSessionsByLecturer(Long userId) {
        Lecturer lecturer = lecturerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ giảng viên."));

        return sessionRepository.findByLecturerIdAndStatus(lecturer.getId(), SessionStatus.PENDING)
                .stream().map(this::toSessionResponse).toList();
    }

    // ----------------------------------------------------------------
    // Lấy chi tiết session theo ID
    // ----------------------------------------------------------------
    @Transactional(readOnly = true)
    public SessionResponse getSessionById(Long sessionId) {
        MentoringSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch tư vấn ID: " + sessionId));
        return toSessionResponse(session);
    }

    // ----------------------------------------------------------------
    // CORE-07: Hồ sơ học thuật liên kết (JOIN nhiều bảng)
    // ----------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<AcademicProfileResponse> getAcademicHistory(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ sinh viên."));

        List<MentoringSession> sessions = sessionRepository.findHistoryByStudentId(student.getId());
        log.info("=== DEBUG sessions: {}", sessions);   // null hay empty list?


        return sessions.stream().map(session -> {
            // Tìm đánh giá nếu có
            AcademicEvaluation evaluation = evaluationRepository
                    .findBySessionId(session.getId()).orElse(null);

            // Tìm danh sách thiết bị đã mượn
            BorrowingRecord borrowingRecord = session.getBorrowingRecord();
            List<BorrowingDetailResponse> borrowedEquipments = Collections.emptyList();
            if (borrowingRecord != null && borrowingRecord.getDetails() != null) {
                borrowedEquipments = borrowingRecord.getDetails().stream()
                        .map(detail -> BorrowingDetailResponse.builder()
                                .equipmentId(detail.getEquipment().getId())
                                .equipmentCode(detail.getEquipment().getCode())
                                .equipmentName(detail.getEquipment().getName())
                                .category(detail.getEquipment().getCategory())
                                .unit(detail.getEquipment().getUnit())
                                .quantityRequested(detail.getQuantityRequested())
                                .quantityIssued(detail.getQuantityIssued())
                                .build())
                        .toList();
            }

            return AcademicProfileResponse.builder()
                    .sessionId(session.getId())
                    .lecturerName(session.getLecturer().getUser().getProfile().getFullName())
                    .departmentName(session.getLecturer().getDepartment().getName())
                    .sessionDate(session.getSessionDate())
                    .startTime(session.getStartTime())
                    .endTime(session.getEndTime())
                    .topic(session.getTopic())
                    .sessionStatus(session.getStatus())
                    .score(evaluation != null ? evaluation.getScore() : null)
                    .competencyLevel(evaluation != null ? evaluation.getCompetencyLevel() : null)
                    .comments(evaluation != null ? evaluation.getComments() : null)
                    .recommendations(evaluation != null ? evaluation.getRecommendations() : null)
                    .borrowStatus(borrowingRecord != null ? borrowingRecord.getStatus() : null)
                    .borrowedEquipments(borrowedEquipments)
                    .build();
        }).collect(Collectors.toList());
    }

    // ----------------------------------------------------------------
    // Helper: Entity → SessionResponse
    // ----------------------------------------------------------------
    private SessionResponse toSessionResponse(MentoringSession session) {
        return SessionResponse.builder()
                .id(session.getId())
                .studentName(session.getStudent().getUser().getProfile().getFullName())
                .lecturerName(session.getLecturer().getUser().getProfile().getFullName())
                .departmentName(session.getLecturer().getDepartment().getName())
                .sessionDate(session.getSessionDate())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .topic(session.getTopic())
                .status(session.getStatus())
                .cancelReason(session.getCancelReason())
                .build();
    }
}
