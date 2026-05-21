package com.re.smartacademic.repository;

import com.re.smartacademic.entity.BorrowingRecord;
import com.re.smartacademic.util.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    Optional<BorrowingRecord> findBySessionId(Long sessionId);

    // ----------------------------------------------------------------
    // CORE-08: Admin xem danh sách phiếu chờ cấp phát
    // Fetch kèm details + equipment để tránh N+1 khi render
    // ----------------------------------------------------------------
    @Query("""
        SELECT DISTINCT br FROM BorrowingRecord br
        JOIN FETCH br.session ms
        JOIN FETCH ms.student s
        JOIN FETCH s.user su
        JOIN FETCH su.profile
        JOIN FETCH br.details bd
        JOIN FETCH bd.equipment
        WHERE br.status = :status
        ORDER BY br.createdAt ASC
    """)
    List<BorrowingRecord> findByStatusWithDetails(@Param("status") BorrowStatus status);

    // ----------------------------------------------------------------
    // EXT-4: Tổng số phiếu đang ở trạng thái ALLOCATED (đang mượn)
    // ----------------------------------------------------------------
    long countByStatus(BorrowStatus status);
}