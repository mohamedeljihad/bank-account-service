package ma.enset.bankaccountservice.service;

import ma.enset.bankaccountservice.dto.BankAccountRequestDTO;
import ma.enset.bankaccountservice.dto.BankAccountResponseDTO;

import java.util.List;

/** Étape 10 : la couche métier du micro-service. */
public interface AccountService {
    List<BankAccountResponseDTO> getAccounts();
    BankAccountResponseDTO getAccount(String id);
    BankAccountResponseDTO addAccount(BankAccountRequestDTO requestDTO);
    BankAccountResponseDTO updateAccount(String id, BankAccountRequestDTO requestDTO);
    void deleteAccount(String id);
}
