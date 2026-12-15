package fr.jrlelo.bnaiss.web;


import fr.jrlelo.bnaiss.declarations.DeclarationDTO;
import fr.jrlelo.bnaiss.declarations.CreationDeclarationDTO;
import fr.jrlelo.bnaiss.declarations.DeclarationsService;
import fr.jrlelo.bnaiss.shared.StatutDTO;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/declarations")
@AllArgsConstructor
public class DeclarationController {
    private final DeclarationsService declarationsService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DeclarationDTO> createDeclaration(@RequestBody CreationDeclarationDTO declarationDTO) {
        DeclarationDTO savedDeclaration =
                declarationsService.createDeclaration(declarationDTO.versDeclaration());

        return ResponseEntity.status(HttpStatus.CREATED).body(savedDeclaration);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DeclarationDTO>> getDeclaration() {
        List<DeclarationDTO> declaration = declarationsService.getAllDeclarations();
        return ResponseEntity.ok(declaration);
    }

    @GetMapping("/{id}")
    public DeclarationDTO detail(@PathVariable int id) {
        return declarationsService.getDeclarationById(id);
    }

    @PatchMapping("/{id}/statut")
    public DeclarationDTO modifierStatut(@PathVariable int id, @RequestBody StatutDTO dto) {
        return declarationsService.modifierStatut(id, dto.valeur());
    }
}
