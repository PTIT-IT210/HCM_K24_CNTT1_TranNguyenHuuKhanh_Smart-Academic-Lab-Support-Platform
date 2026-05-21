package com.re.smartacademic.controller;

import com.re.smartacademic.dto.request.ProfileUpdateRequest;
import com.re.smartacademic.dto.response.UserResponse;
import com.re.smartacademic.security.SecurityUser;
import com.re.smartacademic.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // ----------------------------------------------------------------
    // GET /profile
    // ----------------------------------------------------------------
    @GetMapping
    public String viewProfile(@AuthenticationPrincipal SecurityUser currentUser,
                              Model model) {
        UserResponse profile = profileService.getProfile(currentUser.getId());
        model.addAttribute("profile", profile);
        return "profile/profile-view";
    }

    // ----------------------------------------------------------------
    // GET /profile/edit
    // ----------------------------------------------------------------
    @GetMapping("/edit")
    public String editProfilePage(@AuthenticationPrincipal SecurityUser currentUser,
                                  Model model) {
        UserResponse profile = profileService.getProfile(currentUser.getId());
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setFullName(profile.getFullName());
        model.addAttribute("profile", profile);
        model.addAttribute("profileUpdateRequest", request);
        return "profile/profile-edit";
    }

    // ----------------------------------------------------------------
    // POST /profile/edit
    // ----------------------------------------------------------------
    @PostMapping("/edit")
    public String updateProfile(@AuthenticationPrincipal SecurityUser currentUser,
                                @Valid @ModelAttribute ProfileUpdateRequest request,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("profile", profileService.getProfile(currentUser.getId()));
            return "profile/profile-edit";
        }

        profileService.updateProfile(currentUser.getId(), request);
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ thành công.");
        return "redirect:/profile";
    }

    // ----------------------------------------------------------------
    // POST /profile/avatar – upload ảnh đại diện
    // ----------------------------------------------------------------
    @PostMapping("/avatar")
    public String uploadAvatar(@AuthenticationPrincipal SecurityUser currentUser,
                               @RequestParam("file") MultipartFile file,
                               RedirectAttributes redirectAttributes) {

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn file ảnh.");
            return "redirect:/profile/edit";
        }

        try {
            profileService.updateAvatar(currentUser.getId(), file);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật ảnh đại diện thành công.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/profile";
    }
}