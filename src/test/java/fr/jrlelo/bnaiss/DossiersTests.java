package fr.jrlelo.bnaiss;

import fr.jrlelo.bnaiss.declarations.*;
import fr.jrlelo.bnaiss.demandes.*;
import fr.jrlelo.bnaiss.profiles.ProfileDTO;
import fr.jrlelo.bnaiss.shared.Statut;
import fr.jrlelo.bnaiss.shared.StatutDTO;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class DossiersTests {
    @Autowired DeclarationsService declarations;
    @Autowired DemandesService demandes;
    @Autowired EntityManager entityManager;

    @Autowired tools.jackson.databind.ObjectMapper json;

    @Test
    void creationDepuisFormulaireSansChampsServeur() throws Exception {
        var requete = json.readValue("""
                {"dateNaissance":"2020-01-02","hopital":"Centre",
                 "child":{"firstName":"Camille","lastName":"Test"},
                 "firstParent":{"firstName":"Alex","lastName":"Test"},"secondParent":null}
                """, CreationDeclarationDTO.class);
        var resultat = declarations.createDeclaration(requete.versDeclaration());
        assertTrue(resultat.getId() > 0);
        assertFalse(resultat.getChild().isActive());
        assertNull(resultat.getSecondParent());
        assertEquals(Statut.NOUVEAU, resultat.getStatut());
    }

    @Test
    void statutsIndependantsEtParentFacultatif() {
        var enfant = ProfileDTO.builder().firstName("Camille").lastName("Test").build();
        var parent = ProfileDTO.builder().firstName("Alex").lastName("Test").build();
        var declaration = declarations.createDeclaration(DeclarationDTO.builder()
                .child(enfant).firstParent(parent).hopital("Centre").dateNaissance(LocalDate.now()).build());
        var demande = demandes.creer(declaration.getId());
        assertEquals(Statut.NOUVEAU, demande.statut());
        declarations.modifierStatut(declaration.getId(), Statut.VALIDE);
        demandes.modifierStatut(demande.id(), Statut.EN_COURS);
        entityManager.flush();
        entityManager.clear();
        var resultat = demandes.detail(demande.id());
        assertEquals(Statut.EN_COURS, resultat.statut());
        assertEquals(Statut.VALIDE, resultat.declaration().getStatut());
        assertNull(resultat.declaration().getSecondParent());
        assertEquals("Centre", resultat.declaration().getHopital());
    }

    @Test
    void statutInconnuRefuse() {
        assertThrows(ResponseStatusException.class, () -> new StatutDTO("INCONNU").valeur());
    }
}
