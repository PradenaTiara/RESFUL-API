package com.mbanking.data.seeder;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.mbanking.data.model.ModelBankTujuan;
import com.mbanking.data.repository.RepositoryBankTujuan;

@Component
public class BankTujuanSeeder implements CommandLineRunner {

    @Autowired
    private RepositoryBankTujuan repositoryBankTujuan;

    @Override
    public void run(String... args) throws Exception {
        if (repositoryBankTujuan.count() == 0) {
            repositoryBankTujuan.save(new ModelBankTujuan("Bank Mandiri", "1234567890", "Andi Saputra"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank BRI", "0987654321", "Siti Aminah"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank BNI", "5556667778", "Rudi Hartono"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank BTN", "2223334445", "Tono Wijaya"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank CIMB Niaga", "1112223334", "Fitriani Dewi"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank Danamon", "6667778889", "Galih Saputra"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank Panin", "3334445556", "Yuliarti Syah"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank Mega", "7778889990", "Irfan Nurhalim"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank Permata", "8889990001", "Maya Sari"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank Jago", "9990001112", "Rangga Pratama"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank Muamalat", "4445556667", "Ahmad Fauzan"));
            repositoryBankTujuan.save(new ModelBankTujuan("Bank OCBC NISP", "5556667770", "Lina Kurniawan"));

            System.out.println(">> Dummy bank tujuan (luar rekening) berhasil dimasukkan.");
        }
    }
}
