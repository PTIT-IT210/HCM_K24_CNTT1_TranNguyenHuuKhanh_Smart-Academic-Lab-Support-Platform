package com.re.smartacademic.dto.request;

import com.re.smartacademic.util.EquipmentCategory;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipmentRequest {

    @NotBlank(message = "Mã thiết bị không được để trống")
    @Size(max = 30, message = "Mã thiết bị tối đa 30 ký tự")
    private String code;

    @NotBlank(message = "Tên thiết bị không được để trống")
    @Size(max = 200, message = "Tên thiết bị tối đa 200 ký tự")
    private String name;

    @NotNull(message = "Vui lòng chọn danh mục")
    private EquipmentCategory category;

    private Integer labRoomTypeId;

    @NotNull(message = "Tổng số lượng không được để trống")
    @Min(value = 0, message = "Tổng số lượng không được âm")
    private Integer quantityTotal;

    @NotNull(message = "Số lượng khả dụng không được để trống")
    @Min(value = 0, message = "Số lượng khả dụng không được âm")
    private Integer quantityAvailable;

    @NotBlank(message = "Đơn vị không được để trống")
    @Size(max = 30, message = "Đơn vị tối đa 30 ký tự")
    private String unit;

    @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự")
    private String description;
}