package com.example.demo;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class QrService {

    private final QrTokenRepository repository;

    public QrService(QrTokenRepository repository) {
        this.repository = repository;
    }

    public QrToken gerarParaCpf(String cpf, Duration validade) {
        while (true) {
            String code = gerarCode4();

            QrToken token = new QrToken();
            token.setCode(code);
            token.setCpf(cpf);
            token.setExpiresAt(Instant.now().plus(validade));
            token.setUsed(false);

            try {
                return repository.save(token);
            } catch (DuplicateKeyException e) {
                // code repetido -> tenta outro
            }
        }
    }

    public void validarEConsumir(String code, String cpf) {
        QrToken t = repository.findByCode(code);

        if (t == null) throw new IllegalArgumentException("Código inexistente");
        if (t.isUsed()) throw new IllegalArgumentException("Código já usado");
        if (t.isExpired()) throw new IllegalArgumentException("Código expirado");
        if (!t.getCpf().equals(cpf)) throw new IllegalArgumentException("CPF não confere");

        t.setUsed(true);
        repository.save(t);
    }

    private String gerarCode4() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        var sb = new StringBuilder(4);

        for (int i = 0; i < 4; i++) {
            int idx = ThreadLocalRandom.current().nextInt(chars.length());
            sb.append(chars.charAt(idx));
        }
        return sb.toString();
    }
}
