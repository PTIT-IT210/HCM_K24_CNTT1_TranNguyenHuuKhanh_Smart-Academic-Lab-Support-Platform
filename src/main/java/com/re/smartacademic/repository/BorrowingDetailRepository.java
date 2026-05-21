package com.re.smartacademic.repository;

import com.re.smartacademic.entity.BorrowingDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowingDetailRepository extends JpaRepository<BorrowingDetail, Long> {

    List<BorrowingDetail> findByBorrowingRecordId(Long borrowingRecordId);

    // ----------------------------------------------------------------
    // CORE-08: Kiểm tra tồn kho – lấy detail kèm equipment trong 1 query
    // Dùng để validate trước khi trừ kho, tránh N+1
    // ----------------------------------------------------------------
    @Query("""
        SELECT bd FROM BorrowingDetail bd
        JOIN FETCH bd.equipment
        WHERE bd.borrowingRecord.id = :recordId
    """)
    List<BorrowingDetail> findByRecordIdWithEquipment(@Param("recordId") Long recordId);
}