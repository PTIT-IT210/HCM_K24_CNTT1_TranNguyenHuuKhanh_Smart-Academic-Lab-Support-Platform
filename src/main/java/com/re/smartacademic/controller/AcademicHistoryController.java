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

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class AcademicHistoryController {

    private final MentoringService mentoringService;

    @GetMapping("/history")
    public String academicHistory(@AuthenticationPrincipal SecurityUser currentUser,
                                  Model model) {
        List<AcademicProfileResponse> history =
                mentoringService.getAcademicHistory(currentUser.getId());

        // Đảm bảo không bao giờ truyền null vào model
        // Thymeleaf th:each không chấp nhận null, chỉ chấp nhận empty list
        model.addAttribute("history",
                history != null ? history : Collections.emptyList());

        return "student/history";
    }
}