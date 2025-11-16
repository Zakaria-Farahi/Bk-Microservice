package com.tps.comptesvc.controllers;

import com.tps.comptesvc.dtos.CompteDTO;
import com.tps.comptesvc.dtos.CompteRequestDTO;
import com.tps.comptesvc.entities.Compte;
import com.tps.comptesvc.entities.TypeCompte;
import com.tps.comptesvc.mappers.CompteMapper;
import com.tps.comptesvc.repositories.CompteRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v2/comptes")
@Tag(name = "Gestion des Comptes (avec DTOs)", description = "API avec DTOs et Mappers")
public class CompteDTOController {

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private CompteMapper compteMapper;

    @Operation(summary = "Récupérer tous les comptes", description = "Retourne la liste de tous les comptes en DTO")
    @GetMapping
    public List<CompteDTO> getAllComptes() {
        return compteRepository.findAll()
                .stream()
                .map(compteMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Récupérer un compte par ID", description = "Retourne un compte spécifique en DTO")
    @GetMapping("/{id}")
    public ResponseEntity<CompteDTO> getCompteById(
            @Parameter(description = "ID du compte") @PathVariable Long id) {
        return compteRepository.findById(id)
                .map(compte -> ResponseEntity.ok(compteMapper.toDTO(compte)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Créer un nouveau compte", description = "Crée un compte à partir d'un RequestDTO")
    @PostMapping
    public ResponseEntity<CompteDTO> createCompte(@RequestBody CompteRequestDTO requestDTO) {
        Compte compte = compteMapper.toEntity(requestDTO);
        Compte savedCompte = compteRepository.save(compte);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(compteMapper.toDTO(savedCompte));
    }

    @Operation(summary = "Modifier un compte", description = "Met à jour un compte existant")
    @PutMapping("/{id}")
    public ResponseEntity<CompteDTO> updateCompte(
            @Parameter(description = "ID du compte") @PathVariable Long id,
            @RequestBody CompteRequestDTO requestDTO) {
        return compteRepository.findById(id)
                .map(compte -> {
                    compte.setSolde(requestDTO.getSolde());
                    compte.setType(requestDTO.getType());
                    compte.setDateCreation(requestDTO.getDateCreation());
                    Compte updatedCompte = compteRepository.save(compte);
                    return ResponseEntity.ok(compteMapper.toDTO(updatedCompte));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Supprimer un compte", description = "Supprime un compte par son ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompte(
            @Parameter(description = "ID du compte") @PathVariable Long id) {
        if (compteRepository.existsById(id)) {
            compteRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Rechercher par type", description = "Retourne les comptes d'un type spécifique")
    @GetMapping("/type/{type}")
    public List<CompteDTO> getComptesByType(
            @Parameter(description = "Type de compte") @PathVariable TypeCompte type) {
        return compteRepository.findByType(type)
                .stream()
                .map(compteMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Rechercher par solde minimum", description = "Retourne les comptes avec un solde supérieur")
    @GetMapping("/solde/{montant}")
    public List<CompteDTO> getComptesBySolde(
            @Parameter(description = "Montant minimum") @PathVariable Double montant) {
        return compteRepository.findBySoldeGreaterThan(montant)
                .stream()
                .map(compteMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Operation(summary = "Statistiques", description = "Retourne des statistiques sur les comptes")
    @GetMapping("/stats")
    public ResponseEntity<CompteStatsDTO> getStats() {
        List<Compte> comptes = compteRepository.findAll();

        long totalComptes = comptes.size();
        double soldeMoyen = comptes.stream()
                .mapToDouble(Compte::getSolde)
                .average()
                .orElse(0.0);
        double soldeTotal = comptes.stream()
                .mapToDouble(Compte::getSolde)
                .sum();
        long nombreCourant = comptes.stream()
                .filter(c -> c.getType() == TypeCompte.COURANT)
                .count();
        long nombreEpargne = comptes.stream()
                .filter(c -> c.getType() == TypeCompte.EPARGNE)
                .count();

        CompteStatsDTO stats = new CompteStatsDTO(
                totalComptes,
                soldeMoyen,
                soldeTotal,
                nombreCourant,
                nombreEpargne
        );

        return ResponseEntity.ok(stats);
    }

    // DTO interne pour les statistiques
    public static class CompteStatsDTO {
        private long totalComptes;
        private double soldeMoyen;
        private double soldeTotal;
        private long nombreCompteCourant;
        private long nombreCompteEpargne;

        public CompteStatsDTO(long totalComptes, double soldeMoyen, double soldeTotal,
                              long nombreCompteCourant, long nombreCompteEpargne) {
            this.totalComptes = totalComptes;
            this.soldeMoyen = soldeMoyen;
            this.soldeTotal = soldeTotal;
            this.nombreCompteCourant = nombreCompteCourant;
            this.nombreCompteEpargne = nombreCompteEpargne;
        }

        public long getTotalComptes() {
            return totalComptes;
        }

        public void setTotalComptes(long totalComptes) {
            this.totalComptes = totalComptes;
        }

        public double getSoldeMoyen() {
            return soldeMoyen;
        }

        public void setSoldeMoyen(double soldeMoyen) {
            this.soldeMoyen = soldeMoyen;
        }

        public double getSoldeTotal() {
            return soldeTotal;
        }

        public void setSoldeTotal(double soldeTotal) {
            this.soldeTotal = soldeTotal;
        }

        public long getNombreCompteCourant() {
            return nombreCompteCourant;
        }

        public void setNombreCompteCourant(long nombreCompteCourant) {
            this.nombreCompteCourant = nombreCompteCourant;
        }

        public long getNombreCompteEpargne() {
            return nombreCompteEpargne;
        }

        public void setNombreCompteEpargne(long nombreCompteEpargne) {
            this.nombreCompteEpargne = nombreCompteEpargne;
        }
    }
}
