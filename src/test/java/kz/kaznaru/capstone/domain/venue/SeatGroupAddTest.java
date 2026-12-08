package kz.kaznaru.capstone.domain.venue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import kz.kaznaru.capstone.support.Fixtures;

/** {@link SeatGroup#add} keeps the seat map a valid tree: venue → sector → row → seat. */
class SeatGroupAddTest {

    private static SeatGroup row(String name) {
        return new SeatGroup(name, GroupKind.ROW);
    }

    @Test
    void rejectsNull() {
        SeatGroup row = row("1");

        assertThrows(IllegalArgumentException.class, () -> row.add(null));
        assertEquals(0, row.totalSeats());
    }

    @Test
    void rejectsGroupWithoutKind() {
        assertThrows(IllegalArgumentException.class, () -> new SeatGroup("X", null));
    }

    @Test
    void sameSeatCannotBeInTwoRows() {
        Seat seat = new Seat("A-1-1", SeatCategory.STANDARD);
        SeatGroup first = row("1");
        SeatGroup second = row("2");
        first.add(seat);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> second.add(seat));

        assertTrue(error.getMessage().contains("already belongs"), error.getMessage());
        assertEquals(0, second.totalSeats());
        assertSame(first, seat.getParent().orElseThrow());
    }

    @Test
    void sameSeatCannotBeAddedTwiceToOneRow() {
        Seat seat = new Seat("A-1-1", SeatCategory.STANDARD);
        SeatGroup row = row("1");
        row.add(seat);

        assertThrows(IllegalArgumentException.class, () -> row.add(seat));
        assertEquals(1, row.totalSeats());
    }

    @Test
    void sameRowCannotBeInTwoSectors() {
        SeatGroup row = row("1").add(new Seat("A-1-1", SeatCategory.STANDARD));
        new SeatGroup("A", GroupKind.SECTOR).add(row);

        assertThrows(IllegalArgumentException.class, () -> new SeatGroup("B", GroupKind.SECTOR).add(row));
    }

    @Test
    void venueCannotContainItself() {
        SeatGroup venue = Fixtures.smallVenue();

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> venue.add(venue));

        assertTrue(error.getMessage().contains("cycle"), error.getMessage());
        assertEquals(14, venue.totalSeats());
    }

    @Test
    void groupCannotContainItsAncestor() {
        SeatGroup venue = Fixtures.smallVenue();
        SeatGroup sectorA = (SeatGroup) venue.getChildren().get(0);
        SeatGroup rowA1 = (SeatGroup) sectorA.getChildren().get(0);

        assertThrows(IllegalArgumentException.class, () -> rowA1.add(venue));
        assertThrows(IllegalArgumentException.class, () -> rowA1.add(sectorA));
    }

    @Test
    void levelsMustFollowVenueSectorRowSeat() {
        SeatGroup venue = new SeatGroup("Hall", GroupKind.VENUE);
        SeatGroup sector = new SeatGroup("A", GroupKind.SECTOR);
        Seat seat = new Seat("A-1-1", SeatCategory.STANDARD);

        assertThrows(IllegalArgumentException.class, () -> venue.add(seat));
        assertThrows(IllegalArgumentException.class, () -> venue.add(row("1")));
        assertThrows(IllegalArgumentException.class, () -> sector.add(seat));
        assertThrows(IllegalArgumentException.class, () -> sector.add(new SeatGroup("B", GroupKind.SECTOR)));
        assertThrows(IllegalArgumentException.class, () -> row("1").add(row("2")));
    }

    @Test
    void seatIdMustBeUniqueInVenue() {
        SeatGroup venue = Fixtures.smallVenue();
        SeatGroup sectorA = (SeatGroup) venue.getChildren().get(0);
        SeatGroup copyOfRow = row("2").add(new Seat("A-1-1", SeatCategory.VIP));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> sectorA.add(copyOfRow));

        assertTrue(error.getMessage().contains("A-1-1"), error.getMessage());
        assertEquals(14, venue.totalSeats());
    }

    @Test
    void seatIdMustBeUniqueInsideOneRow() {
        SeatGroup row = row("1").add(new Seat("A-1-1", SeatCategory.STANDARD));

        assertThrows(IllegalArgumentException.class, () -> row.add(new Seat("A-1-1", SeatCategory.STANDARD)));
    }

    @Test
    void validAddLinksParent() {
        SeatGroup venue = Fixtures.smallVenue();
        Seat seat = venue.findSeat("B-2-5").orElseThrow();

        SeatGroup row = seat.getParent().orElseThrow();
        SeatGroup sector = row.getParent().orElseThrow();

        assertEquals("2", row.getName());
        assertEquals("B", sector.getName());
        assertSame(venue, sector.getParent().orElseThrow());
        assertTrue(venue.getParent().isEmpty());
    }
}
