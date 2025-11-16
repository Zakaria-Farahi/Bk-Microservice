package com.tps.comptesvc.services;

import com.tps.comptesvc.dtos.CompteDTO;
import com.tps.comptesvc.dtos.CompteRequestDTO;
import com.tps.comptesvc.entities.Compte;
import com.tps.comptesvc.entities.TypeCompte;
import com.tps.comptesvc.mappers.CompteMapper;
import com.tps.comptesvc.repositories.CompteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ComptesvcImpl implements Comptesvc {

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private CompteMapper compteMapper;

    @Override
    public CompteDTO createCompte(CompteRequestDTO requestDTO) {
        // Validation métier
        if (requestDTO.getSolde() < 0) {
            throw new IllegalArgumentException("Le solde initial ne peut pas être négatif");
        }
        
        Compte compte = compteMapper.toEntity(requestDTO);
        Compte savedCompte = compteRepository.save(compte);
        return compteMapper.toDTO(savedCompte);
    }

    @Override
    public CompteDTO getCompteById(Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec l'ID : " + id));
        return compteMapper.toDTO(compte);
    }

    @Override
    public List<CompteDTO> getAllComptes() {
        return compteRepository.findAll()
                .stream()
                .map(compteMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CompteDTO updateCompte(Long id, CompteRequestDTO requestDTO) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec l'ID : " + id));
        
        // Validation métier
        if (requestDTO.getSolde() < 0) {
            throw new IllegalArgumentException("Le solde ne peut pas être négatif");
        }
        
        compte.setSolde(requestDTO.getSolde());
        compte.setType(requestDTO.getType());
        compte.setDateCreation(requestDTO.getDateCreation());
        
        Compte updatedCompte = compteRepository.save(compte);
        return compteMapper.toDTO(updatedCompte);
    }

    @Override
    public void deleteCompte(Long id) {
        if (!compteRepository.existsById(id)) {
            throw new RuntimeException("Compte introuvable avec l'ID : " + id);
        }
        compteRepository.deleteById(id);
    }

    @Override
    public List<CompteDTO> getComptesByType(TypeCompte type) {
        return compteRepository.findByType(type)
                .stream()
                .map(compteMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CompteDTO> getComptesBySoldeGreaterThan(Double solde) {
        return compteRepository.findBySoldeGreaterThan(solde)
                .stream()
                .map(compteMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CompteDTO deposer(Long id, Double montant) {
        // Validation
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant du dépôt doit être positif");
        }
        
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec l'ID : " + id));
        
        // Opération métier
        compte.setSolde(compte.getSolde() + montant);
        
        Compte updatedCompte = compteRepository.save(compte);
        return compteMapper.toDTO(updatedCompte);
    }

    @Override
    public CompteDTO retirer(Long id, Double montant) {
        // Validation
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant du retrait doit être positif");
        }
        
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec l'ID : " + id));
        
        // Règle métier : vérifier le solde
        if (compte.getSolde() < montant) {
            throw new IllegalArgumentException("Solde insuffisant. Solde actuel : " + compte.getSolde());
        }
        
        // Opération métier
        compte.setSolde(compte.getSolde() - montant);
        
        Compte updatedCompte = compteRepository.save(compte);
        return compteMapper.toDTO(updatedCompte);
    }

    @Override
    public void virement(Long idSource, Long idDestination, Double montant) {
        // Validation
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant du virement doit être positif");
        }
        
        if (idSource.equals(idDestination)) {
            throw new IllegalArgumentException("Le compte source et destination ne peuvent pas être identiques");
        }
        
        // Récupération des comptes
        Compte compteSource = compteRepository.findById(idSource)
                .orElseThrow(() -> new RuntimeException("Compte source introuvable avec l'ID : " + idSource));
        
        Compte compteDestination = compteRepository.findById(idDestination)
                .orElseThrow(() -> new RuntimeException("Compte destination introuvable avec l'ID : " + idDestination));
        
        // Règle métier : vérifier le solde
        if (compteSource.getSolde() < montant) {
            throw new IllegalArgumentException("Solde insuffisant sur le compte source. Solde actuel : " + compteSource.getSolde());
        }
        
        // Opération métier (transactionnelle)
        compteSource.setSolde(compteSource.getSolde() - montant);
        compteDestination.setSolde(compteDestination.getSolde() + montant);
        
        compteRepository.save(compteSource);
        compteRepository.save(compteDestination);
    }

    @Override
    public long getTotalComptes() {
        return compteRepository.count();
    }

    @Override
    public double getSoldeMoyen() {
        return compteRepository.findAll()
                .stream()
                .mapToDouble(Compte::getSolde)
                .average()
                .orElse(0.0);
    }

    @Override
    public double getSoldeTotal() {
        return compteRepository.findAll()
                .stream()
                .mapToDouble(Compte::getSolde)
                .sum();
    }
}