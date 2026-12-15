package fr.jrlelo.bnaiss.demandes;

import fr.jrlelo.bnaiss.declarations.DeclarationDTO;
import fr.jrlelo.bnaiss.shared.Statut;
import java.time.LocalDateTime;

public record DemandeDTO(int id, LocalDateTime creation, Statut statut, DeclarationDTO declaration) {
    public record Creation(Integer declarationId) {}
}
