package com.mbanking.data.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mbanking.data.model.ModelBankTujuan;
import com.mbanking.data.model.ModelDaftarAntarBank;
import com.mbanking.data.model.ModelUser;
import com.mbanking.data.repository.RepositoryBankTujuan;
import com.mbanking.data.repository.RepositoryDaftarAntarBank;
import com.mbanking.data.repository.RepositoryUser;
import com.mbanking.data.services.SessionService;

@RestController
@RequestMapping("/daftarAntarBank")
public class ControllerDaftarAntarBank {
    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryDaftarAntarBank repositoryDaftarAntarBank;

    @Autowired
    private RepositoryBankTujuan repositoryBankTujuan;

    @Autowired
    private SessionService sessionService;

    @PostMapping("/add")
    public ResponseEntity<Integer> tambahDaftarAntarBank(
            @RequestParam String nomorRekeningTujuan,
            @RequestParam String namaBank,
            @RequestHeader("username") String usernameLogin) {

        if (!sessionService.isLoggedIn(usernameLogin)) {
            return ResponseEntity.status(401).body(0);
        }

        Optional<ModelUser> userOpt = repositoryUser.findByUsername(usernameLogin);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelUser user = userOpt.get();

        if (repositoryDaftarAntarBank.existsByUserAndNomorRekening(user, nomorRekeningTujuan)) {
            return ResponseEntity.badRequest().body(0);
        }

        Optional<ModelBankTujuan> bankTujuanOpt = repositoryBankTujuan.findByNomorRekening(nomorRekeningTujuan);
        if (bankTujuanOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }
        ModelBankTujuan bankTujuan = bankTujuanOpt.get();

        // cek apakah namaBank sesuai dengan data di bankTujuan
        if (!bankTujuan.getNamaBank().equalsIgnoreCase(namaBank)) {
            return ResponseEntity.badRequest().body(0);
        }

        ModelDaftarAntarBank data = new ModelDaftarAntarBank();
        data.setUser(user);
        data.setNamaBank(bankTujuan.getNamaBank());
        data.setNomorRekening(bankTujuan.getNomorRekening());
        data.setNamaPemilik(bankTujuan.getNamaPemilik());

        repositoryDaftarAntarBank.save(data);
        return ResponseEntity.ok(1);
    }

    // @GetMapping("/list/{username}")
    // public ResponseEntity<?> getListByUsername(@PathVariable String username) {
    //     if (!sessionService.isLoggedIn(username)) {
    //         return ResponseEntity.status(401).body(0);
    //     }

    //     List<ModelDaftarAntarBank> list = repositoryDaftarAntarBank.findListByUsername(username);
    //     return ResponseEntity.ok(list);
    // }

    @GetMapping("/list/{username}")
    public ResponseEntity<?> getListByUsername(@PathVariable String username) {
        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body(0);
        }

        Optional<ModelUser> optionalUser = repositoryUser.findByUsername(username);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(0);
        }

        ModelUser user = optionalUser.get();
        List<ModelDaftarAntarBank> list = repositoryDaftarAntarBank.findByUser(user);
        return ResponseEntity.ok(list);
    }


    @DeleteMapping("/delete")
    public ResponseEntity<Integer> deleteDaftarAntarBank(
            @RequestParam String nomorRekening,
            @RequestHeader("username") String usernameLogin) {
        if (!sessionService.isLoggedIn(usernameLogin)) {
            return ResponseEntity.status(401).body(0);
        }

        Optional<ModelUser> userOpt = repositoryUser.findByUsername(usernameLogin);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }

        ModelUser user = userOpt.get();
        Optional<ModelDaftarAntarBank> dataOpt = repositoryDaftarAntarBank.findByUserAndNomorRekening(user, nomorRekening);

        if (dataOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(0);
        }

        repositoryDaftarAntarBank.delete(dataOpt.get());
        return ResponseEntity.ok(1);
    }


}
