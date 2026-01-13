package org.example.hethongbophieu.controller;

import jakarta.servlet.http.HttpSession;
import org.example.hethongbophieu.entity.User;
import org.example.hethongbophieu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // ========== TRANG CHỦ ==========
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // ========== TRANG LOGIN ==========
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Email/Mã sinh viên hoặc mật khẩu không đúng!");
        }
        if (logout != null) {
            model.addAttribute("message", "Đăng xuất thành công!");
        }
        return "login";
    }

    // ========== TRANG REGISTER ==========
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // ========== XỬ LÝ ĐĂNG KÝ ==========
    @PostMapping("/register")
    public String register(@RequestParam String firstName,
                           @RequestParam String lastName,
                           @RequestParam String studentId,
                           @RequestParam String email,
                           @RequestParam(required = false) String phone,
                           @RequestParam String password,
                           @RequestParam String walletAddress,
                           @RequestParam String signature,
                           @RequestParam String signedMessage,
                           RedirectAttributes redirectAttributes) {
        try {
            // DEBUG: Log parameters nhận được từ form
            System.out.println("========== REGISTER CONTROLLER DEBUG ==========");
            System.out.println("First Name: " + firstName);
            System.out.println("Last Name: " + lastName);
            System.out.println("Student ID: " + studentId);
            System.out.println("Email: " + email);
            System.out.println("Wallet Address: " + walletAddress);
            System.out.println("Wallet Address Length: " + walletAddress.length());
            System.out.println("Signed Message: " + signedMessage);
            System.out.println("Signed Message Length: " + signedMessage.length());
            System.out.println("Signature: " + signature);
            System.out.println("Signature Length: " + signature.length());
            System.out.println("=============================================");

            userService.registerUser(firstName, lastName, studentId, email,
                    phone, password, walletAddress, signature, signedMessage);

            redirectAttributes.addFlashAttribute("success",
                    "✅ Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/login";

        } catch (Exception e) {
            System.out.println("Registration Error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "❌ " + e.getMessage());
            return "redirect:/register";
        }
    }

    // ========== ĐĂNG NHẬP VỚI METAMASK ==========
    @PostMapping("/metamask-login")
    @ResponseBody
    public Map<String, Object> metamaskLogin(@RequestParam String walletAddress) {
        try {
            User user = userService.findByWalletAddress(walletAddress);

            if (user == null) {
                return Map.of("success", false,
                        "error", "Ví này chưa được đăng ký!");
            }

            if (!user.getIsActive()) {
                return Map.of("success", false,
                        "error", "Tài khoản đã bị vô hiệu hóa!");
            }

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            user.getStudentId(),
                            null,
                            Collections.singletonList(
                                    new SimpleGrantedAuthority("ROLE_" + user.getRole())
                            )
                    );

            SecurityContextHolder.getContext().setAuthentication(authToken);

            // Redirect dựa trên role
            String redirectUrl = "ADMIN".equals(user.getRole()) ? "/admin" : "/dashboard";

        } catch (Exception e) {
                    "redirect", redirectUrl);
                    "error", e.getMessage());
        }
    }

    // ========== DASHBOARD ==========
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        User user = userService.findByStudentId(username);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "dashboard";
    }


    // ========== FEATURES PAGE ==========
    @GetMapping("/features")
    public String features() {
        return "features";
    }

    // ========== CONTACT PAGE ==========
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    // ========== TEST METAMASK PAGE ==========
    @GetMapping("/test-metamask")
    public String testMetaMask() {
        return "test-metamask";
    }

    // ========== DEBUG SIGNATURE VERIFICATION ==========
    @PostMapping("/debug-signature")
    @ResponseBody
    public Map<String, Object> debugSignature(@RequestParam String walletAddress,
                                              @RequestParam String message,
                                              @RequestParam String signature) {
        System.out.println("\n========== DEBUG SIGNATURE ENDPOINT ==========");
        System.out.println("Received Wallet: " + walletAddress);
        System.out.println("Received Message: " + message);
        System.out.println("Received Signature: " + signature);

        boolean isValid = userService.verifyWalletSignature(walletAddress, message, signature);

        return Map.of(
            "success", isValid,
            "walletAddress", walletAddress,
            "messageLength", message.length(),
            "signatureLength", signature.length()
        );
    }
}
