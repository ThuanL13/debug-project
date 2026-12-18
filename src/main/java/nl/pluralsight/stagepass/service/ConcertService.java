package nl.pluralsight.stagepass.service;

import nl.pluralsight.stagepass.model.Concert;
import nl.pluralsight.stagepass.repository.ConcertRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ConcertService {

    private final ConcertRepository concertRepository;

    public ConcertService(ConcertRepository concertRepository) {
        this.concertRepository = concertRepository;
    }

    public List<Concert> getAllConcerts() {
        return concertRepository.findAll();
    }

    public Optional<Concert> getConcertById(Long id) {
        return concertRepository.findById(id);
    }
    // FEAT-02
    // Retrieves all concerts associated with a specific artist
    public List<Concert> getConcertsByArtist(Long artistId) {
        // Calls the repository to find concerts matching the artist ID
        return concertRepository.findByArtistId(artistId);
    }
    // FEAT-03
    // Retrieves all upcoming concerts
    public List<Concert> getUpcomingConcerts() {

        // Gets today's date and retrieves concerts
        // scheduled after today in ascending order
        return concertRepository.findByDateAfterOrderByDateAsc(
                LocalDate.now()
        );
    }

    public Concert createConcert(Concert concert) {
        return concertRepository.save(concert);
    }

    public Optional<Concert> updateConcert(Long id, Concert updatedConcert) {
        return concertRepository.findById(id).map(existing -> {
            existing.setTitle(updatedConcert.getTitle());
            existing.setDate(updatedConcert.getDate());
            existing.setArtist(updatedConcert.getArtist());
            existing.setVenue(updatedConcert.getVenue());
            existing.setTotalSeats(updatedConcert.getTotalSeats());
            existing.setAvailableSeats(updatedConcert.getAvailableSeats());
            existing.setTicketPrice(updatedConcert.getTicketPrice());
            return concertRepository.save(existing);
        });
    }

    public boolean deleteConcert(Long id) {
        if (concertRepository.existsById(id)) {
            concertRepository.deleteById(id);
            return true;
        }
        return false;
    }


}
