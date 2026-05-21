package com.re.smartacademic.controller;

import com.re.smartacademic.dto.request.EvaluationRequest;
import com.re.smartacademic.dto.response.EquipmentResponse;
import com.re.smartacademic.dto.response.SessionResponse;
import com.re.smartacademic.security.SecurityUser;
import com.re.smartacademic.service.EquipmentService;
import com.re.smartacademic.service.EvaluationService;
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
import lombok.extern.slf4j.Slf4j;
@Slf4j

@Controller
@RequestMapping("/lecturer")
@RequiredArgsConstructor
public class EvaluationController {

    private final MentoringService mentoringService;
    private final EvaluationService evaluationService;
    private final EquipmentService equipmentService;

    // ----------------------------------------------------------------
    // GET /lecturer/dashboard
    // ----------------------------------------------------------------
    @GetMapping("/dashboard")
    public String lecturerDashboard(@AuthenticationPrincipal SecurityUser currentUser,
                                    Model model) {
        List<SessionResponse> pendingSessions =
                mentoringService.getPendingSessionsByLecturer(currentUser.getId());
        model.addAttribute("pendingSessions", pendingSessions);
        return "lecturer/dashboard";
    }

    // ----------------------------------------------------------------
    // GET /lecturer/sessions – danh sách chờ xác nhận
    // ----------------------------------------------------------------
    @GetMapping("/sessions")
    public String sessionList(@AuthenticationPrincipal SecurityUser currentUser,
                              Model model) {
        List<SessionResponse> sessions =
                mentoringService.getPendingSessionsByLecturer(currentUser.getId());
        sessions.forEach(s -> log.info("=== session id={}, student={}", s.getId(), s.getStudentName()));
        model.addAttribute("sessions", sessions);
        return "lecturer/session-list";
    }

    // ----------------------------------------------------------------
    // GET /lecturer/sessions/{id}/evaluate – form đánh giá
    // ----------------------------------------------------------------
    @GetMapping("/sessions/{id}/evaluate")
    public String evaluatePage(@PathVariable Long id, Model model) {
        SessionResponse session = mentoringService.getSessionById(id);
        List<EquipmentResponse> equipments = equipmentService.getAvailableEquipments();

        model.addAttribute("session",          session);
        model.addAttribute("equipments",       equipments);
        model.addAttribute("evaluationRequest", new EvaluationRequest());
        return "lecturer/evaluate";
    }

    // ----------------------------------------------------------------
    // POST /lecturer/sessions/{id}/evaluate
    // CORE-06: @Transactional trong service – lưu đánh giá + phiếu mượn
    // ----------------------------------------------------------------
    @PostMapping("/sessions/{id}/evaluate")
    public String submitEvaluation(@AuthenticationPrincipal SecurityUser currentUser,
                                   @PathVariable Long id,
                                   @Valid @ModelAttribute("evaluationRequest") EvaluationRequest request,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("session",    mentoringService.getSessionById(id));
            model.addAttribute("equipments", equipmentService.getAvailableEquipments());
            return "lecturer/evaluate";
        }

        evaluationService.submitEvaluation(id, request);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đánh giá đã được lưu thành công.");
        return "redirect:/lecturer/sessions";
    }
}