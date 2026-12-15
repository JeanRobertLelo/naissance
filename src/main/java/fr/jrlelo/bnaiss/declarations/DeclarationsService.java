package fr.jrlelo.bnaiss.declarations;

import fr.jrlelo.bnaiss.profiles.ProfileDTO;
import fr.jrlelo.bnaiss.profiles.ProfileRepository;
import fr.jrlelo.bnaiss.shared.Statut;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeclarationsService {
    private final DeclarationsRepository declarationsRepository;
    private final ProfileRepository profiles;
    private final DeclarationsMapper declarationsMapper;

    public Declaration chercher(int id) {
        return declarationsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Déclaration introuvable"));
    }

    public DeclarationDTO getDeclarationById(Integer id) {
        return declarationsMapper.entityToDTO(chercher(id));
    }

    @Transactional
    public DeclarationDTO createDeclaration(DeclarationDTO dto) {
        verifier(dto.getChild());
        verifier(dto.getFirstParent());
        if (dto.getSecondParent() != null) verifier(dto.getSecondParent());
        if (dto.getDateNaissance() == null || dto.getDateNaissance().isAfter(LocalDate.now())
                || invalide(dto.getHopital())) {
            throw new ResponseStatusException(BAD_REQUEST, "Date de naissance ou hôpital invalide");
        }
        Declaration d = declarationsMapper.dtoToEntity(dto);
        d.setChild(profiles.save(d.getChild()));
        d.setFather(profiles.save(d.getFather()));
        if (d.getMother() != null) d.setMother(profiles.save(d.getMother()));
        return declarationsMapper.entityToDTO(declarationsRepository.save(d));
    }

    private boolean invalide(String valeur) {
        return valeur == null || valeur.isBlank() || valeur.length() > 200;
    }

    private void verifier(ProfileDTO p) {
        if (p == null || invalide(p.getFirstName()) || invalide(p.getLastName())
                || (p.getEmail() != null && p.getEmail().length() > 200)
                || (p.getPhone() != null && p.getPhone().length() > 200)) {
            throw new ResponseStatusException(BAD_REQUEST, "Profil invalide");
        }
    }

    @Transactional
    public DeclarationDTO modifierStatut(int id, Statut statut) {
        Declaration d = chercher(id);
        d.setStatut(statut);
        return declarationsMapper.entityToDTO(d);
    }

    public List<DeclarationDTO> getAllDeclarations() {
        return declarationsRepository.findAll().stream().map(declarationsMapper::entityToDTO).toList();
    }
}
