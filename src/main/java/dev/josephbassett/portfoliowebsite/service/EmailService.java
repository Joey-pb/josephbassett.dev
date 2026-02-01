package dev.josephbassett.portfoliowebsite.service;

import dev.josephbassett.portfoliowebsite.model.EmailDetails;

import java.util.Map;

public interface EmailService {
    Map<String, Boolean> sendEmail(EmailDetails emailDetails);
}
