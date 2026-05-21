package com.re.smartacademic.controller;

import com.re.smartacademic.dto.response.DashboardStatsResponse;
import com.re.smartacademic.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // ----------------------------------------------------------------
    // GET /admin/dashboard – EXT-4
    // Toàn bộ logic thống kê nằm trong DashboardService,
    // Controller chỉ nhận kết quả và đẩy vào Model.
    // ----------------------------------------------------------------
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardStatsResponse stats = dashboardService.getStats();
        model.addAttribute("stats", stats);
        return "admin/dashboard";
    }
}