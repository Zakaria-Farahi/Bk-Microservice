package com.tps.comptesvc.controllers;

import com.tps.comptesvc.dtos.CompteDTO;
import com.tps.comptesvc.dtos.CompteRequestDTO;
import com.tps.comptesvc.entities.TypeCompte;
import com.tps.comptesvc.services.Comptesvc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v3/comptes")
@Tag(name = "Gestion des Comptes (avec Service)", description = "API utilisant la couche Service")
public class CompteSvcController {

    @Autowired
    private Comptesvc comptesvc;

    @Operation(summary = "Récupérer tous les comptes")
    @GetMapping
    public List<CompteDTO> getAllComptes() {
        return comptesvc.getAllComptes();
    }

    @Operation(summary = "Récupérer un compte par ID")
    @GetMapping("/{id}")
    public ResponseEntity<CompteDTO> getCompteById(@PathVariable Long id) {
        try {
            CompteDTO compte = comptesvc.getCompteById(id);
            return ResponseEntity.ok(compte);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Créer un nouveau compte")
    @PostMapping
    public ResponseEntity<CompteDTO> createCompte(@RequestBody CompteRequestDTO requestDTO) {
        try {
            CompteDTO compte = comptesvc.createCompte(requestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(compte);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Modifier un compte")
    @PutMapping("/{id}")
    public ResponseEntity<CompteDTO> updateCompte(
            @PathVariable Long id, 
            @RequestBody CompteRequestDTO requestDTO) throws IllegalArgumentException {
        try {
            CompteDTO compte = comptesvc.updateCompte(id, requestDTO);
            return ResponseEntity.ok(compte);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Supprimer un compte")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompte(@PathVariable Long id) {
        try {
            comptesvc.deleteCompte(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Rechercher par type")
    @GetMapping("/type/{type}")
    public List<CompteDTO> getComptesByType(@PathVariable TypeCompte type) {
        return comptesvc.getComptesByType(type);
    }

    @Operation(summary = "Rechercher par solde minimum")
    @GetMapping("/solde/{montant}")
    public List<CompteDTO> getComptesBySolde(@PathVariable Double montant) {
        return comptesvc.getComptesBySoldeGreaterThan(montant);
    }

    // ========== OPÉRATIONS MÉTIER ==========

    @Operation(summary = "Déposer de l'argent", description = "Ajoute un montant au solde du compte")
    @PostMapping("/{id}/deposer")
    public ResponseEntity<CompteDTO> deposer(
            @Parameter(description = "ID du compte") @PathVariable Long id,
            @RequestBody OperationRequest request) throws IllegalArgumentException {
        try {
            CompteDTO compte = comptesvc.deposer(id, request.getMontant());
            return ResponseEntity.ok(compte);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Retirer de l'argent", description = "Retire un montant du solde du compte")
    @PostMapping("/{id}/retirer")
    public ResponseEntity<CompteDTO> retirer(
            @Parameter(description = "ID du compte") @PathVariable Long id,
            @RequestBody OperationRequest request) throws IllegalArgumentException {
        try {
            CompteDTO compte = comptesvc.retirer(id, request.getMontant());
            return ResponseEntity.ok(compte);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Virement entre comptes", description = "Transfère un montant d'un compte vers un autre")
    @PostMapping("/virement")
    public ResponseEntity<String> virement(@RequestBody VirementRequest request) throws IllegalArgumentException {
        try {
            comptesvc.virement(
                    request.getIdSource(), 
                    request.getIdDestination(), 
                    request.getMontant()
            );
            return ResponseEntity.ok("Virement effectué avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @Operation(summary = "Statistiques globales")
    @GetMapping("/stats")
    public ResponseEntity<StatsDTO> getStats() {
        StatsDTO stats = new StatsDTO(
                comptesvc.getTotalComptes(),
                comptesvc.getSoldeMoyen(),
                comptesvc.getSoldeTotal()
        );
        return ResponseEntity.ok(stats);
    }

    // ========== DTOs pour les requêtes ==========

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OperationRequest {
        private Double montant;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VirementRequest {
        private Long idSource;
        private Long idDestination;
        private Double montant;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatsDTO {
        private long totalComptes;
        private double soldeMoyen;
        private double soldeTotal;
    }
}