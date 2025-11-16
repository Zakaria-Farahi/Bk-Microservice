package com.tps.comptesvc.mappers;

import com.tps.comptesvc.dtos.CompteDTO;
import com.tps.comptesvc.dtos.CompteRequestDTO;
import com.tps.comptesvc.entities.Compte;
import org.springframework.stereotype.Component;

@Component
public class CompteMapper {

    // Entité vers DTO
    public CompteDTO toDTO(Compte compte) {
        if (compte == null) {
            return null;
        }
        return new CompteDTO(
                compte.getId(),
                compte.getSolde(),
                compte.getDateCreation(),
                compte.getType()
        );
    }

    // DTO vers Entité
    public Compte toEntity(CompteDTO compteDTO) {
        if (compteDTO == null) {
            return null;
        }
        return new Compte(
                compteDTO.getId(),
                compteDTO.getSolde(),
                compteDTO.getDateCreation(),
                compteDTO.getType()
        );
    }

    // RequestDTO vers Entité (pour création)
    public Compte toEntity(CompteRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }
        return new Compte(
                null, // L'ID sera généré automatiquement
                requestDTO.getSolde(),
                requestDTO.getDateCreation(),
                requestDTO.getType()
        );
    }
}