package com.manjunath.procurement.service;

import com.manjunath.procurement.exception.ResourceNotFoundException;
import com.manjunath.procurement.model.dto.VendorRequest;
import com.manjunath.procurement.model.dto.VendorResponse;
import com.manjunath.procurement.model.entity.Vendor;
import com.manjunath.procurement.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendorService {

    private final VendorRepository vendorRepository;

    public List<VendorResponse> getAllVendors() {
        return vendorRepository.findAll()
                .stream()
                .map(VendorResponse::from)
                .collect(Collectors.toList());
    }

    public VendorResponse getVendorById(Long id) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + id));
        return VendorResponse.from(vendor);
    }

    @Transactional
    public VendorResponse createVendor(VendorRequest request) {
        if (vendorRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Vendor with email already exists: " + request.getEmail());
        }
        Vendor vendor = Vendor.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .contactPerson(request.getContactPerson())
                .build();
        return VendorResponse.from(vendorRepository.save(vendor));
    }

    @Transactional
    public VendorResponse updateVendor(Long id, VendorRequest request) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + id));
        vendor.setName(request.getName());
        vendor.setEmail(request.getEmail());
        vendor.setPhone(request.getPhone());
        vendor.setAddress(request.getAddress());
        vendor.setContactPerson(request.getContactPerson());
        return VendorResponse.from(vendorRepository.save(vendor));
    }

    @Transactional
    public VendorResponse updateVendorStatus(Long id, Vendor.VendorStatus status) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + id));
        vendor.setStatus(status);
        return VendorResponse.from(vendorRepository.save(vendor));
    }

    @Transactional
    public void deleteVendor(Long id) {
        if (!vendorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vendor not found with id: " + id);
        }
        vendorRepository.deleteById(id);
    }

    public List<VendorResponse> getVendorsByStatus(Vendor.VendorStatus status) {
        return vendorRepository.findByStatus(status)
                .stream()
                .map(VendorResponse::from)
                .collect(Collectors.toList());
    }
}
