package kz.kaznaru.capstone;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import kz.kaznaru.capstone.domain.venue.GroupKind;
import kz.kaznaru.capstone.domain.venue.Seat;
import kz.kaznaru.capstone.domain.venue.SeatCategory;
import kz.kaznaru.capstone.domain.venue.SeatGroup;

/**
 * Composition root: the only place where concrete classes are chosen and wired.
 * <p>
 * M2 state: prints the demo seat map (Composite). The console menu with events,
 * bookings and tickets is added in #21, file storage in #30.
 * <p>
 * Start: {@code mvn -q compile exec:java} or F5 in VS Code.
 */
public final class App {

    static final String FILE_STORAGE_ARG = "--storage=file";

    private App() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        out.print(report(List.of(args)));
    }

    /** The text the program prints; separated from {@code main} so tests can check it. */
    static String report(List<String> args) {
        StringBuilder text = new StringBuilder();
        text.append("Іс-шараларға билет сату жүйесі (M2: орындар картасы)\n");
        if (args.contains(FILE_STORAGE_ARG)) {
            text.append("Ескерту: файлда сақтау M4 кезеңінде қосылады (#30), қазір деректер жадта.\n");
        }
        text.append('\n');
        demoVenue().render(text, "");
        text.append("\nБелгілер: o бос, h ұсталған, x сатылған\n");
        return text.toString();
    }

    /** Demo venue: VIP sector 2 x 6 seats, sector A 3 x 10 seats; a few seats are already taken. */
    static SeatGroup demoVenue() {
        SeatGroup venue = new SeatGroup("Almaty Arena", GroupKind.VENUE);
        venue.add(sector("VIP", SeatCategory.VIP, 2, 6));
        venue.add(sector("A", SeatCategory.STANDARD, 3, 10));

        venue.findSeat("VIP-1-3").orElseThrow().hold();
        Seat sold = venue.findSeat("A-2-5").orElseThrow();
        sold.hold();
        sold.sell();
        return venue;
    }

    private static SeatGroup sector(String name, SeatCategory category, int rows, int seatsPerRow) {
        SeatGroup sector = new SeatGroup(name, GroupKind.SECTOR);
        for (int r = 1; r <= rows; r++) {
            SeatGroup row = new SeatGroup(String.valueOf(r), GroupKind.ROW);
            for (int s = 1; s <= seatsPerRow; s++) {
                row.add(new Seat(name + "-" + r + "-" + s, category));
            }
            sector.add(row);
        }
        return sector;
    }
}
