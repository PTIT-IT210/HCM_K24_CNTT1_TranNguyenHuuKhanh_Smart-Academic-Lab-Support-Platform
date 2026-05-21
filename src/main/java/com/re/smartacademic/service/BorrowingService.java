package com.re.smartacademic.service;

import com.re.smartacademic.dto.response.BorrowingDetailResponse;
import com.re.smartacademic.dto.response.BorrowingRecordResponse;
import com.re.smartacademic.entity.BorrowingDetail;
import com.re.smartacademic.entity.BorrowingRecord;
import com.re.smartacademic.exception.InsufficientStockException;
import com.re.smartacademic.exception.ResourceNotFoundException;
import com.re.smartacademic.repository.BorrowingDetailRepository;
import com.re.smartacademic.repository.BorrowingRecordRepository;
import com.re.smartacademic.repository.EquipmentRepository;
import com.re.smartacademic.util.BorrowStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowingService {

    private final BorrowingRecordRepository recordRepository;
    private final BorrowingDetailRepository detailRepository;
    private final EquipmentRepository equipmentRepository;

    /**
     * CORE-08: Lấy danh sách phiếu mượn theo trạng thái.
     */
    @Transactional(readOnly = true)
    public List<BorrowingRecordResponse> getByStatus(BorrowStatus status) {
        return recordRepository.findByStatusWithDetails(status)
                .stream().map(this::toResponse).toList();
    }

    /**
     * CORE-08: Admin xác nhận xuất kho.
     * Trừ tồn kho cho từng thiết bị, cập nhật quantityIssued.
     */
    @Transactional
    public void confirmAllocation(Long recordId) {
        BorrowingRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu mượn ID: " + recordId));

        // Lấy details kèm equipment
        List<BorrowingDetail> details = detailRepository.findByRecordIdWithEquipment(recordId);

        for (BorrowingDetail detail : details) {
            int qty = detail.getQuantityRequested();

            // Trừ tồn kho – nếu không đủ → ném exception
            int rowsUpdated = equipmentRepository.decreaseStock(detail.getEquipment().getId(), qty);
            if (rowsUpdated == 0) {
                throw new InsufficientStockException(
                        "Thiết bị \"" + detail.getEquipment().getName() + "\" không đủ tồn kho.");
            }

            // Cập nhật số lượng thực tế xuất
            detail.setQuantityIssued(qty);
            detailRepository.save(detail);
        }

        // Chuyển trạng thái
        record.setStatus(BorrowStatus.ALLOCATED);
        record.setAllocatedAt(LocalDateTime.now());
        recordRepository.save(record);
    }

    // ----------------------------------------------------------------
    // Helper: Entity → Response
    // ----------------------------------------------------------------
    private BorrowingRecordResponse toResponse(BorrowingRecord record) {
        List<BorrowingDetailResponse> detailResponses = record.getDetails().stream()
                .map(d -> BorrowingDetailResponse.builder()
                        .equipmentId(d.getEquipment().getId())
                        .equipmentCode(d.getEquipment().getCode())
                        .equipmentName(d.getEquipment().getName())
                        .category(d.getEquipment().getCategory())
                        .unit(d.getEquipment().getUnit())
                        .quantityRequested(d.getQuantityRequested())
                        .quantityIssued(d.getQuantityIssued())
                        .build())
                .toList();

        String studentName = record.getSession().getStudent().getUser().getProfile().getFullName();
        String lecturerName = record.getSession().getLecturer().getUser().getProfile().getFullName();

        return BorrowingRecordResponse.builder()
                .id(record.getId())
                .sessionId(record.getSession().getId())
                .studentName(studentName)
                .lecturerName(lecturerName)
                .status(record.getStatus())
                .allocatedAt(record.getAllocatedAt())
                .returnedAt(record.getReturnedAt())
                .notes(record.getNotes())
                .details(detailResponses)
                .build();
    }
}
