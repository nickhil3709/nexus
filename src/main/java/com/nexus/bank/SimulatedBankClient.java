package com.nexus.bank;

import com.nexus.transaction.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SimulatedBankClient implements BankClient {

    private static final BigDecimal LIMIT = new BigDecimal("100000");
    private final Map<Long, BankResult> answers = new ConcurrentHashMap<>();
    private static final Logger log = LoggerFactory.getLogger(SimulatedBankClient.class);

    private BankResult decide(Transaction transaction) {
        /*
        if (transaction.getDestinationAccount().equals("0000000000")) {
            throw new BankUnavailableException("Bank is not responding");
        }
         */
        if (transaction.getAmount().compareTo(LIMIT) > 0) {
            return BankResult.REJECTED;
        }
        return BankResult.APPROVED;
    }



    @Override
    public BankResult transfer(Transaction transaction) {

        if (answers.containsKey(transaction.getId())) {
            log.info("Bank already answered for transaction {}, returning the same result", transaction.getId());
            return answers.get(transaction.getId());
        }
        BankResult result = decide(transaction);
        answers.put(transaction.getId(), result);
        return result;

    }

}