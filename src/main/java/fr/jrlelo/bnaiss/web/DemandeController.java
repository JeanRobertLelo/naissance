package fr.jrlelo.bnaiss.web;

import fr.jrlelo.bnaiss.demandes.DemandeDTO;
import fr.jrlelo.bnaiss.demandes.DemandesService;
import fr.jrlelo.bnaiss.shared.StatutDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/demandes")
public class DemandeController {
    private final DemandesService service;

    @GetMapping
    public List<DemandeDTO> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public DemandeDTO detail(@PathVariable int id) {
        return service.detail(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeDTO creer(@RequestBody DemandeDTO.Creation dto) {
        return service.creer(dto.declarationId());
    }

    @PatchMapping("/{id}/statut")
    public DemandeDTO modifierStatut(@PathVariable int id, @RequestBody StatutDTO dto) {
        return service.modifierStatut(id, dto.valeur());
    }
}
