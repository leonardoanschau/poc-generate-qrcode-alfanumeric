package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Base64;

@RestController
@RequestMapping("/qr")
public class QrController {

    private final QrService service;
    private final QrTokenRepository repository;

    public QrController(QrService service, QrTokenRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    // 1) Gera e devolve code + imagem em base64 (pra mostrar no app e também exibir o texto)
    @PostMapping
    public QrCreateResponse gerar(@RequestParam String cpf) {
        QrToken token = service.gerarParaCpf(cpf, Duration.ofMinutes(10));

        byte[] png = QrImage.gerarPng(token.getCode());
        String base64 = Base64.getEncoder().encodeToString(png);

        return new QrCreateResponse(token.getCode(), base64);
    }

    // 1b) GET que retorna o mesmo que o POST (code + imagem em base64)
    @GetMapping
    public QrCreateResponse gerarGet(@RequestParam String cpf) {
        QrToken token = service.gerarParaCpf(cpf, Duration.ofMinutes(10));

        byte[] png = QrImage.gerarPng(token.getCode());
        String base64 = Base64.getEncoder().encodeToString(png);

        return new QrCreateResponse(token.getCode(), base64);
    }

    // 2) Devolve só a imagem PNG (pra usar direto em <img src="/qr/image/A9F3">)
    @GetMapping(value = "/image/{code}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] imagem(@PathVariable String code) {
        QrToken t = repository.findByCode(code);

        if (t == null || t.isExpired()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return QrImage.gerarPng(code);
    }

    // 3) Valida/consome (serve tanto pra quem digitou o code quanto pra quem leu pelo QR)
    @PostMapping("/validar")
    public QrValidateResponse validar(@RequestParam String code,
                                      @RequestParam String cpf) {
        try {
            service.validarEConsumir(code, cpf);
            return new QrValidateResponse(true, "OK");
        } catch (IllegalArgumentException e) {
            return new QrValidateResponse(false, e.getMessage());
        }
    }
}
