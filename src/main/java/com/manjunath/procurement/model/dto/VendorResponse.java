package com.manjunath.procurement.model.dto;

import com.manjunath.procurement.model.entity.Vendor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VendorResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String contactPerson;
    private Vendor.VendorStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static VendorResponse from(Vendor vendor) {
        return VendorResponse.builder()
                .id(vendor.getId())
                .name(vendor.getName())
                .email(vendor.getEmail())
                .phone(vendor.getPhone())
                .address(vendor.getAddress())
                .contactPerson(vendor.getContactPerson())
                .status(vendor.getStatus())
                .createdAt(vendor.getCreatedAt())
                .updatedAt(vendor.getUpdatedAt())
                .build();
    }
}
