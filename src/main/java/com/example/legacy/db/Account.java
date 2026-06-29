package com.example.legacy.db;

import java.math.BigDecimal;

/** Simple ACCOUNTS row. */
public class Account {

    private final long id;
    private final String owner;
    private final BigDecimal balance;

    public Account(long id, String owner, BigDecimal balance) {
        this.id = id;
        this.owner = owner;
        this.balance = balance;
    }

    public long getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
