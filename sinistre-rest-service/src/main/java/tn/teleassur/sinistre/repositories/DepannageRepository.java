package tn.teleassur.sinistre.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.teleassur.sinistre.entities.Depannage;

public interface DepannageRepository extends JpaRepository<Depannage, Long> {
}
