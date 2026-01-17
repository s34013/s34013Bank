package com.apka.s34013Bank.service;

import com.apka.s34013Bank.model.Client;
import com.apka.s34013Bank.model.TransactionResult;
import com.apka.s34013Bank.model.TransactionStatus;
import com.apka.s34013Bank.storage.ClientStorage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@SpringBootTest
class BankServiceIntegrationTest {

    @Autowired
    private BankService bankService;

    @MockitoBean
    private ClientStorage clientStorage;

    @Test
    void transferDeclinedWhenClientDoesNotExist() {
        long fromId = 1L;
        long toId = 2L;
        BigDecimal amount = new BigDecimal("50.00");
        when(clientStorage.findById(fromId)).thenReturn(Optional.empty());

        TransactionResult result = bankService.transfer(fromId, toId, amount);

        assertEquals(TransactionStatus.DECLINED, result.status());
    }

    @Test
    void depositAccepted() {
        long clientId = 1L;
        BigDecimal initialBalance = new BigDecimal("100.00");
        BigDecimal depositAmount = new BigDecimal("50.00");
        Client client = new Client(clientId, initialBalance);
        when(clientStorage.findById(clientId)).thenReturn(Optional.of(client));

        TransactionResult result = bankService.deposit(clientId, depositAmount);

        assertEquals(TransactionStatus.ACCEPTED, result.status());
        assertEquals(new BigDecimal("150.00"), result.newBalance());
    }
}
