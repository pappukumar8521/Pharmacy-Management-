package com.pharmacy.supplier.repository;

import com.pharmacy.supplier.entity.Drug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DrugRepository extends JpaRepository<Drug, Long> {
    List<Drug> findBySupplierId(Long supplierId);
}
