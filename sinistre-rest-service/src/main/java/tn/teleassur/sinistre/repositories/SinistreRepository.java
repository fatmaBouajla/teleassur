package tn.teleassur.sinistre.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.teleassur.sinistre.entities.Sinistre;

public interface SinistreRepository extends JpaRepository<Sinistre, Long> {
}
