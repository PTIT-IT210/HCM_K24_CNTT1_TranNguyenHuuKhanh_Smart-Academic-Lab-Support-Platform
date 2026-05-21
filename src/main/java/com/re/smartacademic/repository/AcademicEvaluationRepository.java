package com.re.smartacademic.repository;

import com.re.smartacademic.entity.AcademicEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AcademicEvaluationRepository extends JpaRepository<AcademicEvaluation, Long> {

    Optional<AcademicEvaluation> findBySessionId(Long sessionId);

    boolean existsBySessionId(Long sessionId);
}