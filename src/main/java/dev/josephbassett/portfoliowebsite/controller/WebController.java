package dev.josephbassett.portfoliowebsite.controller;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@NoArgsConstructor
public class WebController {

    @Value("${recaptcha.site.key}")
    private String recaptchaSiteKey;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("emailDetails", new EmailDetails());
        model.addAttribute("recaptchaSiteKey", recaptchaSiteKey);
        return "index";
    }
}
