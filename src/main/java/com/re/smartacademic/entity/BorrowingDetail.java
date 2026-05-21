package com.re.smartacademic.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "borrowing_details",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_record_equipment",
                columnNames = {"borrowing_record_id", "equipment_id"}
        )
)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowingDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrowing_record_id", nullable = false)
    private BorrowingRecord borrowingRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(name = "quantity_requested", nullable = false)
    @Builder.Default
    private int quantityRequested = 1;

    // Số lượng thực tế xuất kho – cập nhật khi Admin xác nhận (CORE-08)
    @Column(name = "quantity_issued")
    @Builder.Default
    private int quantityIssued = 0;
}