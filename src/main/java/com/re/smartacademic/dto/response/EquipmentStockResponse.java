package com.re.smartacademic.dto.response;

import com.re.smartacademic.util.EquipmentCategory;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EquipmentStockResponse {
    private Long id;
    private String code;
    private String name;
    private EquipmentCategory category;
    private String unit;
    private int quantityTotal;
    private int quantityAvailable;
    private int quantityInUse;
}