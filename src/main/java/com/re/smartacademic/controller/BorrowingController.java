package com.re.smartacademic.controller;

import com.re.smartacademic.dto.response.BorrowingRecordResponse;
import com.re.smartacademic.service.BorrowingService;
import com.re.smartacademic.util.BorrowStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/borrowings")
@RequiredArgsConstructor
public class BorrowingController {

    private final BorrowingService borrowingService;

    // ----------------------------------------------------------------
    // GET /admin/borrowings – danh sách phiếu chờ cấp phát
    // ----------------------------------------------------------------
    @GetMapping
    public String list(Model model) {
        List<BorrowingRecordResponse> records =
                borrowingService.getByStatus(BorrowStatus.PENDING_ALLOCATION);
        model.addAttribute("records", records);
        return "admin/borrow-approve";
    }

    // ----------------------------------------------------------------
    // POST /admin/borrowings/{id}/confirm – CORE-08 xác nhận xuất kho
    // @Transactional + kiểm tra tồn kho trong service
    // ----------------------------------------------------------------
    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            borrowingService.confirmAllocation(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Xác nhận xuất kho thành công.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/borrowings";
    }
}