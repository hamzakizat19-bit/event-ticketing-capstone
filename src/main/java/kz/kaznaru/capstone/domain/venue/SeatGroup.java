package kz.kaznaru.capstone.domain.venue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Composite pattern: composite node (venue, sector or row).
 */
public class SeatGroup extends SeatComponent {

    private static final long serialVersionUID = 1L;

    private final GroupKind kind;
    private final List<SeatComponent> children = new ArrayList<>();

    public SeatGroup(String name, GroupKind kind) {
        super(name);
        if (kind == null) {
            throw new IllegalArgumentException("kind is required");
        }
        this.kind = kind;
    }

    public GroupKind getKind() {
        return kind;
    }

    /**
     * Adds a child and keeps the tree valid. Rejected:
     * <ul>
     *   <li>{@code null};</li>
     *   <li>a wrong level: a venue holds sectors, a sector holds rows, a row holds seats;</li>
     *   <li>a component that already has a parent (one seat in two rows would be counted twice);</li>
     *   <li>the group itself or one of its ancestors (a cycle, e.g. {@code venue.add(venue)});</li>
     *   <li>a seat id that already exists in the tree.</li>
     * </ul>
     *
     * @throws IllegalArgumentException if the child breaks one of these rules
     */
    public SeatGroup add(SeatComponent child) {
        if (child == null) {
            throw new IllegalArgumentException("child is required");
        }
        if (isSelfOrAncestor(child)) {
            throw new IllegalArgumentException("Cannot add " + describe(child) + " to " + describe(this)
                    + ": it would create a cycle");
        }
        if (child.getParent().isPresent()) {
            throw new IllegalArgumentException(describe(child) + " already belongs to "
                    + describe(child.getParent().get()));
        }
        if (!acceptsLevelOf(child)) {
            throw new IllegalArgumentException(kind + " cannot contain " + describe(child)
                    + "; expected " + expectedChild());
        }
        rejectDuplicateSeatIds(child);
        children.add(child);
        child.attachTo(this);
        return this;
    }

    private boolean isSelfOrAncestor(SeatComponent candidate) {
        for (SeatComponent node = this; node != null; node = node.getParent().orElse(null)) {
            if (node == candidate) {
                return true;
            }
        }
        return false;
    }

    private boolean acceptsLevelOf(SeatComponent child) {
        return switch (kind) {
            case VENUE -> child instanceof SeatGroup group && group.kind == GroupKind.SECTOR;
            case SECTOR -> child instanceof SeatGroup group && group.kind == GroupKind.ROW;
            case ROW -> child instanceof Seat;
        };
    }

    private String expectedChild() {
        return switch (kind) {
            case VENUE -> "a SECTOR";
            case SECTOR -> "a ROW";
            case ROW -> "a Seat";
        };
    }

    private void rejectDuplicateSeatIds(SeatComponent child) {
        Set<String> existing = new HashSet<>();
        root().allSeats().forEach(seat -> existing.add(seat.getId()));
        for (Seat seat : child.allSeats()) {
            if (!existing.add(seat.getId())) {
                throw new IllegalArgumentException("Seat " + seat.getId() + " already exists in this venue");
            }
        }
    }

    private static String describe(SeatComponent component) {
        if (component instanceof SeatGroup group) {
            return group.kind + " " + group.getName();
        }
        return "seat " + component.getName();
    }

    public List<SeatComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public int totalSeats() {
        return children.stream().mapToInt(SeatComponent::totalSeats).sum();
    }

    @Override
    public int availableSeats() {
        return children.stream().mapToInt(SeatComponent::availableSeats).sum();
    }

    @Override
    public List<Seat> allSeats() {
        List<Seat> seats = new ArrayList<>();
        children.forEach(child -> seats.addAll(child.allSeats()));
        return seats;
    }

    @Override
    public Optional<Seat> findSeat(String seatId) {
        for (SeatComponent child : children) {
            Optional<Seat> found = child.findSeat(seatId);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    @Override
    public void render(StringBuilder out, String indent) {
        if (kind == GroupKind.ROW) {
            out.append(indent).append(getName()).append(": ");
            children.forEach(child -> child.render(out, indent));
            out.append('\n');
            return;
        }
        out.append(indent).append(kind.label()).append(' ').append(getName())
                .append(" (").append(availableSeats()).append('/').append(totalSeats()).append(" бос)\n");
        children.forEach(child -> child.render(out, indent + "  "));
    }
}
