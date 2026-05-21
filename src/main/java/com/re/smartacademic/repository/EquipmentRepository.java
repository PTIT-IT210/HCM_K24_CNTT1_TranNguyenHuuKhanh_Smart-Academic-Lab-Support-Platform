package com.re.smartacademic.repository;

import com.re.smartacademic.entity.Equipment;
import com.re.smartacademic.util.EquipmentCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    boolean existsByCode(String code);

    // ----------------------------------------------------------------
    // CORE-04: Tách 2 query riêng để tránh lỗi so sánh null enum
    // trong JPQL (Hibernate không xử lý :param IS NULL với enum tốt)
    // ----------------------------------------------------------------

    // Khi KHÔNG lọc theo category
    @Query("""
        SELECT e FROM Equipment e
        WHERE e.active = true
        AND (:keyword IS NULL
             OR LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(e.code) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<Equipment> searchActiveNoCategory(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // Khi CÓ lọc theo category
    @Query("""
        SELECT e FROM Equipment e
        WHERE e.active = true
        AND e.category = :category
        AND (:keyword IS NULL
             OR LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(e.code) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<Equipment> searchActiveWithCategory(
            @Param("keyword")  String keyword,
            @Param("category") EquipmentCategory category,
            Pageable pageable
    );

    // ----------------------------------------------------------------
    // CORE-06: Thiết bị còn hàng cho giảng viên chọn
    // ----------------------------------------------------------------
    @Query("""
        SELECT e FROM Equipment e
        WHERE e.active = true
        AND e.quantityAvailable > 0
        ORDER BY e.category, e.name
    """)
    List<Equipment> findAllAvailable();

    // ----------------------------------------------------------------
    // CORE-08: Trừ tồn kho
    // ----------------------------------------------------------------
    @Modifying
    @Query("""
        UPDATE Equipment e
        SET e.quantityAvailable = e.quantityAvailable - :qty
        WHERE e.id = :id
        AND e.quantityAvailable >= :qty
    """)
    int decreaseStock(@Param("id") Long id, @Param("qty") int qty);

    // ----------------------------------------------------------------
    // EXT-4: Thống kê thiết bị đang mượn theo danh mục
    // ----------------------------------------------------------------
    @Query("""
        SELECT e.category, SUM(bd.quantityIssued)
        FROM BorrowingDetail bd
        JOIN bd.equipment e
        JOIN bd.borrowingRecord br
        WHERE br.status = 'ALLOCATED'
        GROUP BY e.category
    """)
    List<Object[]> countInUseByCategory();
}