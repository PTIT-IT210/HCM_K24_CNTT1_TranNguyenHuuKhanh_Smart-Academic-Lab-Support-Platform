package com.re.smartacademic.controller;

import com.re.smartacademic.dto.request.EquipmentRequest;
import com.re.smartacademic.dto.response.EquipmentResponse;
import com.re.smartacademic.dto.response.PageResponse;
import com.re.smartacademic.service.EquipmentService;
import com.re.smartacademic.util.EquipmentCategory;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;

@Controller
@RequestMapping("/admin/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "")  String keyword,
                       @RequestParam(required = false)   EquipmentCategory category,
                       @RequestParam(defaultValue = "0")  int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        PageResponse<EquipmentResponse> equipments =
                equipmentService.search(keyword.trim(), category, pageable);

        // Nếu service chưa implement hoặc trả null → tạo PageResponse rỗng
        // tránh Thymeleaf lỗi "Iteration variable cannot be null"
        if (equipments == null) {
            Page<EquipmentResponse> emptyPage =
                    new PageImpl<>(Collections.emptyList(), pageable, 0);
            equipments = new PageResponse<>(emptyPage);
        }

        model.addAttribute("equipments", equipments);
        model.addAttribute("keyword",    keyword);
        model.addAttribute("category",   category);
        model.addAttribute("categories", EquipmentCategory.values());
        return "admin/equipment-list";
    }

    @GetMapping("/new")
    public String createPage(Model model) {
        model.addAttribute("equipmentRequest", new EquipmentRequest());
        model.addAttribute("categories",       EquipmentCategory.values());
        model.addAttribute("labRoomTypes",     equipmentService.getAllLabRoomTypes());
        return "admin/equipment-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute EquipmentRequest request,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories",   EquipmentCategory.values());
            model.addAttribute("labRoomTypes", equipmentService.getAllLabRoomTypes());
            return "admin/equipment-form";
        }

        equipmentService.create(request);
        redirectAttributes.addFlashAttribute("successMessage", "Thêm thiết bị thành công.");
        return "redirect:/admin/equipments";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id, Model model) {
        EquipmentResponse equipment = equipmentService.getById(id);

        // Tạo EquipmentRequest từ dữ liệu hiện tại để bind vào form
        EquipmentRequest request = new EquipmentRequest();
        request.setCode(equipment.getCode());
        request.setName(equipment.getName());
        request.setCategory(equipment.getCategory());
        request.setQuantityTotal(equipment.getQuantityTotal());
        request.setQuantityAvailable(equipment.getQuantityAvailable());
        request.setUnit(equipment.getUnit());
        request.setDescription(equipment.getDescription());

        model.addAttribute("equipment",        equipment);
        model.addAttribute("equipmentRequest", request);
        model.addAttribute("categories",       EquipmentCategory.values());
        model.addAttribute("labRoomTypes",     equipmentService.getAllLabRoomTypes());
        return "admin/equipment-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute EquipmentRequest request,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories",   EquipmentCategory.values());
            model.addAttribute("labRoomTypes", equipmentService.getAllLabRoomTypes());
            return "admin/equipment-form";
        }

        equipmentService.update(id, request);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thiết bị thành công.");
        return "redirect:/admin/equipments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        equipmentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa thiết bị thành công.");
        return "redirect:/admin/equipments";
    }
}