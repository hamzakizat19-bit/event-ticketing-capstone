package kz.kaznaru.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import kz.kaznaru.capstone.domain.venue.SeatGroup;

/** The entry point builds a valid demo venue and prints it. */
class AppTest {

    @Test
    void demoVenueHasExpectedSeats() {
        SeatGroup venue = App.demoVenue();

        assertEquals(42, venue.totalSeats());
        assertEquals(40, venue.availableSeats());
    }

    @Test
    void reportShowsSeatMap() {
        String text = App.report(List.of());

        assertTrue(text.contains("Алаң Almaty Arena (40/42 бос)"), text);
        assertTrue(text.contains("1: oohooo"), text);      // VIP-1-3 held
        assertTrue(text.contains("2: ooooxooooo"), text);  // A-2-5 sold
        assertFalse(text.contains("Ескерту"), text);
    }

    @Test
    void reportWarnsThatFileStorageComesLater() {
        String text = App.report(List.of(App.FILE_STORAGE_ARG));

        assertTrue(text.contains("M4"), text);
    }
}
