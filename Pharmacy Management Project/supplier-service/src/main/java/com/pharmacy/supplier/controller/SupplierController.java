package com.pharmacy.supplier.controller;

import com.pharmacy.supplier.dto.DrugDto;
import com.pharmacy.supplier.dto.DrugResponseDto;
import com.pharmacy.supplier.dto.SupplierDto;
import com.pharmacy.supplier.dto.SupplierResponseDto;
import com.pharmacy.supplier.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    // --- Supplier Endpoints ---

    @PostMapping
    public ResponseEntity<SupplierResponseDto> addSupplier(@Valid @RequestBody SupplierDto supplierDto) {
        SupplierResponseDto response = supplierService.addSupplier(supplierDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SupplierResponseDto>> viewSuppliers() {
        return ResponseEntity.ok(supplierService.viewSuppliers());
    }

    // --- Drug Endpoints ---

    @PostMapping("/{supplierId}/drugs")
    public ResponseEntity<DrugResponseDto> addDrugInventory(
            @PathVariable Long supplierId, 
            @Valid @RequestBody DrugDto drugDto) {
        DrugResponseDto response = supplierService.addDrugInventory(supplierId, drugDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/drugs")
    public ResponseEntity<List<DrugResponseDto>> viewDrugs() {
        return ResponseEntity.ok(supplierService.viewDrugs());
    }

    @GetMapping("/{supplierId}/drugs")
    public ResponseEntity<List<DrugResponseDto>> fetchDrugsBySupplier(@PathVariable Long supplierId) {
        return ResponseEntity.ok(supplierService.fetchDrugsBySupplier(supplierId));
    }

    // --- Internal Endpoints (Used by Feign) ---

    @GetMapping("/drugs/{drugId}/check")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long drugId, 
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(supplierService.checkAvailability(drugId, quantity));
    }

    @PutMapping("/drugs/{drugId}/deduct")
    public ResponseEntity<Void> deductInventory(
            @PathVariable Long drugId, 
            @RequestParam Integer quantity) {
        supplierService.deductInventory(drugId, quantity);
        return ResponseEntity.noContent().build();
    }
}
