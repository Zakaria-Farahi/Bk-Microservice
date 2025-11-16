package com.tps.comptesvc;

import com.tps.comptesvc.entities.Compte;
import com.tps.comptesvc.entities.TypeCompte;
import com.tps.comptesvc.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;

@SpringBootApplication
public class ComptesvcApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComptesvcApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CompteRepository compteRepository) {
        return args -> {
            // Créer et sauvegarder 3 comptes de test
            compteRepository.save(new Compte(null, Math.random() * 9000, new Date(), TypeCompte.COURANT));
            compteRepository.save(new Compte(null, Math.random() * 9000, new Date(), TypeCompte.EPARGNE));
            compteRepository.save(new Compte(null, Math.random() * 9000, new Date(), TypeCompte.COURANT));

            // Afficher tous les comptes
            System.out.println("========== Tous les comptes ==========");
            compteRepository.findAll().forEach(c -> {
                System.out.println("ID: " + c.getId() + 
                                 " | Solde: " + c.getSolde() + 
                                 " | Type: " + c.getType() + 
                                 " | Date: " + c.getDateCreation());
            });

            // Tester la recherche par type
            System.out.println("\n========== Comptes COURANT ==========");
            compteRepository.findByType(TypeCompte.COURANT).forEach(c -> {
                System.out.println("ID: " + c.getId() + 
                                 " | Solde: " + c.getSolde() + 
                                 " | Type: " + c.getType());
            });

            // Tester la recherche par solde
            System.out.println("\n========== Comptes avec solde > 5000 ==========");
            compteRepository.findBySoldeGreaterThan(5000.0).forEach(c -> {
                System.out.println("ID: " + c.getId() + 
                                 " | Solde: " + c.getSolde() + 
                                 " | Type: " + c.getType());
            });

            // Compter le nombre total de comptes
            System.out.println("\n========== Statistiques ==========");
            System.out.println("Nombre total de comptes: " + compteRepository.count());
        };
    }
}