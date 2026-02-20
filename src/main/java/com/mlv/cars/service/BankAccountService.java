package com.mlv.cars.service;

import com.mlv.cars.model.BankAccount;
import com.mlv.cars.repository.BankAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Singleton-scoped service: manages bank accounts.
 */
@Service
@RequiredArgsConstructor
public class BankAccountService {

    private final BankAccountRepository bankAccountRepository;

    public List<BankAccount> findAll() {
        return bankAccountRepository.findAll();
    }

    public Optional<BankAccount> findById(Long id) {
        return bankAccountRepository.findById(id);
    }

    @Transactional
    public BankAccount deposit(Long accountId, BigDecimal amount) {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable"));
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        account.setAmount(account.getAmount().add(amount));
        return bankAccountRepository.save(account);
    }

    @Transactional
    public BankAccount save(BankAccount account) {
        return bankAccountRepository.save(account);
    }
}
