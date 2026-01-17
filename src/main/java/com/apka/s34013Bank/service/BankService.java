package com.apka.s34013Bank.service;

import com.apka.s34013Bank.model.Client;
import com.apka.s34013Bank.model.TransactionResult;
import com.apka.s34013Bank.model.TransactionStatus;
import com.apka.s34013Bank.storage.ClientStorage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class BankService {
    private final ClientStorage clientStorage;

    public BankService(ClientStorage clientStorage) {
        this.clientStorage = clientStorage;
    }

    public TransactionResult registerClient(long clientId, BigDecimal initialBalance) {
        if (clientStorage.existsById(clientId)) {
            return new TransactionResult(TransactionStatus.DECLINED, null);
        }
        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            return new TransactionResult(TransactionStatus.DECLINED, null);
        }
        Client client = new Client(clientId, initialBalance);
        clientStorage.save(client);
        return new TransactionResult(TransactionStatus.ACCEPTED, initialBalance);
    }

    public TransactionResult transfer(long fromId, long toId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new TransactionResult(TransactionStatus.DECLINED, null);
        }

        Optional<Client> fromClientOpt = clientStorage.findById(fromId);
        Optional<Client> toClientOpt = clientStorage.findById(toId);

        if (fromClientOpt.isEmpty() || toClientOpt.isEmpty()) {
            return new TransactionResult(TransactionStatus.DECLINED, null);
        }

        Client fromClient = fromClientOpt.get();
        Client toClient = toClientOpt.get();

        if (fromClient.getBalance().compareTo(amount) < 0) {
            return new TransactionResult(TransactionStatus.DECLINED, null);
        }

        fromClient.setBalance(fromClient.getBalance().subtract(amount));
        toClient.setBalance(toClient.getBalance().add(amount));

        clientStorage.save(fromClient);
        clientStorage.save(toClient);

        return new TransactionResult(TransactionStatus.ACCEPTED, fromClient.getBalance());
    }

    public TransactionResult deposit(long clientId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new TransactionResult(TransactionStatus.DECLINED, null);
        }

        Optional<Client> clientOpt = clientStorage.findById(clientId);
        if (clientOpt.isEmpty()) {
            return new TransactionResult(TransactionStatus.DECLINED, null);
        }

        Client client = clientOpt.get();
        client.setBalance(client.getBalance().add(amount));
        clientStorage.save(client);

        return new TransactionResult(TransactionStatus.ACCEPTED, client.getBalance());
    }

    public TransactionResult removeAccount(long clientId) {
        clientStorage.deleteById(clientId);
        return new TransactionResult(TransactionStatus.ACCEPTED, null);
    }

    public Optional<Client> getClient(long clientId) {
        return clientStorage.findById(clientId);
    }
}
