package fr.jrlelo.bnaiss.declarations;

import fr.jrlelo.bnaiss.profiles.ProfileDTO;
import lombok.*;

import fr.jrlelo.bnaiss.shared.Statut;
import java.time.LocalDateTime;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DeclarationDTO {
    private int id;
    private LocalDateTime creation;
    private LocalDate dateNaissance;
    private String hopital;
    private Statut statut;
    private ProfileDTO firstParent;
    private ProfileDTO secondParent;
    private ProfileDTO child;
}
