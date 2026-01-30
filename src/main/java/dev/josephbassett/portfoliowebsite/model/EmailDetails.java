package dev.josephbassett.portfoliowebsite.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailDetails {
    public String senderEmail;
    private String senderName;
    private String subject;
    private String message;
}
