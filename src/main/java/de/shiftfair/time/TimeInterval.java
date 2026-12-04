package de.shiftfair.time;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneRules;
import java.util.List;

public record TimeInterval(Instant start, Instant end) {

    /** Wie eine doppelte Ortszeit aufgeloest wird. Lücken werden immer abgelehnt. */
    public enum AmbiguousResolution {
        REJECT,
        EARLIER,
        LATER
    }

    public static TimeInterval of(LocalDateTime start,
                                  LocalDateTime end,
                                  ZoneId zone,
                                  AmbiguousResolution resolution) {
        if (start == null || end == null || zone == null || resolution == null) {
            throw new IllegalArgumentException("start, end, zone and resolution must not be null");
        }
        Instant startInstant = resolve(start, zone, resolution, "start");
        Instant endInstant = resolve(end, zone, resolution, "end");
        return new TimeInterval(startInstant, endInstant);
    }

    private static Instant resolve(LocalDateTime local,
                                   ZoneId zone,
                                   AmbiguousResolution resolution,
                                   String label) {
        ZoneRules rules = zone.getRules();
        List<ZoneOffset> offsets = rules.getValidOffsets(local);
        if (offsets.isEmpty()) {
            throw new IllegalArgumentException(label + " liegt in einer Sommerzeitlücke: " + local);
        }
        if (offsets.size() == 1) {
            return local.toInstant(offsets.get(0));
        }
        if (resolution == AmbiguousResolution.REJECT) {
            throw new IllegalArgumentException(label + " ist eine doppelte Ortszeit: " + local);
        }
        int index = resolution == AmbiguousResolution.EARLIER ? 0 : offsets.size() - 1;
        return local.toInstant(offsets.get(index));
    }

    public TimeInterval {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end intervals cannot be null.");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("End must be strictly after start.");
        }
    }

    public boolean overlaps(TimeInterval other) {
        if (other == null) {
            throw new IllegalArgumentException("Other TimeInterval cannot be null.");
        }

        return this.start.isBefore(other.end) && other.start.isBefore(this.end);
    }

    public Duration getDuration() {
        return Duration.between(start, end);
    }

    public boolean contains(Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("Instant cannot be null.");
        }

        return !instant.isBefore(start) && instant.isBefore(end);
    }

    /** Ob ein anderes Intervall vollständig in diesem liegt — inklusive der Grenzen. */
    public boolean contains(TimeInterval other) {
        if (other == null) {
            throw new IllegalArgumentException("TimeInterval cannot be null.");
        }

        return !other.start.isBefore(start) && !other.end.isAfter(end);
    }

}
