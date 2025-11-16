package com.tps.comptesvc.projections;

import com.tps.comptesvc.entities.Compte;
import com.tps.comptesvc.entities.TypeCompte;
import org.springframework.data.rest.core.config.Projection;

@Projection(name = "minimal", types = Compte.class)
public interface CompteMinimalProjection {
    Long getId();
    Double getSolde();
    TypeCompte getType();
}