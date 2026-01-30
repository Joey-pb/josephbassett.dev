package dev.josephbassett.portfoliowebsite.service;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService{
    private static final Logger log = LogManager.getLogger(EmailServiceImpl.class);
    private final JavaMailSender javaMailSender;

    @Value("${mail.recipient}")
    private String recipientEmail;

    private String emailBodyTemplate = """
            Email: %s
            Name: %s
            Subject: %s
            
            Message: %s
            """;


    @Override
    public String sendEmail(EmailDetails emailDetails) {
        String emailBody = String.format(emailBodyTemplate,
                emailDetails.getSenderEmail(),
                emailDetails.getSenderName(),
                emailDetails.getSubject(),
                emailDetails.getMessage());

        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setReplyTo(emailDetails.getSenderEmail());
            helper.setTo(recipientEmail);
            helper.setFrom(recipientEmail, emailDetails.getSenderName());
            helper.setSubject(emailDetails.getSenderName() + ": " + emailDetails.getSubject());
            helper.setText(emailBody);

            javaMailSender.send(message);
        } catch (Exception e) {
            log.error("Error sending email", e);
            return "Error sending email: " + e.getMessage();
        }

        log.info("Email sent from: " + emailDetails.getSenderEmail());
        return "Your message has been sent.";
    }
}
