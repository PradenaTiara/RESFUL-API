package com.mbanking.data.controller;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mbanking.data.model.ModelRekening;
import com.mbanking.data.model.ModelUser;
import com.mbanking.data.repository.RepositoryRekening;
import com.mbanking.data.repository.RepositoryUser;
import com.mbanking.data.services.SessionService;

@RestController
@RequestMapping(path = "/user")
public class ControllerUser {

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryRekening repositoryRekening;

    @Autowired
    private SessionService sessionService;

    @PostMapping("/register")
    public @ResponseBody Integer register(@RequestBody ModelUser mu) {
            if (mu.getUsername() == null || mu.getUsername().isBlank() ||
                mu.getKataSandi() == null || mu.getKataSandi().isBlank() ||
                mu.getKonfirmasiKataSandi() == null || mu.getKonfirmasiKataSandi().isBlank() ||
                mu.getEmail() == null || mu.getEmail().isBlank() ||
                mu.getNotelp() == null || mu.getNotelp().isBlank()) {
                return 0; // ResponseEntity.badRequest().body("Data tidak lengkap");
            }

            if (!mu.getKataSandi().equals(mu.getKonfirmasiKataSandi())) {
                return 0; //ResponseEntity.badRequest().body("Konfirmasi kata sandi tidak cocok");
            }

            if (repositoryUser.existsByUsername(mu.getUsername())) {
                return 0; //ResponseEntity.badRequest().body("Username sudah terdaftar");
            }

            ModelUser MU = new ModelUser();
            MU.setUsername(mu.getUsername());
            MU.setKataSandi(mu.getKataSandi());
            MU.setEmail(mu.getEmail());
            MU.setNotelp(mu.getNotelp());
            repositoryUser.save(MU);

            return 1; //ResponseEntity.ok("Registrasi berhasil");
    }


    @PostMapping("/addRekening")
    public @ResponseBody Integer tambahNomorRekening(@RequestBody ModelRekening mr) {
        if (mr.getUser() == null || mr.getUser().getUsername() == null) {
            return 0; //ResponseEntity.badRequest().body("Username harus disediakan");
        }
        Optional<ModelUser> userOptional = repositoryUser.findByUsername(mr.getUser().getUsername());
        if (userOptional.isEmpty()) {
            return 0; //ResponseEntity.badRequest().body("User tidak ditemukan");
        }
        ModelUser user = userOptional.get();
        String pin = String.valueOf(mr.getPin());
        if (pin.length() != 6) {
            return 0; //ResponseEntity.badRequest().body("PIN harus 6 digit");
        }
        if (user.getNomorRekening() != null) {
            return 0; //ResponseEntity.badRequest().body("User sudah memiliki rekening");
        }

        String noRek;
        do {
            noRek = generateNoRekening();
        } while (repositoryRekening.existsByNomorRekening(noRek));
        ModelRekening rekening = new ModelRekening();

        rekening.setNomorRekening(noRek);
        rekening.setPin(mr.getPin());
        rekening.setSaldo(BigDecimal.valueOf(50000));
        rekening.setUser(user);
        rekening.setNama(user.getUsername());

        user.setNomorRekening(rekening);

        repositoryRekening.save(rekening);
        repositoryUser.save(user);

        return 1;  //ResponseEntity.ok("Rekening berhasil ditambahkan: " + noRek);
    }

    @PostMapping("/login")
    public @ResponseBody Integer login(@RequestBody ModelUser loginRequest) {
        Optional<ModelUser> MU = repositoryUser.findByUsername(loginRequest.getUsername());
        if (MU.isEmpty()) {
            return 0; //ResponseEntity.status(401).body("User tidak ditemukan");
        }

        ModelUser mu = MU.get();
        if (mu.getKataSandi().equals(loginRequest.getKataSandi())) {
            sessionService.login(loginRequest.getUsername());  
            return 1; //ResponseEntity.ok("Login berhasil");
        }

        return 0; //ResponseEntity.status(401).body("Password salah");
    }

    @PostMapping("/logout")
    public @ResponseBody Integer logout(@RequestParam String username) {
        if (username == null || username.isBlank()) {
            return 0; //ResponseEntity.badRequest().body("Username harus diisi");
        }
        if (sessionService.isLoggedIn(username)) {
            sessionService.logout(username);
            return 1; //ResponseEntity.ok("Logout berhasil");
        } else {
            return 0; //ResponseEntity.status(400).body("User belum login atau sudah logout");
        }
    }

    private @ResponseBody String generateNoRekening() {
        String noRek;
        do {
            noRek = String.valueOf(100000000 + (int) (Math.random() * 900000000));
        } while (nomorRekeningSudahDipakai(noRek));
        return noRek;
    }

    private @ResponseBody boolean nomorRekeningSudahDipakai(String nomorRek) {
        Iterable<ModelRekening> semuaRek = repositoryRekening.findAll();
        for (ModelRekening r : semuaRek) {
            if (nomorRek.equals(r.getNomorRekening())) {
                return true;
            }
        }
        return false;
    }
}

