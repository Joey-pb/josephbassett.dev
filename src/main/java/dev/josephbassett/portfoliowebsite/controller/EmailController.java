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
    public ResponseEntity<Map<String, String>> sendMail(@Valid @ModelAttribute EmailDetails emailDetails,
                                                        BindingResult bindingResult,
                                                        RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("statusMessage", "Something was wrong with your bits. Fix the form and try again."));
        }
        String statusMessage = emailService.sendEmail(emailDetails);
        redirectAttributes.addFlashAttribute("statusMessage", statusMessage);
        return ResponseEntity.ok(Map.of("statusMessage", statusMessage));

    }
}
