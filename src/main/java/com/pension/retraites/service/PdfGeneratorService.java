package com.pension.retraites.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pension.retraites.model.PayerDetail;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.TextStyle;
import java.util.Locale;

@Service
public class PdfGeneratorService {

    public byte[] generateReceiptPdf(PayerDetail payerDetail) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Fontes
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.BLACK);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY);
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.GRAY);

            // Titre principal
            Paragraph header = new Paragraph("REÇU DE PAIEMENT DE PENSION", titleFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(20);
            document.add(header);

            // Formater le mois et l'année
            String mois = payerDetail.getDatePaiement() != null ?
                    payerDetail.getDatePaiement().getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH) : "—";
            // Capitaliser la première lettre du mois
            if (mois.length() > 0) {
                mois = mois.substring(0, 1).toUpperCase() + mois.substring(1);
            }
            String annee = payerDetail.getDatePaiement() != null ?
                    String.valueOf(payerDetail.getDatePaiement().getYear()) : "—";

            // Formater le montant (ex: 500.000 Ar)
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRENCH);
            symbols.setGroupingSeparator('.');
            DecimalFormat formatter = new DecimalFormat("#,###", symbols);
            String montantFormatted = (payerDetail.getMontant() != null ? formatter.format(payerDetail.getMontant()) : "0") + " Ar";

            // Table de présentation du reçu
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{35f, 65f});

            // En-tête de table
            PdfPCell cellHeader = new PdfPCell(new Phrase("INFORMATION PENSIONNAIRE", headerFont));
            cellHeader.setColspan(2);
            cellHeader.setBackgroundColor(new Color(41, 128, 185)); // Bleu élégant
            cellHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellHeader.setPadding(8);
            table.addCell(cellHeader);

            // Remplir les données du reçu
            addTableRow(table, "IM :", payerDetail.getIm() != null ? payerDetail.getIm() : "", labelFont, valueFont);
            addTableRow(table, "Nom :", payerDetail.getNom() != null ? payerDetail.getNom() : "", labelFont, valueFont);
            addTableRow(table, "Prénoms :", payerDetail.getPrenoms() != null ? payerDetail.getPrenoms() : "", labelFont, valueFont);
            addTableRow(table, "Mois :", mois, labelFont, valueFont);
            addTableRow(table, "Année :", annee, labelFont, valueFont);
            addTableRow(table, "Montant :", montantFormatted, labelFont, valueFont);

            document.add(table);

            // Pied de page / Signature
            Paragraph signatureSpace = new Paragraph("\n\nFait le : " +
                    (payerDetail.getDatePaiement() != null ? payerDetail.getDatePaiement() : "") +
                    "\n\n\nSignature & Cachet de l'Ordonnateur", labelFont);
            signatureSpace.setAlignment(Element.ALIGN_RIGHT);
            document.add(signatureSpace);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    private void addTableRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, labelFont));
        cellLabel.setPadding(8);
        cellLabel.setBackgroundColor(new Color(245, 247, 250));

        PdfPCell cellValue = new PdfPCell(new Phrase(value, valueFont));
        cellValue.setPadding(8);

        table.addCell(cellLabel);
        table.addCell(cellValue);
    }
}
