package com.exercise.exercise04.controller;

import com.exercise.exercise04.model.MerchantRegistrationForm;
import com.exercise.exercise04.service.MerchantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

@Controller
@RequestMapping("/merchant/register")
@SessionAttributes("merchantForm")
public class MerchantRegistrationController {

    private final MerchantService merchantService;

    public MerchantRegistrationController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @ModelAttribute("merchantForm")
    public MerchantRegistrationForm merchantForm() {
        // Object này sẽ được Spring giữ trong session xuyên suốt 3 bước.
        return new MerchantRegistrationForm();
    }

    @GetMapping
    public String index() {
        return "redirect:/merchant/register/step1";
    }

    @GetMapping("/step1")
    public String showStep1() {
        // Màn hình nhập dữ liệu bước 1.
        return "wizard-step1";
    }

    @PostMapping("/step1")
    public String handleStep1(@ModelAttribute("merchantForm") MerchantRegistrationForm form, Model model) {
        // Validate tối thiểu để tránh thiếu dữ liệu trước khi qua bước 2.
        if (!isStep1Valid(form)) {
            model.addAttribute("errorMessage", "Bước 1 chưa hợp lệ: vui lòng nhập Họ tên, Email, Số điện thoại.");
            return "wizard-step1";
        }
        return "redirect:/merchant/register/step2";
    }

    @GetMapping("/step2")
    public String showStep2(@ModelAttribute("merchantForm") MerchantRegistrationForm form) {
        // Chặn nhảy thẳng sang bước 2 khi chưa nhập đủ bước 1.
        if (!isStep1Valid(form)) {
            return "redirect:/merchant/register/step1";
        }
        return "wizard-step2";
    }

    @PostMapping("/step2")
    public String handleStep2(@ModelAttribute("merchantForm") MerchantRegistrationForm form, Model model) {
        // Validate tối thiểu trước khi sang màn hình xác nhận bước 3.
        if (!isStep2Valid(form)) {
            model.addAttribute("errorMessage", "Bước 2 chưa hợp lệ: vui lòng nhập Tên gian hàng, Loại hình, Địa chỉ.");
            return "wizard-step2";
        }
        return "redirect:/merchant/register/step3";
    }

    @GetMapping("/step3")
    public String showStep3(@ModelAttribute("merchantForm") MerchantRegistrationForm form) {
        if (!isStep1Valid(form)) {
            return "redirect:/merchant/register/step1";
        }
        if (!isStep2Valid(form)) {
            return "redirect:/merchant/register/step2";
        }
        return "wizard-step3";
    }

    @PostMapping("/complete")
    public String complete(
        @ModelAttribute("merchantForm") MerchantRegistrationForm form,
        SessionStatus sessionStatus
    ) {
        // Chỉ lưu DB ở bước cuối để đúng yêu cầu đề bài.
        long id = merchantService.completeRegistration(form);

        // Dọn dữ liệu session ngay sau khi lưu DB thành công để tránh phình RAM.
        sessionStatus.setComplete();

        return "redirect:/merchant/register/success?id=" + id;
    }

    @GetMapping("/success")
    public String success(@RequestParam(name = "id", required = false) Long id, Model model) {
        model.addAttribute("savedId", id);
        return "wizard-success";
    }

    private boolean isStep1Valid(MerchantRegistrationForm form) {
        return hasText(form.getFullName()) && hasText(form.getEmail()) && hasText(form.getPhone());
    }

    private boolean isStep2Valid(MerchantRegistrationForm form) {
        return hasText(form.getShopName()) && hasText(form.getBusinessType()) && hasText(form.getShopAddress());
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}


