package com.financial.management.service;

import com.financial.management.dto.FinancialSummary;
import com.financial.management.dto.TransactionRequestDTO;
import com.financial.management.dto.TransactionResponseDTO;
import com.financial.management.exception.ResourceNotFoundException;
import com.financial.management.model.Transaction;
import com.financial.management.model.TransactionCategory;
import com.financial.management.model.TransactionType;
import com.financial.management.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    // Constructor Injection
    public TransactionService(TransactionRepository repository){
        this.repository = repository;
    }

    public TransactionResponseDTO saveTransaction(TransactionRequestDTO dto) {
        Transaction transaction = new Transaction();
        transaction.setDescription(dto.description());
        transaction.setAmount(dto.amount());
        transaction.setDate(dto.date());
        transaction.setType(dto.type());
        transaction.setCategory(dto.category());

        Transaction saved = repository.save(transaction);
        return TransactionResponseDTO.fromEntity(saved);
    }

    public List<TransactionResponseDTO> getAllTransactions() {
        return repository.findAll().stream()
                .map(TransactionResponseDTO::fromEntity)
                .toList();
    }

    public Transaction getTransactionById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
    }

    public TransactionResponseDTO updateTransaction(Long id, TransactionRequestDTO dto) {
        Transaction existing = getTransactionById(id);
        existing.setDescription(dto.description());
        existing.setAmount(dto.amount());
        existing.setDate(dto.date());
        existing.setType(dto.type());
        existing.setCategory(dto.category());

        Transaction updated = repository.save(existing);
        return TransactionResponseDTO.fromEntity(updated);
    }

    public void deleteTransaction(Long id) {
        Transaction existing = getTransactionById(id);
        repository.delete(existing);
    }

    public FinancialSummary getFinancialSummary() {
        List<Transaction> transactions = repository.findAll();

        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalIncome.subtract(totalExpense);

        Map<TransactionCategory, BigDecimal> expensesByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE && t.getCategory() != null)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        return new FinancialSummary(totalIncome, totalExpense, balance, expensesByCategory);
    }

}
