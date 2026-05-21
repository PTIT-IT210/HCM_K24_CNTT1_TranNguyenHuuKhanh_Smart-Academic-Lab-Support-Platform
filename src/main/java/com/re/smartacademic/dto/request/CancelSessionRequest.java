package com.re.smartacademic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelSessionRequest {

    @NotBlank(message = "Vui lòng nhập lý do hủy lịch")
    @Size(max = 500, message = "Lý do tối đa 500 ký tự")
    private String cancelReason;
}