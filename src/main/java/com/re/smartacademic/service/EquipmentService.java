package com.re.smartacademic.service;

import com.re.smartacademic.dto.request.EquipmentRequest;
import com.re.smartacademic.dto.response.EquipmentResponse;
import com.re.smartacademic.dto.response.PageResponse;
import com.re.smartacademic.entity.Equipment;
import com.re.smartacademic.entity.LabRoomType;
import com.re.smartacademic.exception.ResourceNotFoundException;
import com.re.smartacademic.repository.EquipmentRepository;
import com.re.smartacademic.repository.LabRoomTypeRepository;
import com.re.smartacademic.util.EquipmentCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
@Slf4j


@Service
@RequiredArgsConstructor
public class EquipmentService {



    private final EquipmentRepository equipmentRepository;
    private final LabRoomTypeRepository labRoomTypeRepository;

    /**
     * CORE-04: Tìm kiếm + phân trang thiết bị cho Admin.
     */
    @Transactional(readOnly = true)
    public PageResponse<EquipmentResponse> search(String keyword, EquipmentCategory category, Pageable pageable) {
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        // Tách 2 query riêng thay vì dùng :category IS NULL trong JPQL
        // vì Hibernate không xử lý null enum parameter ổn định
        Page<Equipment> page = (category != null)
                ? equipmentRepository.searchActiveWithCategory(kw, category, pageable)
                : equipmentRepository.searchActiveNoCategory(kw, pageable);

        log.info("=== DEBUG page: {}", page);           // null hay không?
        log.info("=== DEBUG page.content: {}", page.getContent());

        return new PageResponse<>(page.map(this::toResponse));
    }

    /**
     * Lấy thiết bị theo ID.
     */
    @Transactional(readOnly = true)
    public EquipmentResponse getById(Long id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thiết bị ID: " + id));
        return toResponse(equipment);
    }

    /**
     * Tạo mới thiết bị.
     */
    @Transactional
    public void create(EquipmentRequest request) {
        Equipment equipment = Equipment.builder()
                .code(request.getCode())
                .name(request.getName())
                .category(request.getCategory())
                .quantityTotal(request.getQuantityTotal())
                .quantityAvailable(request.getQuantityAvailable())
                .unit(request.getUnit())
                .description(request.getDescription())
                .active(true)
                .build();

        if (request.getLabRoomTypeId() != null) {
            LabRoomType labRoomType = labRoomTypeRepository.findById(request.getLabRoomTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại phòng lab."));
            equipment.setLabRoomType(labRoomType);
        }

        equipmentRepository.save(equipment);
    }

    /**
     * Cập nhật thiết bị.
     */
    @Transactional
    public void update(Long id, EquipmentRequest request) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thiết bị ID: " + id));

        equipment.setCode(request.getCode());
        equipment.setName(request.getName());
        equipment.setCategory(request.getCategory());
        equipment.setQuantityTotal(request.getQuantityTotal());
        equipment.setQuantityAvailable(request.getQuantityAvailable());
        equipment.setUnit(request.getUnit());
        equipment.setDescription(request.getDescription());

        if (request.getLabRoomTypeId() != null) {
            LabRoomType labRoomType = labRoomTypeRepository.findById(request.getLabRoomTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại phòng lab."));
            equipment.setLabRoomType(labRoomType);
        } else {
            equipment.setLabRoomType(null);
        }

        equipmentRepository.save(equipment);
    }

    /**
     * Xóa mềm thiết bị (active = false).
     */
    @Transactional
    public void delete(Long id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thiết bị ID: " + id));
        equipment.setActive(false);
        equipmentRepository.save(equipment);
    }

    /**
     * Chuyển entity → EquipmentRequest (dùng cho form edit).
     */
    @Transactional(readOnly = true)
    public EquipmentRequest toRequest(Long id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thiết bị ID: " + id));

        EquipmentRequest request = new EquipmentRequest();
        request.setCode(equipment.getCode());
        request.setName(equipment.getName());
        request.setCategory(equipment.getCategory());
        request.setLabRoomTypeId(equipment.getLabRoomType() != null ? equipment.getLabRoomType().getId() : null);
        request.setQuantityTotal(equipment.getQuantityTotal());
        request.setQuantityAvailable(equipment.getQuantityAvailable());
        request.setUnit(equipment.getUnit());
        request.setDescription(equipment.getDescription());
        return request;
    }

    /**
     * Lấy tất cả loại phòng lab (dùng cho dropdown trong form).
     */
    @Transactional(readOnly = true)
    public List<LabRoomType> getAllLabRoomTypes() {
        return labRoomTypeRepository.findAll();
    }

    /**
     * CORE-06: Lấy danh sách thiết bị còn hàng (cho giảng viên chọn).
     */
    @Transactional(readOnly = true)
    public List<EquipmentResponse> getAvailableEquipments() {
        return equipmentRepository.findAllAvailable().stream()
                .map(this::toResponse)
                .toList();
    }

    // ----------------------------------------------------------------
    // Helper: Entity → Response
    // ----------------------------------------------------------------
    private EquipmentResponse toResponse(Equipment equipment) {
        return EquipmentResponse.builder()
                .id(equipment.getId())
                .code(equipment.getCode())
                .name(equipment.getName())
                .category(equipment.getCategory())
                .labRoomTypeName(equipment.getLabRoomType() != null
                        ? equipment.getLabRoomType().getName() : "—")
                .quantityTotal(equipment.getQuantityTotal())
                .quantityAvailable(equipment.getQuantityAvailable())
                .unit(equipment.getUnit())
                .description(equipment.getDescription())
                .active(equipment.isActive())
                .build();
    }
}
