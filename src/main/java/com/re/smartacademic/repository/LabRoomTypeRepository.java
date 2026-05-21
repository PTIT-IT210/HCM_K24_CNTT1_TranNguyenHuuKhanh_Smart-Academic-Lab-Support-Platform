package com.re.smartacademic.repository;

import com.re.smartacademic.entity.LabRoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LabRoomTypeRepository extends JpaRepository<LabRoomType, Integer> {
}