package com.mbanking.data.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mbanking.data.model.ModelRekening;
import com.mbanking.data.model.ModelUser;
import com.mbanking.data.repository.RepositoryRekening;
import com.mbanking.data.repository.RepositoryUser;
import com.mbanking.data.services.SessionService;

@RestController
@RequestMapping("/rekening")
public class ControllerRekening {

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryRekening repositoryRekening;

    @Autowired
    private SessionService sessionService;

    @GetMapping("/cekSaldo")
    public ResponseEntity<?> cekSaldo(@RequestParam String username) {
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body("0");
        }

        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body("0");
        }

        Optional<ModelUser> userOpt = repositoryUser.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("0");
        }
        ModelUser user = userOpt.get();

        List<ModelRekening> rekeningList = repositoryRekening.findByUser(user);
        if (rekeningList.isEmpty()) {
            return ResponseEntity.ok("0");
        }

        // hitung total saldo semua rekening
        BigDecimal totalSaldo = rekeningList.stream()
            .map(ModelRekening::getSaldo)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ResponseEntity.ok(totalSaldo);
    }

    @GetMapping("/infoRekening")
    public ResponseEntity<?> infoRekening(@RequestParam String username) {
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body("0");
        }

        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body("0");
        }

        Optional<ModelUser> userOptional = repositoryUser.findByUsername(username);
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(404).body("0");
        }

        ModelUser user = userOptional.get();

        // ambil hanya satu rekening milik user
        Optional<ModelRekening> rekeningOptional = repositoryRekening.findFirstByUser(user);

        if (rekeningOptional.isEmpty()) {
            return ResponseEntity.ok("0");
        }

        return ResponseEntity.ok(rekeningOptional.get());
    }

    @PutMapping("/updatePin")
    public ResponseEntity<Integer> gantiPinRekening(
            @RequestParam String username,
            @RequestParam int pinLama,
            @RequestParam int pinBaru,
            @RequestParam int konfirmasiPin) {
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body(0);
        }
        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body(0);
        }
        if (pinBaru < 100000 || pinBaru > 999999) { // misal PIN 6 digit
            return ResponseEntity.badRequest().body(0);
        }
        if (pinBaru != konfirmasiPin) {
            return ResponseEntity.badRequest().body(0);
        }

        Optional<ModelUser> userOpt = repositoryUser.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelUser user = userOpt.get();

        Optional<ModelRekening> rekeningOpt = repositoryRekening.findFirstByUser(user);
        if (rekeningOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelRekening rekening = rekeningOpt.get();

        // cek pin lama sesuai
        if (rekening.getPin() != pinLama) {
            return ResponseEntity.status(403).body(0);
        }

        // cek pin baru harus berbeda dari pin lama
        if (pinBaru == pinLama) {
            return ResponseEntity.badRequest().body(0);
        }

        rekening.setPin(pinBaru);
        repositoryRekening.save(rekening);

        return ResponseEntity.ok(1);
    }

}

