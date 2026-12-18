package nl.pluralsight.stagepass.service;

import nl.pluralsight.stagepass.exception.InsufficientSeatsException;
import nl.pluralsight.stagepass.model.Booking;
import nl.pluralsight.stagepass.model.Concert;
import nl.pluralsight.stagepass.repository.BookingRepository;
import nl.pluralsight.stagepass.repository.ConcertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ConcertRepository concertRepository;

    public BookingService(BookingRepository bookingRepository, ConcertRepository concertRepository) {
        this.bookingRepository = bookingRepository;
        this.concertRepository = concertRepository;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getBookingsByConcert(Long concertId) {
        // Searches the database for bookings matching the concert ID
        return bookingRepository.findByConcertId(concertId);
    }

    @Transactional
    public Booking createBooking(Booking booking) {
        Concert concert = concertRepository.findById(booking.getConcert().getId())
                .orElseThrow(() -> new RuntimeException("Concert not found"));
        // Bug-02
        // Gets the current number of available seats
        int availableSeats = concert.getAvailableSeats();

        // Gets the number of tickets the customer wants to purchase
        int ticketsRequested = booking.getNumberOfTickets();

        // FEAT-01: Prevents customers from overbooking a concert
        if (ticketsRequested > availableSeats) {

            // Stops the booking and sends a custom error message
            throw new InsufficientSeatsException(
                    "Not enough seats. You requested " + ticketsRequested
                            + " and we have " + availableSeats + " available."
            );
        }

        // Subtracts the purchased tickets from the available seats
        concert.setAvailableSeats(availableSeats - ticketsRequested);

        // Gets the price of a single ticket
        BigDecimal ticketPrice = concert.getTicketPrice();

        // Converts the number of tickets from int to BigDecimal
        BigDecimal quantity = BigDecimal.valueOf(ticketsRequested);

        // Multiplies the ticket price by the quantity
        BigDecimal totalPrice = ticketPrice.multiply(quantity);

        // Updates the booking with the calculated total price
        booking.setTotalPrice(totalPrice);

        // Set booking date and concert reference
        booking.setBookingDate(LocalDate.now());
        booking.setConcert(concert);

        return bookingRepository.save(booking);
    }

    public boolean cancelBooking(Long id) {
        if (bookingRepository.existsById(id)) {
            bookingRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
