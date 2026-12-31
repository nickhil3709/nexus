package com.nexus.bank;
import com.nexus.transaction.Transaction;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class SimulatedBankClient implements BankClient  {

    private static final BigDecimal LIMIT = new BigDecimal("100000");

    @Override
    public BankResult transfer(Transaction transaction) {
        if(transaction.getDestinationAccount().equals("0000000000")){
           throw new BankUnavailableException("Bank is not responding");
        }
        if(transaction.getAmount().compareTo(LIMIT)>0){
            return BankResult.REJECTED;
        }
        return BankResult.APPROVED;
    }
}