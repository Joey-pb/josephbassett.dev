package dev.josephbassett.portfoliowebsite.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@Slf4j
public class RecaptchaService {

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    private final String secretKey;
    private final RestTemplate restTemplate;

    public RecaptchaService(@Value("${recaptcha.secret.key}") String secretKey) {
        this.secretKey = secretKey;
        this.restTemplate = new RestTemplate();
    }

    public boolean verify(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
            requestBody.add("secret", secretKey);
            requestBody.add("response", token);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    VERIFY_URL,
                    requestBody,
                    Map.class
            );

            if (response == null) {
                return false;
            }

            Object success = response.get("success");
            boolean verified = Boolean.TRUE.equals(success);

            if (!verified) {
                log.warn("reCAPTCHA verification failed: {}", response);
            }

            return verified;
        } catch (RestClientException e) {
            log.warn("Error verifying reCAPTCHA", e);
            return false;
        }
    }
}