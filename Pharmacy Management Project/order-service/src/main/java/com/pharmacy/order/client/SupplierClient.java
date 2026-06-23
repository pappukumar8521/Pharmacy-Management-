package com.pharmacy.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "supplier-service")
public interface SupplierClient {

    @GetMapping("/api/suppliers/drugs/{drugId}/check")
    Boolean checkAvailability(@PathVariable("drugId") Long drugId, @RequestParam("quantity") Integer quantity);

    @PutMapping("/api/suppliers/drugs/{drugId}/deduct")
    void deductInventory(@PathVariable("drugId") Long drugId, @RequestParam("quantity") Integer quantity);
}
