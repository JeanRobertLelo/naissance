package fr.jrlelo.bnaiss.shared;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record StatutDTO(String statut) {
    public Statut valeur() {
        for (Statut candidat : Statut.values()) {
            if (candidat.name().equals(statut)) return candidat;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide");
    }
}
