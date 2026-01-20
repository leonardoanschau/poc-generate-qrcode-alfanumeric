package com.example.demo;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface QrTokenRepository extends MongoRepository<QrToken, String> {
    QrToken findByCode(String code);
}
