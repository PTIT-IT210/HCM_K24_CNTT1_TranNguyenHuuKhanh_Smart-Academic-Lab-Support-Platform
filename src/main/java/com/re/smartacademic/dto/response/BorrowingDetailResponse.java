package com.re.smartacademic.dto.response;

import com.re.smartacademic.util.EquipmentCategory;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BorrowingDetailResponse {
    private Long equipmentId;
    private String equipmentCode;
    private String equipmentName;
    private EquipmentCategory category;
    private String unit;
    private int quantityRequested;
    private int quantityIssued;
}