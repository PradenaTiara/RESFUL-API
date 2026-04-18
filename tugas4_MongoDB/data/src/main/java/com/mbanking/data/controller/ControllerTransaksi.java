package com.mbanking.data.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mbanking.data.model.ModelRekening;
import com.mbanking.data.model.ModelTransaksi;
import com.mbanking.data.model.ModelTransaksi.TipeTransaksi;
import com.mbanking.data.model.ModelUser;
import com.mbanking.data.repository.RepositoryDaftarAntarBank;
import com.mbanking.data.repository.RepositoryDaftarAntarRekening;
import com.mbanking.data.repository.RepositoryRekening;
import com.mbanking.data.repository.RepositoryTransaksi;
import com.mbanking.data.repository.RepositoryUser;
import com.mbanking.data.services.SessionService;

@RestController
@RequestMapping("/transaksi")
public class ControllerTransaksi {

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private RepositoryRekening repositoryRekening;

    @Autowired
    private RepositoryDaftarAntarRekening repositoryDaftarAntarRekening;

    @Autowired
    private RepositoryDaftarAntarBank repositoryDaftarAntarBank;

    @Autowired
    private RepositoryTransaksi repositoryTransaksi;  

    @Autowired
    private SessionService sessionService;

    @PostMapping("/transferAntarRekening")
    public @ResponseBody Integer kirimSaldoSederhana(
            @RequestParam String username,
            @RequestParam String keNomorRekening,
            @RequestParam BigDecimal jumlah,
            @RequestParam int pin) {

        // validasi input
        if (username == null || username.isBlank() ||
            keNomorRekening == null || keNomorRekening.isBlank() ||
            jumlah == null || jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            return 0; //ResponseEntity.badRequest().body("Input tidak valid");
        }

        if (!sessionService.isLoggedIn(username)) {
            return 0; //ResponseEntity.status(401).body("Silakan login terlebih dahulu");
        }

        Optional<ModelUser> userOpt = repositoryUser.findByUsername(username);
        if (userOpt.isEmpty()) {
            return 0; //ResponseEntity.badRequest().body("User tidak ditemukan");
        }
        ModelUser user = userOpt.get();

        List<ModelRekening> rekeningUserList = repositoryRekening.findByUser(user);
        if (rekeningUserList.isEmpty()) {
            return 0; //ResponseEntity.badRequest().body("User belum memiliki rekening");
        }
        if (rekeningUserList.size() > 1) {
            return 0; //ResponseEntity.badRequest().body("User memiliki lebih dari satu rekening, mohon tentukan rekening sumber");
        }

        ModelRekening dariRekening = rekeningUserList.get(0);

        if (dariRekening.getPin() != pin) {
            return 0; //ResponseEntity.status(403).body("PIN salah");
        }

        if (dariRekening.getSaldo().compareTo(jumlah) < 0) {
            return 0; //ResponseEntity.badRequest().body("Saldo tidak mencukupi");
        }

        Optional<ModelRekening> keRekOpt = repositoryRekening.findByNomorRekening(keNomorRekening);
        if (keRekOpt.isEmpty()) {
            return 0; //ResponseEntity.badRequest().body("Rekening tujuan tidak ditemukan");
        }

        boolean isTerdaftar = repositoryDaftarAntarRekening.existsByUserAndNomorRekeningTujuan(user, keNomorRekening);
        if (!isTerdaftar) {
            return 0; //ResponseEntity.badRequest().body("Nomor rekening tujuan belum terdaftar");
        }

        ModelRekening keRekening = keRekOpt.get();

        // proses transfer
        dariRekening.setSaldo(dariRekening.getSaldo().subtract(jumlah));
        keRekening.setSaldo(keRekening.getSaldo().add(jumlah));

        repositoryRekening.save(dariRekening);
        repositoryRekening.save(keRekening);

        // catat transaksi keluar
        ModelTransaksi transaksiKeluar = new ModelTransaksi();
        transaksiKeluar.setNomorRekening(dariRekening.getNomorRekening());
        transaksiKeluar.setTipe(TipeTransaksi.KELUAR);
        transaksiKeluar.setJumlah(jumlah);
        transaksiKeluar.setWaktu(LocalDateTime.now());
        transaksiKeluar.setKeterangan("Transfer ke rekening " + keNomorRekening);
        repositoryTransaksi.save(transaksiKeluar);

        // catat transaksi masuk
        ModelTransaksi transaksiMasuk = new ModelTransaksi();
        transaksiMasuk.setNomorRekening(keNomorRekening);
        transaksiMasuk.setTipe(TipeTransaksi.MASUK);
        transaksiMasuk.setJumlah(jumlah);
        transaksiMasuk.setWaktu(LocalDateTime.now());
        transaksiMasuk.setKeterangan("Transfer dari rekening " + dariRekening.getNomorRekening());
        repositoryTransaksi.save(transaksiMasuk);

        return 1; //ResponseEntity.ok("Transfer berhasil sebesar " + jumlah + " ke " + keNomorRekening);
    }

