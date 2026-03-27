package util;

import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
// *** IMPORT UNIQUE, iText 7 ***
import com.itextpdf.layout.properties.TextAlignment;

import dao.LieuDAO;
import model.Affectation;
import model.Employe;
import model.Lieu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class PdfGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger(PdfGenerator.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final LieuDAO lieuDAO = new LieuDAO();

    private PdfGenerator() { }

    public static void generateArreteAffectation(Employe emp,
                                                 Affectation aff,
                                                 String outputPath) throws Exception {

        validateInputs(emp, aff, outputPath);
        prepareOutputDirectory(outputPath);

        try (PdfWriter w = new PdfWriter(outputPath);
             PdfDocument pdf = new PdfDocument(w);
             Document doc = new Document(pdf)) {

            doc.setMargins(40, 40, 40, 40);

            // Polices
            PdfFont font, bold;
            try {
                font  = PdfFontFactory.createFont("Helvetica");
                bold  = PdfFontFactory.createFont("Helvetica-Bold");
            } catch (IOException e) {
                font  = PdfFontFactory.createFont("Times-Roman");
                bold  = PdfFontFactory.createFont("Times-Bold");
            }

            // Titre
            doc.add(new Paragraph("Arreté d'Affectation")
                    .setFont(bold).setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20));

            // Num�ro & date
            doc.add(new Paragraph("Arreté  N°" + aff.getNumAffect() +
                                  " du " + aff.getDateAffect().format(DATE_FMT))
                    .setFont(font).setFontSize(12)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginBottom(10));

            // Contenu principal
            String ancien = resolveLieuDesign(aff.getAncienLieu(), "aucun (premiere affectation)");
            String nouveau = resolveLieuDesign(aff.getNouveauLieu(), aff.getNouveauLieu());

            String civilite = emp.getCivilite() == null || emp.getCivilite().isBlank()
                              ? "" : emp.getCivilite() + " ";
            String poste = emp.getPoste() == null || emp.getPoste().isBlank()
                           ? "non sp�cifi�" : emp.getPoste();

            String texte = String.format(
                    "%s%s %s, qui occupe le poste de %s � %s, est affect� � %s pour "
                  + "compter de la date de prise de service %s.",
                    civilite, emp.getNom(), emp.getPrenom(), poste,
                    ancien, nouveau, aff.getDatePriseService().format(DATE_FMT));

            Paragraph p = new Paragraph(texte)
                    .setFont(font).setFontSize(12)
                    .setTextAlignment(TextAlignment.JUSTIFIED);

            // nom + pr�nom en gras
            p.add(new Text(emp.getNom() + " " + emp.getPrenom()).setFont(bold));

            doc.add(p.setMarginBottom(10));

            // Clause finale
            doc.add(new Paragraph(
                    "Le présent communiqué sera enregistré et communiqué partout ou besoin sera.")
                    .setFont(font).setFontSize(12)
                    .setTextAlignment(TextAlignment.LEFT));
        }
    }

    // -------- utilitaires priv�s --------

    private static void validateInputs(Employe e, Affectation a, String path) {
        if (e == null || a == null || path == null || path.isBlank())
            throw new IllegalArgumentException("Param�tres manquants");

        if (e.getNom() == null || e.getNom().isBlank() ||
            e.getPrenom() == null || e.getPrenom().isBlank())
            throw new IllegalArgumentException("Nom / Pr�nom requis");

        if (a.getNumAffect() == null || a.getNumAffect().isBlank() ||
            a.getNouveauLieu() == null || a.getNouveauLieu().isBlank())
            throw new IllegalArgumentException("Id affectation / nouveau lieu requis");

        if (a.getDateAffect() == null || a.getDatePriseService() == null)
            throw new IllegalArgumentException("Dates requises");
    }

    private static void prepareOutputDirectory(String path) throws IOException {
        File file = new File(path);
        File dir  = file.getParentFile();
        if (dir != null) {
            if (!dir.exists() && !dir.mkdirs())
                throw new IOException("Impossible de cr�er " + dir.getAbsolutePath());
            if (!dir.canWrite())
                throw new IOException("Non inscriptible�: " + dir.getAbsolutePath());
        }
    }

    private static String resolveLieuDesign(String code, String fallback) {
        if (code == null || code.isBlank()) return fallback;
        try {
            Lieu l = lieuDAO.findById(code);
            if (l != null)
                return (l.getDesign() == null ? "" : l.getDesign()) +
                       (l.getProvince() == null ? "" : ", " + l.getProvince());
        } catch (SQLException ex) {
            LOGGER.error("Erreur lieu {}�: {}", code, ex.getMessage());
        }
        return fallback;
    }
}
