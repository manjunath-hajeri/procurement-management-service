package com.manjunath.procurement.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VendorRequest {

    @NotBlank(message = "Vendor name is required")
    private String name;

    @Email(message = "Invalid email address")
    private String email;

    private String phone;
    private String address;
    private String contactPerson;
}
