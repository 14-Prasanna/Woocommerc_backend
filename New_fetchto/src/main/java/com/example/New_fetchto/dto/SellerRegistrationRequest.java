package com.example.New_fetchto.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SellerRegistrationRequest {
    @NotBlank(message = "Company name is required")
    @JsonProperty("company_name")
    private String company_name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @JsonProperty("company_register_url")
    private String company_register_url;
}