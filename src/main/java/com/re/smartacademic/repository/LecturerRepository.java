package com.re.smartacademic.repository;

import com.re.smartacademic.entity.Lecturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LecturerRepository extends JpaRepository<Lecturer, Long> {

    Optional<Lecturer> findByUserId(Long userId);

    // Lấy danh sách giảng viên theo khoa – dùng ở CORE-05 (sinh viên chọn khoa → lọc GV)
    List<Lecturer> findByDepartmentId(Integer departmentId);

    // Fetch kèm user + profile để tránh N+1 khi render danh sách
    @Query("""
        SELECT l FROM Lecturer l
        JOIN FETCH l.user u
        JOIN FETCH u.profile
        WHERE l.department.id = :departmentId
    """)
    List<Lecturer> findByDepartmentIdWithProfile(Integer departmentId);
}