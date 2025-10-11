package com.company.internal_management.repository;

import com.company.internal_management.model.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ContractRepo extends JpaRepository<Contract, Integer> {
    @Query(value = "SELECT * FROM contract c WHERE c.end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)", nativeQuery = true)
    List<Contract> findContractsExpiringSoon();

    @Query(value = "SELECT * FROM contract c WHERE c.end_date < CURDATE()", nativeQuery = true)
    List<Contract> findExpiredContracts();

}
