package com.tps.comptesvc.services;

import com.tps.comptesvc.dtos.CompteDTO;
import com.tps.comptesvc.dtos.CompteRequestDTO;
import com.tps.comptesvc.entities.TypeCompte;

import java.util.List;

public interface Comptesvc {
    
    // Opérations CRUD
    CompteDTO createCompte(CompteRequestDTO requestDTO);
    CompteDTO getCompteById(Long id);
    List<CompteDTO> getAllComptes();
    CompteDTO updateCompte(Long id, CompteRequestDTO requestDTO);
    void deleteCompte(Long id);
    
    // Recherches
    List<CompteDTO> getComptesByType(TypeCompte type);
    List<CompteDTO> getComptesBySoldeGreaterThan(Double solde);
    
    // Opérations métier
    CompteDTO deposer(Long id, Double montant);
    CompteDTO retirer(Long id, Double montant);
    void virement(Long idSource, Long idDestination, Double montant);
    
    // Statistiques
    long getTotalComptes();
    double getSoldeMoyen();
    double getSoldeTotal();
}