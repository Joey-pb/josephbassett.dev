package dev.josephbassett.portfoliowebsite.service;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;

public interface EmailService {
    String sendEmail(EmailDetails emailDetails);
}
