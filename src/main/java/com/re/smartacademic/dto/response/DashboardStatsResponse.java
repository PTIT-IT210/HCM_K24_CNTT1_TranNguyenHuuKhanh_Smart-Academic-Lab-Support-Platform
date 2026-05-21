package com.re.smartacademic.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@Builder
public class DashboardStatsResponse {

    // Metric cards
    private long totalStudents;
    private long totalLecturers;
    private long totalEquipments;
    private long totalBorrowingActive;  // Số phiếu đang ALLOCATED

    // Biểu đồ tròn: phân bố session theo trạng thái
    // { "labels": ["PENDING","COMPLETED",...], "data": [3, 10,...] }
    private Map<String, List<?>> sessionStatusChart;

    // Bảng top 5 giảng viên
    private List<LecturerStatsResponse> top5Lecturers;

    // Bảng tồn kho thiết bị đang được mượn theo danh mục
    // { "labels": ["DEVICE","TOOL",...], "data": [5, 2,...] }
    private Map<String, List<?>> equipmentInUseChart;
}