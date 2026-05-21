package com.re.smartacademic.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BorrowingDetailRequest {

    @NotNull(message = "Vui lòng chọn thiết bị")
    private Long equipmentId;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng ít nhất là 1")
    private Integer quantityRequested;
}