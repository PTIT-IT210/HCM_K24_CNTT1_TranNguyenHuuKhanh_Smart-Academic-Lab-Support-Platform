package com.re.smartacademic.entity;

import com.re.smartacademic.util.SessionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(
        name = "mentoring_sessions",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_lecturer_slot",
                columnNames = {"lecturer_id", "session_date", "start_time"}
        )
)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentoringSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturer_id", nullable = false)
    private Lecturer lecturer;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(columnDefinition = "TEXT")
    private String topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SessionStatus status = SessionStatus.PENDING;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancel_reason", columnDefinition = "TEXT")
    private String cancelReason;

    // ----------------------------------------------------------------
    // Quan hệ ngược 1-1 (mapped by bên AcademicEvaluation / BorrowingRecord)
    // Dùng trong JPQL JOIN FETCH và service layer
    // ----------------------------------------------------------------
    @OneToOne(mappedBy = "session", fetch = FetchType.LAZY)
    private AcademicEvaluation evaluation;

    @OneToOne(mappedBy = "session", fetch = FetchType.LAZY)
    private BorrowingRecord borrowingRecord;
}