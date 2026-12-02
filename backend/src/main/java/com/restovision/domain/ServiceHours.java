package com.restovision.domain;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Heures de service d'un restaurant, écrites « 11:30-14:30,19:00-22:30 ». Elles servent à ne prévenir le
 * fondateur d'un boîtier hors ligne que quand la salle tourne. Une plage peut passer minuit (« 19:00-01:00 »).
 */
public record ServiceHours(List<Range> ranges) {
    /** Les services d'un restaurant classique, d'après le planning d'astreinte (founder/ops.md). */
    public static final String DEFAULT = "11:30-14:30,19:00-22:30";

    public record Range(LocalTime start, LocalTime end) {
        boolean contains(LocalTime time) {
            return start.isBefore(end)
                    ? !time.isBefore(start) && time.isBefore(end)
                    : !time.isBefore(start) || time.isBefore(end);   // plage qui passe minuit
        }
    }

    /** Lit « 11:30-14:30,19:00-22:30 ». IllegalArgumentException avec un message lisible si le texte est faux. */
    public static ServiceHours parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Indiquez au moins une plage, par exemple 11:30-14:30.");
        }
        List<Range> ranges = new ArrayList<>();
        for (String part : text.split("[,;]")) {
            String[] bounds = part.strip().split("-");
            if (bounds.length != 2) {
                throw new IllegalArgumentException("« " + part.strip() + " » n'est pas une plage comme 11:30-14:30.");
            }
            try {
                LocalTime start = LocalTime.parse(pad(bounds[0].strip()));
                LocalTime end = LocalTime.parse(pad(bounds[1].strip()));
                if (start.equals(end)) {
                    throw new IllegalArgumentException("La plage « " + part.strip() + " » est vide.");
                }
                ranges.add(new Range(start, end));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("« " + part.strip() + " » n'est pas une plage comme 11:30-14:30.");
            }
        }
        return new ServiceHours(List.copyOf(ranges));
    }

    /** « 9:00 » devient « 09:00 ». */
    private static String pad(String time) {
        return time.length() == 4 && time.charAt(1) == ':' ? "0" + time : time;
    }

    public boolean contains(LocalTime time) {
        return ranges.stream().anyMatch(range -> range.contains(time));
    }

    /** Forme normalisée : « 11:30-14:30,19:00-22:30 ». */
    public String text() {
        return String.join(",", ranges.stream().map(r -> r.start() + "-" + r.end()).toList());
    }
}
