package fr.jrlelo.bnaiss.demandes;

import fr.jrlelo.bnaiss.declarations.DeclarationsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DemandesMapper {
    private final DeclarationsMapper declarationsMapper;

    public DemandeDTO entityToDTO(Demande d) {
        return new DemandeDTO(d.getId(), d.getCreation(), d.getStatut(),
                declarationsMapper.entityToDTO(d.getDeclaration()));
    }
}
