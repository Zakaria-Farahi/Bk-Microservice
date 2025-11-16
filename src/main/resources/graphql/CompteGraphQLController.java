package com.tps.comptesvc.graphql;

import com.tps.comptesvc.dtos.CompteDTO;
import com.tps.comptesvc.dtos.CompteRequestDTO;
import com.tps.comptesvc.entities.TypeCompte;
import com.tps.comptesvc.services.comptesvc;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
public class CompteGraphQLController {

    @Autowired
    private comptesvc comptesvc;

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // ========== QUERIES ==========

    @QueryMapping
    public List<CompteDTO> allComptes() {
        return comptesvc.getAllComptes();
    }

    @QueryMapping
    public CompteDTO compteById(@Argument Long id) {
        try {
            return comptesvc.getCompteById(id);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @QueryMapping
    public List<CompteDTO> comptesByType(@Argument TypeCompte type) {
        return comptesvc.getComptesByType(type);
    }

    @QueryMapping
    public List<CompteDTO> comptesBySolde(@Argument Double montant) {
        return comptesvc.getComptesBySoldeGreaterThan(montant);
    }

    @QueryMapping
    public CompteStatsDTO compteStats() {
        long totalComptes = comptesvc.getTotalComptes();
        double soldeMoyen = comptesvc.getSoldeMoyen();
        double soldeTotal = comptesvc.getSoldeTotal();
        
        List<CompteDTO> comptes = comptesvc.getAllComptes();
        long nombreCourant = comptes.stream()
                .filter(c -> c.getType() == TypeCompte.COURANT)
                .count();
        long nombreEpargne = comptes.stream()
                .filter(c -> c.getType() == TypeCompte.EPARGNE)
                .count();

        return new CompteStatsDTO(
                (int) totalComptes,
                soldeMoyen,
                soldeTotal,
                (int) nombreCourant,
                (int) nombreEpargne
        );
    }

    // ========== MUTATIONS ==========

    @MutationMapping
    public CompteDTO createCompte(@Argument CompteInputDTO input) {
        try {
            Date date = dateFormat.parse(input.getDateCreation());
            CompteRequestDTO requestDTO = new CompteRequestDTO(
                    input.getSolde(),
                    date,
                    input.getType()
            );
            return comptesvc.createCompte(requestDTO);
        } catch (ParseException e) {
            throw new RuntimeException("Format de date invalide. Utilisez yyyy-MM-dd");
        }
    }

    @MutationMapping
    public CompteDTO updateCompte(@Argument Long id, @Argument CompteUpdateInputDTO input) {
        try {
            CompteDTO existing = comptesvc.getCompteById(id);
            
            Double solde = input.getSolde() != null ? input.getSolde() : existing.getSolde();
            TypeCompte type = input.getType() != null ? input.getType() : existing.getType();
            Date date;
            
            if (input.getDateCreation() != null) {
                date = dateFormat.parse(input.getDateCreation());
            } else {
                date = existing.getDateCreation();
            }
            
            CompteRequestDTO requestDTO = new CompteRequestDTO(solde, date, type);
            return comptesvc.updateCompte(id, requestDTO);
        } catch (ParseException e) {
            throw new RuntimeException("Format de date invalide. Utilisez yyyy-MM-dd");
        }
    }

    @MutationMapping
    public Boolean deleteCompte(@Argument Long id) {
        try {
            comptesvc.deleteCompte(id);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    @MutationMapping
    public CompteDTO deposer(@Argument Long id, @Argument Double montant) {
        return comptesvc.deposer(id, montant);
    }

    @MutationMapping
    public CompteDTO retirer(@Argument Long id, @Argument Double montant) {
        return comptesvc.retirer(id, montant);
    }

    @MutationMapping
    public Boolean virement(@Argument VirementInputDTO input) {
        try {
            comptesvc.virement(
                    input.getIdSource(),
                    input.getIdDestination(),
                    input.getMontant()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ========== DTOs ==========

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompteInputDTO {
        private Double solde;
        private String dateCreation;
        private TypeCompte type;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompteUpdateInputDTO {
        private Double solde;
        private String dateCreation;
        private TypeCompte type;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VirementInputDTO {
        private Long idSource;
        private Long idDestination;
        private Double montant;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompteStatsDTO {
        private int totalComptes;
        private double soldeMoyen;
        private double soldeTotal;
        private int nombreCompteCourant;
        private int nombreCompteEpargne;
    }
}