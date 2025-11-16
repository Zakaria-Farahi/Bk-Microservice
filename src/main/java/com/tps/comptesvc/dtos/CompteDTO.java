package com.tps.comptesvc.dtos;

import com.tps.comptesvc.entities.TypeCompte;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompteDTO {
    private Long id;
    private Double solde;
    private Date dateCreation;
    private TypeCompte type;
}