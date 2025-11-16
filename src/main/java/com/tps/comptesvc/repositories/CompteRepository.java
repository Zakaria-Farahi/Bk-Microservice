package com.tps.comptesvc.repositories;

import com.tps.comptesvc.entities.Compte;
import com.tps.comptesvc.entities.TypeCompte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;

@RepositoryRestResource(path = "comptes")
public interface CompteRepository extends JpaRepository<Compte, Long> {
    
    // Recherche par type
    @RestResource(path = "byType")
    List<Compte> findByType(@Param("type") TypeCompte type);
    
    // Recherche par solde supérieur
    @RestResource(path = "bySoldeGreaterThan")
    List<Compte> findBySoldeGreaterThan(@Param("solde") Double solde);
}