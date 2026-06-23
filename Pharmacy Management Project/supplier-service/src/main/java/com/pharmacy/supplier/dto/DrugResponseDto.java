package com.pharmacy.supplier.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DrugResponseDto {
    private Long id;
    private String name;
    private Integer quantity;
    private Double price;
    private Long supplierId;
}
