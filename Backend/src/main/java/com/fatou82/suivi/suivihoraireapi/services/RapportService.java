package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.Pointage;
import com.fatou82.suivi.suivihoraireapi.repositories.AlerteRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.EmployeRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.PointageRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.RegleConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.awt.Color;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Service
@RequiredArgsConstructor
public class RapportService {

    private final EmployeRepository employeRepo;
    private final PointageRepository pointageRepo;
    private final AlerteRepository alerteRepo;
    private final RegleConfigurationRepository configRepo;

    // Formateur pour rendre la colonne Période plus compacte
    private final DateTimeFormatter shortDate = DateTimeFormatter.ofPattern("dd/MM");

    // Méthode pour générer le rapport Excel de comptabilité
    public byte[] genererExcelCompta(String debut, String fin) {
        LocalDate dateDebut = LocalDate.parse(debut);
        LocalDate dateFin = LocalDate.parse(fin);
        String textePeriode = dateDebut.format(shortDate) + " au " + dateFin.format(shortDate);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Rapport Comptabilité");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] colonnes = {"Période", "Matricule", "Employé", "Poste", "Heure Normales", "Heure. Sup", "Absence. Injustifiées", "Retards"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < colonnes.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(colonnes[i]);
                cell.setCellStyle(headerStyle);
            }

            List<Employe> employes = employeRepo.findAllByActifTrue();
            int rowIdx = 1;

            for (Employe emp : employes) {
                Row row = sheet.createRow(rowIdx++);

                // Calcul des heures avec seuil de 30min (0.5h)
                double[] calculs = calculerHeures(emp.getId(), dateDebut, dateFin);

                row.createCell(0).setCellValue(textePeriode);
                row.createCell(1).setCellValue(emp.getMatricule());
                row.createCell(2).setCellValue(emp.getPrenom() + " " + emp.getNom());
                row.createCell(3).setCellValue(emp.getPoste() != null ? emp.getPoste().getNom() : "-");
                row.createCell(4).setCellValue(formaterDuree(calculs[0]));
                row.createCell(5).setCellValue(formaterDuree(calculs[1]));

                // Utilisation de ta méthode avec le type ABSENCE_NON_JUSTIFIEE
                row.createCell(6).setCellValue(alerteRepo.countAbsencesByEmployeAndPeriode(emp.getId(), dateDebut, dateFin));
                row.createCell(7).setCellValue(alerteRepo.countRetardsByEmployeAndPeriode(emp.getId(), dateDebut, dateFin));
            }

            for (int i = 0; i < colonnes.length; i++) sheet.autoSizeColumn(i);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Méthode pour générer le rapport PDF de comptabilité
    public byte[] genererPdfCompta(String debut, String fin) {
        LocalDate dDebut = LocalDate.parse(debut);
        LocalDate dFin = LocalDate.parse(fin);
        String textePeriode = dDebut.format(shortDate) + " au " + dFin.format(shortDate);
        List<Employe> employes = employeRepo.findAllByActifTrue();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph titre = new Paragraph("Rapport de Paie - Suivi Horaire", fontTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(20);
            document.add(titre);

            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.5f, 1.5f, 2f, 2f, 1.2f, 1.2f, 1.2f, 1.2f});

            String[] headers = {"Période", "Matricule", "Employé", "Poste", "Heure Normales", "Heure Supp", "Absences. Injustifiées.", "Retards"};
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, fontHeader));
                cell.setBackgroundColor(Color.GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            for (Employe emp : employes) {
                double[] calculs = calculerHeures(emp.getId(), dDebut, dFin);

                table.addCell(new Phrase(textePeriode, FontFactory.getFont(FontFactory.HELVETICA, 9)));
                table.addCell(emp.getMatricule());
                table.addCell(emp.getPrenom() + " " + emp.getNom());
                table.addCell(emp.getPoste() != null ? emp.getPoste().getNom() : "-");
                table.addCell(formaterDuree(calculs[0]));
                table.addCell(formaterDuree(calculs[1]));
                table.addCell(String.valueOf(alerteRepo.countAbsencesByEmployeAndPeriode(emp.getId(), dDebut, dFin)));
                table.addCell(String.valueOf(alerteRepo.countRetardsByEmployeAndPeriode(emp.getId(), dDebut, dFin)));
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Méthode pour calculer les heures normales et supplémentaires avec un seuil de
    private double[] calculerHeures(Long empId, LocalDate debut, LocalDate fin) {
        List<Pointage> pointages = pointageRepo.findByEmployeIdAndHeurePointageBetween(
                empId, debut.atStartOfDay(), fin.atTime(23, 59));

        double normales = 0;
        double sup = 0;

        for (Pointage p : pointages) {
            if (p.getDureeTotale() != null) {
                // 1. Déterminer le jour du pointage
                String jourCle = p.getHeurePointage().toLocalDate().getDayOfWeek()
                        .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH)
                        .toUpperCase();

                // 2. Récupérer la durée légale SPÉCIFIQUE à ce jour
                // On calcule (HeureFin - HeureDebut) pour ce jour précis
                LocalTime hDebut = configRepo.findByNomCle(jourCle + "_DEBUT").map(c -> LocalTime.parse(c.getValeur())).orElse(LocalTime.of(8,0));
                LocalTime hFin = configRepo.findByNomCle(jourCle + "_FIN").map(c -> LocalTime.parse(c.getValeur())).orElse(LocalTime.of(17,0));

                double seuilLegalDuJour = java.time.Duration.between(hDebut, hFin).toMinutes() / 60.0;

                double minMinutesSupp = configRepo.findByNomCle("MIN_HEURE_SUPP")
                        .map(r -> Double.parseDouble(r.getValeur()) / 60.0).orElse(0.5);

                double d = p.getDureeTotale();

                if (d > seuilLegalDuJour && (d - seuilLegalDuJour) >= minMinutesSupp) {
                    normales += seuilLegalDuJour;
                    sup += (d - seuilLegalDuJour);
                } else {
                    normales += d;
                }
            }
        }
        return new double[]{normales, sup};
    }

    // Formateur pour afficher les heures au format "Xh YY"
    private String formaterDuree(Double d) {
        if (d == null || d <= 0) return "0h 00";
        int h = d.intValue();
        int m = (int) Math.round((d - h) * 60);
        return String.format("%dh %02d", h, m);
    }
}