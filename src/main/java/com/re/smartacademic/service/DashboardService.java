package com.re.smartacademic.service;

import com.re.smartacademic.dto.response.DashboardStatsResponse;
import com.re.smartacademic.dto.response.LecturerStatsResponse;
import com.re.smartacademic.repository.BorrowingRecordRepository;
import com.re.smartacademic.repository.EquipmentRepository;
import com.re.smartacademic.repository.MentoringSessionRepository;
import com.re.smartacademic.repository.UserRepository;
import com.re.smartacademic.util.BorrowStatus;
import com.re.smartacademic.util.ChartDataMapper;
import com.re.smartacademic.util.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final MentoringSessionRepository sessionRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;

    /**
     * EXT-4: Thống kê tổng hợp cho Dashboard Admin.
     * Tất cả query đều dùng aggregate SQL, không dùng for-loop.
     */
    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {

        // Metric cards
        long totalStudents     = userRepository.countByRole(UserRole.STUDENT);
        long totalLecturers    = userRepository.countByRole(UserRole.LECTURER);
        long totalEquipments   = equipmentRepository.count();
        long totalBorrowActive = borrowingRecordRepository.countByStatus(BorrowStatus.ALLOCATED);

        // Biểu đồ session theo trạng thái
        List<Object[]> sessionStatusRows = sessionRepository.countGroupByStatus();
        Map<String, List<?>> sessionStatusChart = ChartDataMapper.toChartData(sessionStatusRows);

        // Top 5 giảng viên
        List<Object[]> top5Rows = sessionRepository.findTop5LecturersByCompletedSessions();
        List<LecturerStatsResponse> top5Lecturers = top5Rows.stream()
                .map(row -> LecturerStatsResponse.builder()
                        .lecturerId(((Number) row[0]).longValue())
                        .lecturerName((String) row[1])
                        .departmentName((String) row[2])
                        .totalSessions(((Number) row[3]).longValue())
                        .avgScore(((Number) row[4]).doubleValue())
                        .build())
                .toList();

        // Biểu đồ thiết bị đang được mượn theo danh mục
        List<Object[]> equipInUseRows = equipmentRepository.countInUseByCategory();
        Map<String, List<?>> equipmentInUseChart = ChartDataMapper.toChartData(equipInUseRows);

        return DashboardStatsResponse.builder()
                .totalStudents(totalStudents)
                .totalLecturers(totalLecturers)
                .totalEquipments(totalEquipments)
                .totalBorrowingActive(totalBorrowActive)
                .sessionStatusChart(sessionStatusChart)
                .top5Lecturers(top5Lecturers)
                .equipmentInUseChart(equipmentInUseChart)
                .build();
    }
}
