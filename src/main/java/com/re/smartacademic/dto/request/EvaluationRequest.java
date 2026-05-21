package com.re.smartacademic.dto.request;

import com.re.smartacademic.util.CompetencyLevel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class EvaluationRequest {

    @NotNull(message = "Điểm đánh giá không được để trống")
    @Min(value = 1, message = "Điểm tối thiểu là 1")
    @Max(value = 10, message = "Điểm tối đa là 10")
    private Integer score;

    @NotNull(message = "Vui lòng chọn mức năng lực")
    private CompetencyLevel competencyLevel;

    @NotBlank(message = "Nhận xét không được để trống")
    @Size(max = 1000, message = "Nhận xét tối đa 1000 ký tự")
    private String comments;

    @Size(max = 1000, message = "Khuyến nghị tối đa 1000 ký tự")
    private String recommendations;

    // Danh sách thiết bị giảng viên chỉ định cho sinh viên (có thể rỗng)
    @Valid
    private List<BorrowingDetailRequest> borrowingDetails;
}