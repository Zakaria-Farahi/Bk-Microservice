package com.tps.comptesvc.controllers;

import com.tps.comptesvc.entities.Compte;
import com.tps.comptesvc.entities.TypeCompte;
import com.tps.comptesvc.repositories.CompteRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comptes")
@Tag(name = "Gestion des Comptes", description = "API pour gérer les comptes bancaires")
public class CompteController {

    @Autowired
    private CompteRepository compteRepository;

    @Operation(summary = "Récupérer tous les comptes", description = "Retourne la liste de tous les comptes")
    @GetMapping
    public List<Compte> getAllComptes() {
        return compteRepository.findAll();
    }

    @Operation(summary = "Récupérer un compte par ID", description = "Retourne un compte spécifique")
    @GetMapping("/{id}")
    public ResponseEntity<Compte> getCompteById(
            @Parameter(description = "ID du compte à récupérer") @PathVariable Long id) {
        return compteRepository.findById(id)
                .map(compte -> ResponseEntity.ok(compte))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Créer un nouveau compte", description = "Crée un nouveau compte bancaire")
    @PostMapping
    public ResponseEntity<Compte> createCompte(@RequestBody Compte compte) {
        Compte savedCompte = compteRepository.save(compte);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCompte);
    }

    @Operation(summary = "Modifier un compte", description = "Met à jour un compte existant")
    @PutMapping("/{id}")
    public ResponseEntity<Compte> updateCompte(
            @Parameter(description = "ID du compte à modifier") @PathVariable Long id,
            @RequestBody Compte compteDetails) {
        return compteRepository.findById(id)
                .map(compte -> {
                    compte.setSolde(compteDetails.getSolde());
                    compte.setType(compteDetails.getType());
                    compte.setDateCreation(compteDetails.getDateCreation());
                    Compte updatedCompte = compteRepository.save(compte);
                    return ResponseEntity.ok(updatedCompte);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Supprimer un compte", description = "Supprime un compte par son ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompte(
            @Parameter(description = "ID du compte à supprimer") @PathVariable Long id) {
        if (compteRepository.existsById(id)) {
            compteRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Rechercher par type", description = "Retourne les comptes d'un type spécifique")
    @GetMapping("/type/{type}")
    public List<Compte> getComptesByType(
            @Parameter(description = "Type de compte (COURANT ou EPARGNE)") @PathVariable TypeCompte type) {
        return compteRepository.findByType(type);
    }

    @Operation(summary = "Rechercher par solde minimum", description = "Retourne les comptes avec un solde supérieur au montant")
    @GetMapping("/solde/{montant}")
    public List<Compte> getComptesBySolde(
            @Parameter(description = "Montant minimum du solde") @PathVariable Double montant) {
        return compteRepository.findBySoldeGreaterThan(montant);
    }

    @Operation(summary = "Compter les comptes", description = "Retourne le nombre total de comptes")
    @GetMapping("/stats/count")
    public Long countComptes() {
        return compteRepository.count();
    }
}