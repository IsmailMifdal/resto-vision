package com.restovision.pilot;

import com.restovision.api.Dtos.PilotPeriodDto;
import com.restovision.api.Dtos.PilotReportDto;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/** Le bilan du pilote sur une page A4, à remettre au client au jour 60. Aucun nom de salarié, aucune image. */
public final class PilotReportPdf {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH);
    private static final float MARGIN = 56;
    private static final float[] COLUMNS = {MARGIN, 270, 370, 470};

    private PilotReportPdf() {}

    /** Une ligne du tableau : le libellé et comment lire la valeur d'une période. */
    private record Row(String label, Function<PilotPeriodDto, String> value, Function<PilotReportDto, String> change) {}

    public static byte[] render(PilotReportDto report, ZoneId timezone) {
        PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        List<Row> rows = List.of(
                new Row("Attente moyenne « client non servi »", p -> duration(p.averageWaitSeconds()),
                        r -> signed(r.waitChange())),
                new Row("Attente médiane", p -> duration(p.medianWaitSeconds()), r -> ""),
                new Row("Attentes au-delà de " + duration(report.thresholdSeconds()),
                        p -> p.waitsOverThreshold() + " sur " + p.waits(), r -> ""),
                new Row("Délai moyen pour débarrasser", p -> duration(p.averageToClearSeconds()), r -> ""),
                new Row("Tables tournées par service",
                        p -> p.seatingsPerService() == null ? "-" : decimal(p.seatingsPerService()), r -> ""),
                new Row("Taux de fausses alertes", p -> p.falseAlarmRate() == null ? "sans alerte"
                        : percent(p.falseAlarmRate()) + " (" + p.falseAlarms() + " / " + p.alerts() + ")", r -> ""));

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            float top = page.getMediaBox().getHeight() - MARGIN;
            try (PDPageContentStream text = new PDPageContentStream(document, page)) {
                write(text, bold, 20, MARGIN, top, "Bilan du pilote « Zéro table oubliée »");
                write(text, regular, 12, MARGIN, top - 24, report.restaurantName());
                write(text, regular, 10, MARGIN, top - 50, "Avant : " + span(report.before(), timezone)
                        + ", mesure sans alertes.");
                write(text, regular, 10, MARGIN, top - 64, "Après : " + span(report.after(), timezone)
                        + ", alertes actives.");

                float y = top - 104;
                write(text, bold, 10, COLUMNS[0], y, "Indicateur");
                write(text, bold, 10, COLUMNS[1], y, "Avant");
                write(text, bold, 10, COLUMNS[2], y, "Après");
                write(text, bold, 10, COLUMNS[3], y, "Évolution");
                rule(text, y - 8, page);
                for (Row row : rows) {
                    y -= 30;
                    write(text, regular, 10, COLUMNS[0], y, row.label());
                    write(text, regular, 10, COLUMNS[1], y, report.before() == null ? "-" : row.value().apply(report.before()));
                    write(text, regular, 10, COLUMNS[2], y, report.after() == null ? "-" : row.value().apply(report.after()));
                    write(text, bold, 10, COLUMNS[3], y, row.change().apply(report));
                    rule(text, y - 10, page);
                }

                y -= 44;
                write(text, bold, 11, MARGIN, y, headline(report));
                y -= 34;
                for (String line : List.of(
                        "Comment lire ce bilan",
                        "Les chiffres sont mesurés par le boîtier RestoVision, sur place. Une attente « client non servi »",
                        "va de l'arrivée des clients à la table jusqu'au premier plat posé. Une fausse alerte est une alerte",
                        "que l'équipe a signalée comme fausse depuis l'écran de la salle.",
                        "Aucune image ne sort du boîtier. Les chiffres sont par table et par service, jamais par salarié.")) {
                    write(text, line.startsWith("Comment") ? bold : regular, 9, MARGIN, y, line);
                    y -= 14;
                }
                write(text, regular, 8, MARGIN, MARGIN, "RestoVision · bilan établi le "
                        + DAY.format(report.generatedAt().atZone(timezone)));
            }
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** La phrase de conclusion du bilan. */
    static String headline(PilotReportDto report) {
        if (report.before() == null) {
            return "La mesure de l'attente n'a pas encore commencé.";
        }
        if (report.after() == null || report.waitChange() == null) {
            return "La mesure de l'attente est en cours : la comparaison viendra avec les alertes actives.";
        }
        double change = report.waitChange();
        if (change < 0) {
            return "L'attente moyenne a baissé de " + percent(-change) + " depuis l'activation des alertes.";
        }
        return change == 0 ? "L'attente moyenne n'a pas changé depuis l'activation des alertes."
                : "L'attente moyenne a augmenté de " + percent(change) + " depuis l'activation des alertes.";
    }

    static String span(PilotPeriodDto period, ZoneId timezone) {
        if (period == null) {
            return "pas encore commencé";
        }
        // Une période qui s'arrête à minuit pile finit la veille : « du 18 au 24 novembre » pour 7 jours.
        return "du " + DAY.format(period.from().atZone(timezone)) + " au "
                + DAY.format(period.to().minusSeconds(1).atZone(timezone))
                + " (" + decimal(period.days()) + (period.days() < 2 ? " jour)" : " jours)");
    }

    /** « 45 s », « 5 min », « 7 min 11 s ». */
    static String duration(Integer seconds) {
        if (seconds == null) {
            return "-";
        }
        if (seconds < 60) {
            return seconds + " s";
        }
        return seconds / 60 + " min" + (seconds % 60 == 0 ? "" : String.format(" %02d s", seconds % 60));
    }

    /** « 10 % » : arrondi à l'unité, toujours de la même façon (le signe à part). */
    static String percent(Double share) {
        if (share == null) {
            return "";
        }
        return Math.round(Math.abs(share) * 100) + " %";
    }

    /** « -22 % » ou « +5 % ». */
    static String signed(Double change) {
        if (change == null) {
            return "";
        }
        return (change < 0 ? "-" : change > 0 ? "+" : "") + percent(change);
    }

    static String decimal(double value) {
        return String.format(Locale.FRENCH, value == Math.rint(value) ? "%.0f" : "%.1f", value);
    }

    private static void rule(PDPageContentStream content, float y, PDPage page) throws IOException {
        content.setLineWidth(0.5f);
        content.moveTo(MARGIN, y);
        content.lineTo(page.getMediaBox().getWidth() - MARGIN, y);
        content.stroke();
    }

    private static void write(PDPageContentStream content, PDType1Font font, float size, float x, float y, String text)
            throws IOException {
        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset(x, y);
        content.showText(encodable(font, text));
        content.endText();
    }

    /** Les polices standard du PDF ne connaissent que l'alphabet latin courant : le reste est remplacé. */
    static String encodable(PDType1Font font, String text) {
        StringBuilder out = new StringBuilder();
        for (char c : text.replace('−', '-').replace(' ', ' ').replace(' ', ' ').toCharArray()) {
            try {
                font.encode(String.valueOf(c));
                out.append(c);
            } catch (IOException | IllegalArgumentException e) {
                out.append('?');
            }
        }
        return out.toString();
    }
}
