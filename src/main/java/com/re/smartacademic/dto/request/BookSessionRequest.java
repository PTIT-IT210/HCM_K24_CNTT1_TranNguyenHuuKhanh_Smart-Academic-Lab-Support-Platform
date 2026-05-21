package com.re.smartacademic.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class BookSessionRequest {

    @NotNull(message = "Vui lòng chọn giảng viên")
    private Long lecturerId;

    @NotNull(message = "Vui lòng chọn ngày tư vấn")
    @Future(message = "Ngày tư vấn phải ở tương lai")
    private LocalDate sessionDate;

    @NotNull(message = "Vui lòng chọn giờ bắt đầu")
    private LocalTime startTime;

    @NotNull(message = "Vui lòng chọn giờ kết thúc")
    private LocalTime endTime;

    @Size(max = 500, message = "Chủ đề tối đa 500 ký tự")
    private String topic;
}