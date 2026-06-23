package com.pharmacy.supplier.service;

import com.pharmacy.supplier.dto.DrugDto;
import com.pharmacy.supplier.dto.DrugResponseDto;
import com.pharmacy.supplier.dto.SupplierDto;
import com.pharmacy.supplier.dto.SupplierResponseDto;

import java.util.List;

public interface SupplierService {

    // Supplier operations
    SupplierResponseDto addSupplier(SupplierDto supplierDto);
    List<SupplierResponseDto> viewSuppliers();

    // Drug operations
    DrugResponseDto addDrugInventory(Long supplierId, DrugDto drugDto);
    List<DrugResponseDto> viewDrugs();
    List<DrugResponseDto> fetchDrugsBySupplier(Long supplierId);
    
    // Internal API for Order Service
    Boolean checkAvailability(Long drugId, Integer quantity);
    void deductInventory(Long drugId, Integer quantity);
}
