package com.company.internal_management.service;

import com.company.internal_management.model.Contract;
import com.company.internal_management.repository.ContractRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ContractService {

    private final ContractRepo contractRepo;

    public ContractService(ContractRepo contractRepo) {
        this.contractRepo = contractRepo;
    }

    public List<Contract> getAllContracts() {
        return contractRepo.findAll();
    }

    public Optional<Contract> getContractById(int id) {
        return contractRepo.findById(id);
    }

    public Contract saveContract(Contract contract) {
        return contractRepo.save(contract);
    }

    public void deleteContract(int id) {
        contractRepo.deleteById(id);
    }
    public List<Contract> getExpiringContracts() {
        return contractRepo.findContractsExpiringSoon();
    }

    public List<Contract> getExpiredContracts() {
        return contractRepo.findExpiredContracts();
    }

}
