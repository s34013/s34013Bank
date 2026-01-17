package com.apka.s34013Bank.service;

import com.apka.s34013Bank.model.Client;
import com.apka.s34013Bank.model.TransactionResult;
import com.apka.s34013Bank.model.TransactionStatus;
import com.apka.s34013Bank.storage.ClientStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankServiceTest {

    @Mock
    private ClientStorage clientStorage;

    @InjectMocks
    private BankService bankService;

    @Test
    void registerAccepted() {
        long clientId = 1L;
        BigDecimal initialBalance = new BigDecimal("100.00");
        when(clientStorage.existsById(clientId)).thenReturn(false);

        TransactionResult result = bankService.registerClient(clientId, initialBalance);

        assertEquals(TransactionStatus.ACCEPTED, result.status());
        assertEquals(initialBalance, result.newBalance());
        verify(clientStorage).save(any(Client.class));
    }

    @Test
    void registerDeclinedWhenClientExists() {
        long clientId = 1L;
        BigDecimal initialBalance = new BigDecimal("100.00");
        when(clientStorage.existsById(clientId)).thenReturn(true);

        TransactionResult result = bankService.registerClient(clientId, initialBalance);

        assertEquals(TransactionStatus.DECLINED, result.status());
        verify(clientStorage, never()).save(any(Client.class));
    }

    @Test
    void transferAccepted() {
        long fromId = 1L;
        long toId = 2L;
        BigDecimal amount = new BigDecimal("50.00");
        Client fromClient = new Client(fromId, new BigDecimal("100.00"));
        Client toClient = new Client(toId, new BigDecimal("50.00"));

        when(clientStorage.findById(fromId)).thenReturn(Optional.of(fromClient));
        when(clientStorage.findById(toId)).thenReturn(Optional.of(toClient));

        TransactionResult result = bankService.transfer(fromId, toId, amount);

        assertEquals(TransactionStatus.ACCEPTED, result.status());
        assertEquals(new BigDecimal("50.00"), result.newBalance());
        assertEquals(new BigDecimal("100.00"), toClient.getBalance());
        verify(clientStorage, times(2)).save(any(Client.class));
    }

    @Test
    void transferDeclinedInsufficientFunds() {
        long fromId = 1L;
        long toId = 2L;
        BigDecimal amount = new BigDecimal("150.00");
        Client fromClient = new Client(fromId, new BigDecimal("100.00"));
        Client toClient = new Client(toId, new BigDecimal("50.00"));

        when(clientStorage.findById(fromId)).thenReturn(Optional.of(fromClient));
        when(clientStorage.findById(toId)).thenReturn(Optional.of(toClient));

        TransactionResult result = bankService.transfer(fromId, toId, amount);

        assertEquals(TransactionStatus.DECLINED, result.status());
        verify(clientStorage, never()).save(any(Client.class));
    }

    @Test
    void depositDeclinedWhenClientDoesNotExist() {
        long clientId = 1L;
        BigDecimal amount = new BigDecimal("50.00");
        when(clientStorage.findById(clientId)).thenReturn(Optional.empty());

        TransactionResult result = bankService.deposit(clientId, amount);

        assertEquals(TransactionStatus.DECLINED, result.status());
        verify(clientStorage, never()).save(any(Client.class));
    }
}
