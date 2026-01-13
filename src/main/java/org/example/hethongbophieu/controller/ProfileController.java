package org.example.hethongbophieu.controller;

import org.example.hethongbophieu.entity.User;
import org.example.hethongbophieu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/")
class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public String showProfile(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userService.findByStudentId(username);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            Authentication authentication,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer yearOfStudy,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            String username = authentication.getName();
            User user = userService.findByStudentId(username);

            if (user == null) {
                return "redirect:/login";
            }

            // Cập nhật thông tin
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setDepartment(department);
            user.setYearOfStudy(yearOfStudy);

            // Lưu vào database
            userService.updateUser(user);

            redirectAttributes.addFlashAttribute("success", "✅ Cập nhật thông tin thành công!");
            return "redirect:/profile";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Lỗi: " + e.getMessage());
            return "redirect:/profile";
        }
    }

    @PostMapping("/profile/change-password")
    public String changePassword(
            Authentication authentication,
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            String username = authentication.getName();
            User user = userService.findByStudentId(username);

            if (user == null) {
                return "redirect:/login";
            }

            // Kiểm tra mật khẩu hiện tại
            if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
                redirectAttributes.addFlashAttribute("errorPassword", "❌ Mật khẩu hiện tại không đúng!");
                return "redirect:/profile#security";
            }

            // Kiểm tra mật khẩu mới và xác nhận
            if (!newPassword.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("errorPassword", "❌ Mật khẩu mới và xác nhận không khớp!");
                return "redirect:/profile#security";
            }

            // Kiểm tra độ dài mật khẩu
            if (newPassword.length() < 6) {
                redirectAttributes.addFlashAttribute("errorPassword", "❌ Mật khẩu phải có ít nhất 6 ký tự!");
                return "redirect:/profile#security";
            }

            // Cập nhật mật khẩu
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            userService.updateUser(user);

            redirectAttributes.addFlashAttribute("successPassword", "✅ Đổi mật khẩu thành công!");
            return "redirect:/profile#security";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorPassword", "❌ Lỗi: " + e.getMessage());
            return "redirect:/profile#security";
        }
    }
}
