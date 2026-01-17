package com.apka.s34013Bank.storage;

import com.apka.s34013Bank.model.Client;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ClientStorage {
    private final Map<Long, Client> clients = new HashMap<>();

    public Optional<Client> findById(long id) {
        return Optional.ofNullable(clients.get(id));
    }

    public Client save(Client client) {
        clients.put(client.getId(), client);
        return client;
    }

    public boolean existsById(long id) {
        return clients.containsKey(id);
    }

    public void deleteById(long id) {
        clients.remove(id);
    }

    public List<Client> findAll() {
        return new ArrayList<>(clients.values());
    }
}
