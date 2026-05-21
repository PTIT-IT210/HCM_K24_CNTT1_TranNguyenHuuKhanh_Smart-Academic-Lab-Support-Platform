package com.re.smartacademic.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lab_room_types")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabRoomType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;
}