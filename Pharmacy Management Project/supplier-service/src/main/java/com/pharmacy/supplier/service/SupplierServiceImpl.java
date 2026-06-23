package com.pharmacy.supplier.service;

import com.pharmacy.supplier.dto.DrugDto;
import com.pharmacy.supplier.dto.DrugResponseDto;
import com.pharmacy.supplier.dto.SupplierDto;
import com.pharmacy.supplier.dto.SupplierResponseDto;
import com.pharmacy.supplier.entity.Drug;
import com.pharmacy.supplier.entity.Supplier;
import com.pharmacy.supplier.exception.ResourceNotFoundException;
import com.pharmacy.supplier.repository.DrugRepository;
import com.pharmacy.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final DrugRepository drugRepository;

    @Override
    @Transactional
    public SupplierResponseDto addSupplier(SupplierDto supplierDto) {
        Supplier supplier = new Supplier();
        supplier.setName(supplierDto.getName());
        supplier.setContactEmail(supplierDto.getContactEmail());
        
        Supplier savedSupplier = supplierRepository.save(supplier);
        return mapToDto(savedSupplier);
    }

    @Override
    public List<SupplierResponseDto> viewSuppliers() {
        return supplierRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DrugResponseDto addDrugInventory(Long supplierId, DrugDto drugDto) {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + supplierId));

        Drug drug = new Drug();
        drug.setName(drugDto.getName());
        drug.setQuantity(drugDto.getQuantity());
        drug.setPrice(drugDto.getPrice());
        drug.setSupplier(supplier);
        
        Drug savedDrug = drugRepository.save(drug);
        return mapToDto(savedDrug);
    }

    @Override
    public List<DrugResponseDto> viewDrugs() {
        return drugRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DrugResponseDto> fetchDrugsBySupplier(Long supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new ResourceNotFoundException("Supplier not found: " + supplierId);
        }
        return drugRepository.findBySupplierId(supplierId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Boolean checkAvailability(Long drugId, Integer quantity) {
        Drug drug = drugRepository.findById(drugId)
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found: " + drugId));
        return drug.getQuantity() >= quantity;
    }

    @Override
    @Transactional
    public void deductInventory(Long drugId, Integer quantity) {
        Drug drug = drugRepository.findById(drugId)
                .orElseThrow(() -> new ResourceNotFoundException("Drug not found: " + drugId));
        
        if (drug.getQuantity() < quantity) {
            throw new IllegalArgumentException("Not enough inventory for drug: " + drugId);
        }
        
        drug.setQuantity(drug.getQuantity() - quantity);
        drugRepository.save(drug);
    }

    private SupplierResponseDto mapToDto(Supplier supplier) {
        SupplierResponseDto dto = new SupplierResponseDto();
        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setContactEmail(supplier.getContactEmail());
        return dto;
    }

    private DrugResponseDto mapToDto(Drug drug) {
        DrugResponseDto dto = new DrugResponseDto();
        dto.setId(drug.getId());
        dto.setName(drug.getName());
        dto.setQuantity(drug.getQuantity());
        dto.setPrice(drug.getPrice());
        dto.setSupplierId(drug.getSupplier().getId());
        return dto;
    }
}
