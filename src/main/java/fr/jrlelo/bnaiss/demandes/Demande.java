package fr.jrlelo.bnaiss.demandes;

import fr.jrlelo.bnaiss.declarations.Declaration;
import fr.jrlelo.bnaiss.shared.Statut;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "demandes")
@Getter
@Setter
public class Demande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "declaration_id")
    private Declaration declaration;
    private LocalDateTime creation;
    @Enumerated(EnumType.STRING)
    private Statut statut;
}
