package com.apka.s34013Bank.model;

import java.math.BigDecimal;

public record TransactionResult(TransactionStatus status, BigDecimal newBalance) {
}
