package com.re.smartacademic.entity;

import com.re.smartacademic.util.EquipmentCategory;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "equipments")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Equipment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EquipmentCategory category = EquipmentCategory.DEVICE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_room_type_id")
    private LabRoomType labRoomType;

    @Column(name = "quantity_total", nullable = false)
    @Builder.Default
    private int quantityTotal = 0;

    @Column(name = "quantity_available", nullable = false)
    @Builder.Default
    private int quantityAvailable = 0;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String unit = "cái";

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;
}