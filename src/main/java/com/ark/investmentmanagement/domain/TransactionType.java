package com.ark.investmentmanagement.domain;

import java.math.BigDecimal;

public enum TransactionType {
    CONTRIBUTION(EntryDirection.CREDIT),
    INTEREST_INCOME(EntryDirection.CREDIT),
    DISTRIBUTION(EntryDirection.DEBIT),
    GENERAL_EXPENSE(EntryDirection.DEBIT),
    MANAGEMENT_FEE(EntryDirection.DEBIT);

    private final EntryDirection direction;

    TransactionType(EntryDirection direction) {
        this.direction = direction;
    }

    public EntryDirection getDirection() {
        return direction;
    }

    public BigDecimal applyEffect(BigDecimal positiveAmount) {
        return direction == EntryDirection.CREDIT ? positiveAmount : positiveAmount.negate();
    }
}
