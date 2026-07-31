package com.coupon.service;

import com.coupon.dto.ClientResponse;
import com.coupon.dto.CreateClientRequest;
import com.coupon.exception.GeneralException;
import com.coupon.model.Client;
import com.coupon.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    public void create(CreateClientRequest request) {

        String uti = UUID.randomUUID().toString();

        log.info("[{}] Starting client creation. Email={}", uti, request.getEmail());

        if (clientRepository.existsByEmail(request.getEmail())) {
            throw new GeneralException("client already exists with email %s".formatted(request.getEmail()));
        }

        Client client = new Client();

        client.setFirstName(request.getFirstName());
        client.setLastName(request.getLastName());
        client.setEmail(request.getEmail());
        client.setPhone(request.getPhone());

        clientRepository.save(client);

        log.info("[{}] Client created successfully. Id={} Email={}",
                uti,
                client.getId(),
                client.getEmail());
    }

    public List<ClientResponse> getAll() {

        String uti = UUID.randomUUID().toString();

        log.info("[{}] Retrieving all clients.", uti);

        List<ClientResponse> response = clientRepository.findAll()
                .stream()
                .map(client -> ClientResponse.builder()
                        .id(client.getId())
                        .firstName(client.getFirstName())
                        .lastName(client.getLastName())
                        .email(client.getEmail())
                        .phone(client.getPhone())
                        .build())
                .toList();

        log.info("[{}] Clients retrieved successfully. Total={}",
                uti,
                response.size());

        return response;
    }
}