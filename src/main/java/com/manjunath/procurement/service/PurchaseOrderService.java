package com.manjunath.procurement.service;

import com.manjunath.procurement.exception.ResourceNotFoundException;
import com.manjunath.procurement.model.dto.*;
import com.manjunath.procurement.model.entity.PurchaseOrder;
import com.manjunath.procurement.model.entity.PurchaseOrderItem;
import com.manjunath.procurement.model.entity.User;
import com.manjunath.procurement.model.entity.Vendor;
import com.manjunath.procurement.repository.PurchaseOrderRepository;
import com.manjunath.procurement.repository.UserRepository;
import com.manjunath.procurement.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;

    public List<PurchaseOrderResponse> getAllOrders() {
        return purchaseOrderRepository.findAllOrderByCreatedAtDesc()
                .stream()
                .map(PurchaseOrderResponse::from)
                .collect(Collectors.toList());
    }

    public PurchaseOrderResponse getOrderById(Long id) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        return PurchaseOrderResponse.from(po);
    }

    public List<PurchaseOrderResponse> getOrdersByVendor(Long vendorId) {
        return purchaseOrderRepository.findByVendorId(vendorId)
                .stream()
                .map(PurchaseOrderResponse::from)
                .collect(Collectors.toList());
    }

    public List<PurchaseOrderResponse> getOrdersByStatus(PurchaseOrder.OrderStatus status) {
        return purchaseOrderRepository.findByStatus(status)
                .stream()
                .map(PurchaseOrderResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public PurchaseOrderResponse createOrder(PurchaseOrderRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Vendor vendor = vendorRepository.findById(request.getVendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + request.getVendorId()));

        String orderNumber = generateOrderNumber();

        PurchaseOrder po = PurchaseOrder.builder()
                .orderNumber(orderNumber)
                .vendor(vendor)
                .createdBy(currentUser)
                .description(request.getDescription())
                .requiredDate(request.getRequiredDate())
                .build();

        List<PurchaseOrderItem> items = request.getItems().stream().map(itemReq -> {
            PurchaseOrderItem item = PurchaseOrderItem.builder()
                    .purchaseOrder(po)
                    .itemName(itemReq.getItemName())
                    .description(itemReq.getDescription())
                    .unit(itemReq.getUnit())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(itemReq.getUnitPrice())
                    .build();
            item.calculateTotal();
            return item;
        }).collect(Collectors.toList());

        po.setItems(items);
        po.setTotalAmount(items.stream()
                .map(PurchaseOrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return PurchaseOrderResponse.from(purchaseOrderRepository.save(po));
    }

    @Transactional
    public PurchaseOrderResponse updateOrderStatus(Long id, PurchaseOrder.OrderStatus newStatus) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));

        if (newStatus == PurchaseOrder.OrderStatus.APPROVED) {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User approver = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            po.setApprovedBy(approver);
            po.setApprovedDate(LocalDate.now());
        }

        po.setStatus(newStatus);
        return PurchaseOrderResponse.from(purchaseOrderRepository.save(po));
    }

    @Transactional
    public void deleteOrder(Long id) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        if (po.getStatus() != PurchaseOrder.OrderStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT orders can be deleted");
        }
        purchaseOrderRepository.deleteById(id);
    }

    private String generateOrderNumber() {
        String prefix = "PO-" + DateTimeFormatter.ofPattern("yyyyMMdd").format(LocalDate.now()) + "-";
        long count = purchaseOrderRepository.count() + 1;
        return prefix + String.format("%04d", count);
    }
}
