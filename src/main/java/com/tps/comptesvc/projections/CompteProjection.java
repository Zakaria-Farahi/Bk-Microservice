package com.tps.comptesvc.projections;

import com.tps.comptesvc.entities.Compte;
import com.tps.comptesvc.entities.TypeCompte;
import org.springframework.data.rest.core.config.Projection;

import java.util.Date;

@Projection(name = "full", types = Compte.class)
public interface CompteProjection {
    Long getId();
    Double getSolde();
    Date getDateCreation();
    TypeCompte getType();
}