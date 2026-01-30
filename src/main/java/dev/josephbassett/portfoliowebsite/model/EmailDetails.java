package dev.josephbassett.portfoliowebsite.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailDetails {
    @NotBlank @Email @Size(max = 254)
    public String senderEmail;

    @NotBlank @Size(max = 50)
    private String senderName;

    @NotBlank @Size(max = 100)
    private String subject;

    @NotBlank @Size(max = 1000)
    private String message;
}
