package dev.josephbassett.portfoliowebsite.controller;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;
import dev.josephbassett.portfoliowebsite.service.EmailService;
import dev.josephbassett.portfoliowebsite.service.RecaptchaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;
    private final RecaptchaService recaptchaService;

    @PostMapping(value = "/sendMail", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Boolean>> sendMail(@Valid @ModelAttribute EmailDetails emailDetails,
                                                        BindingResult bindingResult,
                                                        @RequestParam("g-recaptcha-response") String recaptchaResponse,
                                                        RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("ok", false));
        }

        if (!recaptchaService.verify(recaptchaResponse)) {
            return ResponseEntity.status(403)
                    .body(Map.of("ok", false));
        }

        boolean ok = emailService.sendEmail(emailDetails).get("ok");

        return ResponseEntity.ok(Map.of("ok", ok));

    }
}
