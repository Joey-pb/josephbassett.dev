package dev.josephbassett.portfoliowebsite.controller;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;
import dev.josephbassett.portfoliowebsite.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/sendMail")
    public String sendMail(@ModelAttribute EmailDetails emailDetails, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "index";
        }
        String success = emailService.sendEmail(emailDetails);
        return "redirect:/";
    }
}
