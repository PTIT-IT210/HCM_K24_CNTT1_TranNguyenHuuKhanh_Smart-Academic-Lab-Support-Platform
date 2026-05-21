package com.re.smartacademic.repository;

import com.re.smartacademic.entity.MentoringSession;
import com.re.smartacademic.util.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface MentoringSessionRepository extends JpaRepository<MentoringSession, Long> {

    // ----------------------------------------------------------------
    // CORE-05: Kiểm tra xung đột lịch giảng viên
    // Chặn trùng slot: cùng lecturer + cùng ngày + cùng start_time
    // Bỏ qua session đã CANCELLED vì slot đó đã được giải phóng (CORE-09)
    // ----------------------------------------------------------------
    boolean existsByLecturerIdAndSessionDateAndStartTimeAndStatusNot(
            Long lecturerId,
            LocalDate sessionDate,
            LocalTime startTime,
            SessionStatus status
    );

    // ----------------------------------------------------------------
    // CORE-07: Lịch sử tư vấn của sinh viên – fetch đủ data, tránh N+1
    // ----------------------------------------------------------------
    @Query("""
        SELECT ms FROM MentoringSession ms
        JOIN FETCH ms.lecturer l
        JOIN FETCH l.user lu
        JOIN FETCH lu.profile
        LEFT JOIN FETCH ms.borrowingRecord br
        WHERE ms.student.id = :studentId
        ORDER BY ms.sessionDate DESC, ms.startTime DESC
    """)
    List<MentoringSession> findHistoryByStudentId(@Param("studentId") Long studentId);

    // ----------------------------------------------------------------
    // CORE-06: Giảng viên xem danh sách chờ xác nhận
    // ----------------------------------------------------------------
    @Query("""
        SELECT ms FROM MentoringSession ms
        JOIN FETCH ms.student s
        JOIN FETCH s.user su
        JOIN FETCH su.profile
        WHERE ms.lecturer.id = :lecturerId
        AND ms.status = :status
        ORDER BY ms.sessionDate ASC, ms.startTime ASC
    """)
    List<MentoringSession> findByLecturerIdAndStatus(
            @Param("lecturerId") Long lecturerId,
            @Param("status") SessionStatus status
    );

    // ----------------------------------------------------------------
    // EXT-4: Thống kê số session theo từng trạng thái (không dùng for-loop)
    // Trả về [status, count] – dùng cho Dashboard Admin
    // ----------------------------------------------------------------
    @Query("""
        SELECT ms.status, COUNT(ms)
        FROM MentoringSession ms
        GROUP BY ms.status
    """)
    List<Object[]> countGroupByStatus();

    // ----------------------------------------------------------------
    // EXT-4: Top 5 giảng viên có lượt tư vấn COMPLETED nhiều nhất
    // ----------------------------------------------------------------
    @Query("""
        SELECT l.id,
               up.fullName,
               d.name,
               COUNT(ms.id) AS totalSessions,
               COALESCE(AVG(ae.score), 0) AS avgScore
        FROM MentoringSession ms
        JOIN ms.lecturer l
        JOIN l.user lu
        JOIN lu.profile up
        JOIN l.department d
        LEFT JOIN ms.evaluation ae
        WHERE ms.status = 'COMPLETED'
        GROUP BY l.id, up.fullName, d.name
        ORDER BY totalSessions DESC
        LIMIT 5
    """)
    List<Object[]> findTop5LecturersByCompletedSessions();
}