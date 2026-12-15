package fr.jrlelo.bnaiss.declarations;

import fr.jrlelo.bnaiss.profiles.ProfilesMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import fr.jrlelo.bnaiss.shared.Statut;
import fr.jrlelo.bnaiss.profiles.Profile;
import java.time.LocalDateTime;

@AllArgsConstructor
@Component
public class DeclarationsMapper {
    private final ProfilesMapper profilesMapper;

    public Declaration dtoToEntity(DeclarationDTO dto) {
        Declaration entity = new Declaration();
        entity.setChild(personne(dto.getChild()));
        entity.setFather(personne(dto.getFirstParent()));
        entity.setMother(personne(dto.getSecondParent()));
        entity.setDateNaissance(dto.getDateNaissance());
        entity.setHopital(dto.getHopital() == null ? null : dto.getHopital().trim());
        entity.setStatut(Statut.NOUVEAU);
        entity.setCreation(LocalDateTime.now());
        return entity;
    }

    private Profile personne(fr.jrlelo.bnaiss.profiles.ProfileDTO dto) {
        if (dto == null) return null;
        Profile profil = profilesMapper.dtoToEntity(dto);
        profil.setActive(false);
        profil.setPassword(null);
        return profil;
    }

    public DeclarationDTO entityToDTO(Declaration declaration) {
        return DeclarationDTO
                .builder()
                .id(declaration.getId())
                .creation(declaration.getCreation())
                .statut(declaration.getStatut())
                .dateNaissance(declaration.getDateNaissance())
                .hopital(declaration.getHopital())
                .firstParent(profilesMapper.entityToDto(declaration.getFather()))
                .secondParent(profilesMapper.entityToDto(declaration.getMother()))
                .child(profilesMapper.entityToDto(declaration.getChild()))
                .build();
    }
}
