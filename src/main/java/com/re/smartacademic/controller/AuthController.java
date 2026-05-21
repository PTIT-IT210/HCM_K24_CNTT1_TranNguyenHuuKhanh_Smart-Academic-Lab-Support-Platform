package com.re.smartacademic.controller;

import com.re.smartacademic.dto.request.RegisterRequest;
import com.re.smartacademic.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // ----------------------------------------------------------------
    // GET /auth/login
    // Spring Security tự xử lý POST /auth/login qua formLogin()
    // Controller chỉ cần render trang
    // ----------------------------------------------------------------
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String expired,
                            Model model) {

        if (error   != null) model.addAttribute("errorMessage",   "Tên đăng nhập hoặc mật khẩu không đúng.");
        if (logout  != null) model.addAttribute("successMessage", "Đăng xuất thành công.");
        if (expired != null) model.addAttribute("errorMessage",   "Phiên làm việc đã hết hạn, vui lòng đăng nhập lại.");

        return "auth/login";
    }

    // ----------------------------------------------------------------
    // GET /auth/register
    // ----------------------------------------------------------------
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    // ----------------------------------------------------------------
    // POST /auth/register
    // ----------------------------------------------------------------
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest request,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(request);
            redirectAttributes.addFlashAttribute("successMessage",
                "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/auth/login";

        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("username", "error.username", e.getMessage());
            return "auth/register";
        }
    }
}