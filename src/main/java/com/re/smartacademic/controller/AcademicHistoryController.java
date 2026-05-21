package com.re.smartacademic.controller;

import com.re.smartacademic.dto.response.AcademicProfileResponse;
import com.re.smartacademic.security.SecurityUser;
import com.re.smartacademic.service.MentoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class AcademicHistoryController {

    private final MentoringService mentoringService;

    // ----------------------------------------------------------------
    // GET /student/history
    // CORE-07: Hồ sơ học thuật liên kết – JOIN nhiều bảng
    // ----------------------------------------------------------------
    @GetMapping("/history")
    public String academicHistory(@AuthenticationPrincipal SecurityUser currentUser,
                                  Model model) {
        List<AcademicProfileResponse> history =
                mentoringService.getAcademicHistory(currentUser.getId());
        model.addAttribute("history", history);
        return "student/history";
    }
}