package com.manjunath.procurement.model.dto;

import com.manjunath.procurement.model.entity.PurchaseOrder;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
public class PurchaseOrderResponse {

    private Long id;
    private String orderNumber;
    private Long vendorId;
    private String vendorName;
    private String createdByName;
    private String approvedByName;
    private PurchaseOrder.OrderStatus status;
    private BigDecimal totalAmount;
    private String description;
    private LocalDate requiredDate;
    private LocalDate approvedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PurchaseOrderItemResponse> items;

    public static PurchaseOrderResponse from(PurchaseOrder po) {
        return PurchaseOrderResponse.builder()
                .id(po.getId())
                .orderNumber(po.getOrderNumber())
                .vendorId(po.getVendor() != null ? po.getVendor().getId() : null)
                .vendorName(po.getVendor() != null ? po.getVendor().getName() : null)
                .createdByName(po.getCreatedBy() != null ? po.getCreatedBy().getFullName() : null)
                .approvedByName(po.getApprovedBy() != null ? po.getApprovedBy().getFullName() : null)
                .status(po.getStatus())
                .totalAmount(po.getTotalAmount())
                .description(po.getDescription())
                .requiredDate(po.getRequiredDate())
                .approvedDate(po.getApprovedDate())
                .createdAt(po.getCreatedAt())
                .updatedAt(po.getUpdatedAt())
                .items(po.getItems() != null
                        ? po.getItems().stream().map(PurchaseOrderItemResponse::from).collect(Collectors.toList())
                        : null)
                .build();
    }
}
