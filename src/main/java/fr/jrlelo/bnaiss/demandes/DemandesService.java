package fr.jrlelo.bnaiss.demandes;

import fr.jrlelo.bnaiss.declarations.DeclarationsService;
import fr.jrlelo.bnaiss.shared.Statut;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DemandesService {
    private final DemandesRepository demandes;
    private final DemandesMapper mapper;
    private final DeclarationsService declarations;

    public List<DemandeDTO> lister() {
        return demandes.findAll().stream().map(mapper::entityToDTO).toList();
    }

    private Demande chercher(int id) {
        return demandes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Demande introuvable"));
    }

    public DemandeDTO detail(int id) {
        return mapper.entityToDTO(chercher(id));
    }

    @Transactional
    public DemandeDTO creer(Integer declarationId) {
        if (declarationId == null) throw new ResponseStatusException(BAD_REQUEST, "Déclaration requise");
        Demande d = new Demande();
        d.setDeclaration(declarations.chercher(declarationId));
        d.setCreation(LocalDateTime.now());
        d.setStatut(Statut.NOUVEAU);
        return mapper.entityToDTO(demandes.save(d));
    }

    @Transactional
    public DemandeDTO modifierStatut(int id, Statut statut) {
        Demande d = chercher(id);
        d.setStatut(statut);
        return mapper.entityToDTO(d);
    }
}
