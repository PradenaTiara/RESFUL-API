package com.mbanking.data.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mbanking.data.model.ModelDaftarAntarRekening;
import com.mbanking.data.model.ModelRekening;
import com.mbanking.data.model.ModelUser;
import com.mbanking.data.repository.RepositoryDaftarAntarRekening;
import com.mbanking.data.repository.RepositoryRekening;
import com.mbanking.data.repository.RepositoryUser;
import com.mbanking.data.services.SessionService;

@RestController
@RequestMapping(path = "/daftarAntarRekening")
public class ControllerDaftarAntarRekening {

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryRekening repositoryRekening;

    @Autowired
    private RepositoryDaftarAntarRekening repositoryDaftarAntarRekening;

    @Autowired
    private SessionService sessionService;

    @PostMapping("/add")
    public ResponseEntity<Integer> tambahDaftarRekening(
            @RequestParam String username,
            @RequestParam String nomorRekening) {
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body(0);
        }
        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body(0);
        }
        if (nomorRekening == null || nomorRekening.isBlank()) {
            return ResponseEntity.badRequest().body(0);
        }
        Optional<ModelUser> userOpt = repositoryUser.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelUser user = userOpt.get();
        Optional<ModelRekening> rekeningOpt = repositoryRekening.findByNomorRekening(nomorRekening);
        if (rekeningOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);//rek tujuan tidak di temukan
        }
        ModelRekening rekeningTujuan = rekeningOpt.get();
        if (rekeningTujuan.getUser().getUsername().equals(username)) {
            return ResponseEntity.badRequest().body(0);
        }
        if (repositoryDaftarAntarRekening.existsByUserAndNomorRekeningTujuan(user, nomorRekening)) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelDaftarAntarRekening daftar = new ModelDaftarAntarRekening();
        daftar.setUser(user);
        daftar.setNomorRekeningTujuan(nomorRekening);
        daftar.setNamaPemilikRekening(rekeningTujuan.getNama());
        repositoryDaftarAntarRekening.save(daftar);
        return ResponseEntity.ok(1);
    }

    @GetMapping("/list/{username}")
    public ResponseEntity<?> getDaftarRekening(@PathVariable String username) {
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body(0);
        }
        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body(0);
        }
        Optional<ModelUser> userOpt = repositoryUser.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelUser user = userOpt.get();
        List<ModelDaftarAntarRekening> daftar = repositoryDaftarAntarRekening.findByUser(user);
        List<Object> response = daftar.stream().map(item -> {
            return new Object() {
                public final String nomorRekening = item.getNomorRekeningTujuan();
                public final String namaPemilik = item.getNamaPemilikRekening();
            };
        }).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Integer> hapusDaftarRekening(
            @RequestParam String username,
            @RequestParam String nomorRekening) {
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body(0);
        }
        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body(0);
        }
        if (nomorRekening == null || nomorRekening.isBlank()) {
            return ResponseEntity.badRequest().body(0);
        }

        Optional<ModelUser> userOpt = repositoryUser.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelUser user = userOpt.get();

        Optional<ModelDaftarAntarRekening> daftarOpt = repositoryDaftarAntarRekening
            .findByUserAndNomorRekeningTujuan(user, nomorRekening);

        if (daftarOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }

        repositoryDaftarAntarRekening.delete(daftarOpt.get());
        return ResponseEntity.ok(1);
    }

}
