package dev.josephbassett.portfoliowebsite.service;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService{
    private final JavaMailSender javaMailSender;

    @Value("${mail.recipient}")
    private String recipientEmail;


    @Override
    public String sendEmail(EmailDetails emailDetails) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();

            mailMessage.setTo(recipientEmail);
            mailMessage.setFrom(emailDetails.getSenderEmail());
            mailMessage.setSubject(emailDetails.getSenderName() + ": " + emailDetails.getSubject());
            mailMessage.setText(emailDetails.getMessage());

            javaMailSender.send(mailMessage);
        } catch (Exception e) {
            return "Error sending email: " + e.getMessage();
        }

        return "Your message has been sent.";
    }
}