    @PostMapping("/transferAntarBank")
    public @ResponseBody Integer transferAntarBank(
            @RequestParam String username,
            @RequestParam String keNomorRekening,
            @RequestParam BigDecimal jumlah,
            @RequestParam int pin) {

        if (!sessionService.isLoggedIn(username)) {
            return 0; //ResponseEntity.status(401).body("Silakan login terlebih dahulu");
        }

        Optional<ModelUser> userOpt = repositoryUser.findByUsername(username);
        if (userOpt.isEmpty()) {
            return 0; // ResponseEntity.badRequest().body("User tidak ditemukan");
        }
        ModelUser user = userOpt.get();

        // Ambil rekening milik user (asumsi hanya satu rekening)
        List<ModelRekening> rekeningList = repositoryRekening.findByUser(user);
        if (rekeningList.isEmpty()) {
            return 0;  //ResponseEntity.badRequest().body("User belum memiliki rekening");
        }
        ModelRekening dariRekening = rekeningList.get(0);

        if (dariRekening.getPin() != pin) {
            return 0; //ResponseEntity.status(403).body("PIN salah");
        }

        if (dariRekening.getSaldo().compareTo(jumlah) < 0) {
            return 0; //ResponseEntity.badRequest().body("Saldo tidak mencukupi");
        }

        // Validasi apakah rekening tujuan terdaftar di daftar antar bank user
        boolean isTerdaftar = repositoryDaftarAntarBank
                .existsByUserAndNomorRekening(user, keNomorRekening);
        if (!isTerdaftar) {
            return 0; //ResponseEntity.badRequest().body("Rekening tujuan belum terdaftar di daftar antar bank");
        }

        // Kurangi saldo
        dariRekening.setSaldo(dariRekening.getSaldo().subtract(jumlah));
        repositoryRekening.save(dariRekening);

        // Ambil nama bank tujuan dari daftar antar bank
        String namaBankTujuan = repositoryDaftarAntarBank
                .findByUserAndNomorRekening(user, keNomorRekening)
                .map(d -> d.getNamaBank())
                .orElse("Bank tidak dikenal");

        // Simpan transaksi keluar
        ModelTransaksi transaksiKeluar = new ModelTransaksi();
        transaksiKeluar.setNomorRekening(dariRekening.getNomorRekening());
        transaksiKeluar.setTipe(TipeTransaksi.KELUAR);
        transaksiKeluar.setJumlah(jumlah);
        transaksiKeluar.setWaktu(LocalDateTime.now());
        transaksiKeluar.setKeterangan("Transfer ke rekening antar bank: " + keNomorRekening + " (" + namaBankTujuan + ")");
        repositoryTransaksi.save(transaksiKeluar);

        return 1; //ResponseEntity.ok("Transfer antar bank berhasil sebesar " + jumlah + " ke " + keNomorRekening + " (" + namaBankTujuan + ")");
    }

    @GetMapping("/mutasiRekening")
    public ResponseEntity<?> getMutasiByUsername(@RequestParam String username) {
        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body("0");
        }

        if (!sessionService.isLoggedIn(username)) {
            return ResponseEntity.status(401).body("0");
        }

        Optional<ModelUser> userOptional = repositoryUser.findByUsername(username);
        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("0");
        }
        ModelUser user = userOptional.get();

        // ambil semua rekening milik user
        List<ModelRekening> rekeningList = repositoryRekening.findByUser(user);
        if (rekeningList.isEmpty()) {
            return ResponseEntity.ok("0");
        }

        // ambil nomor rekeningnya saja
        List<String> nomorRekeningList = rekeningList.stream()
            .map(ModelRekening::getNomorRekening)
            .toList();

        // ambil semua transaksi untuk semua rekening user, urut descending by waktu
        List<ModelTransaksi> transaksiList = repositoryTransaksi.findByNomorRekeningInOrderByWaktuDesc(nomorRekeningList);

        if (transaksiList.isEmpty()) {
            return ResponseEntity.ok("");
        }

        return ResponseEntity.ok(transaksiList);
    }

}

