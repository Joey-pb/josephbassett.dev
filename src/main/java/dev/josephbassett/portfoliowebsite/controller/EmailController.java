package dev.josephbassett.portfoliowebsite.controller;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;
import dev.josephbassett.portfoliowebsite.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;

    @PostMapping(value = "/sendMail", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Boolean>> sendMail(@Valid @ModelAttribute EmailDetails emailDetails,
                                                        BindingResult bindingResult,
                                                        RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("ok", false));
        }

        boolean ok = emailService.sendEmail(emailDetails).get("ok");

        return ResponseEntity.ok(Map.of("ok", ok));

    }
}
