package nl.pluralsight.stagepass.repository;

import nl.pluralsight.stagepass.model.Concert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ConcertRepository extends JpaRepository<Concert, Long> {
    // FEAT-02
    // Finds all concerts belonging to a specific artist
    List<Concert> findByArtistId(Long artistId);

    // FEAT-03
    // Finds concerts after the specified date
    // and sorts them from earliest to latest
    List<Concert> findByDateAfterOrderByDateAsc(LocalDate date);
}

