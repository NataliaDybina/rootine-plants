package de.rootine.backend.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class IdService {
    public String randomUUID() {
        return UUID.randomUUID().toString();
    }
}
