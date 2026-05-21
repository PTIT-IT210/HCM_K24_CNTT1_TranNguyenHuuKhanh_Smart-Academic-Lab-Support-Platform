package com.re.smartacademic.controller;

import com.re.smartacademic.dto.request.BookSessionRequest;
import com.re.smartacademic.dto.request.CancelSessionRequest;
import com.re.smartacademic.dto.response.SessionResponse;
import com.re.smartacademic.security.SecurityUser;
import com.re.smartacademic.service.MentoringService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class MentoringController {

    private final MentoringService mentoringService;

    // ----------------------------------------------------------------
    // GET /student/sessions/book – form đặt lịch
    // ----------------------------------------------------------------
    @GetMapping("/sessions/book")
    public String bookSessionPage(@RequestParam(required = false) Integer departmentId,
                                  Model model) {
        model.addAttribute("departments",  mentoringService.getAllDepartments());
        model.addAttribute("bookRequest",  new BookSessionRequest());

        if (departmentId != null) {
            model.addAttribute("lecturers",    mentoringService.getLecturersByDepartment(departmentId));
            model.addAttribute("departmentId", departmentId);
        }

        return "student/book-session";
    }

    // ----------------------------------------------------------------
    // POST /student/sessions/book – xác nhận đặt lịch
    // CORE-05: kiểm tra xung đột + ngày quá khứ trong service
    // ----------------------------------------------------------------
    @PostMapping("/sessions/book")
    public String bookSession(@AuthenticationPrincipal SecurityUser currentUser,
                              @Valid @ModelAttribute("bookRequest") BookSessionRequest request,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", mentoringService.getAllDepartments());
            return "student/book-session";
        }

        mentoringService.bookSession(currentUser.getId(), request);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đặt lịch tư vấn thành công! Vui lòng chờ xác nhận.");
        return "redirect:/student/sessions";
    }

    // ----------------------------------------------------------------
    // GET /student/sessions – danh sách lịch của sinh viên
    // ----------------------------------------------------------------
    @GetMapping("/sessions")
    public String mySessions(@AuthenticationPrincipal SecurityUser currentUser,
                             Model model) {
        List<SessionResponse> sessions = mentoringService.getSessionsByStudent(currentUser.getId());
        model.addAttribute("sessions", sessions);
        return "student/my-sessions";
    }

    // ----------------------------------------------------------------
    // POST /student/sessions/{id}/cancel – CORE-09 hủy lịch
    // ----------------------------------------------------------------
    @PostMapping("/sessions/{id}/cancel")
    public String cancelSession(@AuthenticationPrincipal SecurityUser currentUser,
                                @PathVariable Long id,
                                @Valid @ModelAttribute CancelSessionRequest request,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng nhập lý do hủy.");
            return "redirect:/student/sessions";
        }

        mentoringService.cancelSession(currentUser.getId(), id, request);
        redirectAttributes.addFlashAttribute("successMessage", "Hủy lịch thành công.");
        return "redirect:/student/sessions";
    }

    // ----------------------------------------------------------------
    // GET /student/dashboard
    // ----------------------------------------------------------------
    @GetMapping("/dashboard")
    public String studentDashboard(@AuthenticationPrincipal SecurityUser currentUser,
                                   Model model) {
        List<SessionResponse> recentSessions =
                mentoringService.getSessionsByStudent(currentUser.getId());
        model.addAttribute("recentSessions", recentSessions);
        return "student/dashboard";
    }
}