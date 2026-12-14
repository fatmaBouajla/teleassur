package tn.teleassur.dashboard.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.teleassur.dashboard.entities.FicheAccident;

import java.util.List;

public interface FicheAccidentRepository extends JpaRepository<FicheAccident, Long> {

    // Filtres optionnels : un parametre null n'est pas pris en compte ; plus recentes en premier
    @Query("select f from FicheAccident f " +
           "where (:gravite is null or f.gravite = :gravite) " +
           "and (:couvert is null or f.couvert = :couvert) " +
           "order by f.id desc")
    List<FicheAccident> rechercher(@Param("gravite") String gravite, @Param("couvert") Boolean couvert);
}
