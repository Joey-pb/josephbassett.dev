package dev.josephbassett.portfoliowebsite.service;

import com.mailjet.client.ClientOptions;
import com.mailjet.client.MailjetClient;
import com.mailjet.client.transactional.SendContact;
import com.mailjet.client.transactional.SendEmailsRequest;
import com.mailjet.client.transactional.TransactionalEmail;
import com.mailjet.client.transactional.response.SendEmailsResponse;
import dev.josephbassett.portfoliowebsite.model.EmailDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService{
    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Value("${mail.recipient}")
    private String recipientEmail;
    private final MailjetClient client;

    private final String emailBodyTemplate = """
        Email: %s
        Name: %s
        Subject: %s

        Message: %s
        """;

    public EmailServiceImpl(
            @Value("${mailjet.api.key}") String apiKey,
            @Value("${mailjet.secret.key}") String secretKey
    ) {
        ClientOptions options = ClientOptions.builder()
                .apiKey(apiKey)
                .apiSecretKey(secretKey)
                .build();

        this.client = new MailjetClient(options);
    }

    @Override
    public String sendEmail(EmailDetails emailDetails) {
        try {
            TransactionalEmail email = TransactionalEmail
                    .builder()
                    .to(new SendContact(recipientEmail))
                    .from(new SendContact("joseph@josephbassett.dev", emailDetails.getSenderName()))
                    .replyTo(new SendContact(emailDetails.getSenderEmail()))
                    .subject(emailDetails.getSubject())
                    .textPart(String.format(emailBodyTemplate,
                            emailDetails.getSenderEmail(),
                            emailDetails.getSenderName(),
                            emailDetails.getSubject(),
                            emailDetails.getMessage()))
                    .build();

            SendEmailsRequest request = SendEmailsRequest
                    .builder()
                    .message(email)
                    .build();

            SendEmailsResponse response = request.sendWith(client);
        } catch (Exception e) {
            log.error("Error sending email: ", e);
            return "There was a problem sending your bits. Please try again later.";
        }


        return "Your bits have been sent!";
    }
}
