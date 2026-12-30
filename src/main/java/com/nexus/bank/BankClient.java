package com.nexus.bank;
import com.nexus.transaction.Transaction;

public interface BankClient {
    BankResult transfer(Transaction transaction);
}