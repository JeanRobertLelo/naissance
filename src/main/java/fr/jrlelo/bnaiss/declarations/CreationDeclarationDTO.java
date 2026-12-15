package fr.jrlelo.bnaiss.declarations;

import fr.jrlelo.bnaiss.profiles.ProfileDTO;
import java.time.LocalDate;

public record CreationDeclarationDTO(LocalDate dateNaissance, String hopital,
                                     Personne child, Personne firstParent, Personne secondParent) {
    public record Personne(String firstName, String lastName, String email, String phone) {}

    private static ProfileDTO profil(Personne p) {
        if (p == null) return null;
        return ProfileDTO.builder()
                .firstName(p.firstName()).lastName(p.lastName())
                .email(p.email()).phone(p.phone()).build();
    }

    public DeclarationDTO versDeclaration() {
        return DeclarationDTO.builder()
                .dateNaissance(dateNaissance).hopital(hopital)
                .child(profil(child)).firstParent(profil(firstParent))
                .secondParent(profil(secondParent)).build();
    }
}
