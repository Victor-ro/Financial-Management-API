package com.financial.management.dto;

import com.financial.management.model.TransactionCategory;

import java.math.BigDecimal;
import java.util.Map;

public record FinancialSummary(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        Map<TransactionCategory, BigDecimal> expensesByCategory
) {
}