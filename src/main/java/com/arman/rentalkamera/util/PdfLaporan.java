package com.arman.rentalkamera.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Menulis objek Laporan menjadi file PDF memakai OpenPDF. */
public final class PdfLaporan {

    private PdfLaporan() {
    }

    public static void tulis(Laporan laporan, File file) throws IOException {
        Font fontJudul = new Font(Font.HELVETICA, 16, Font.BOLD);
        Font fontBiasa = new Font(Font.HELVETICA, 10);
        Font fontTebal = new Font(Font.HELVETICA, 10, Font.BOLD);
        Font fontKepala = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);

        try (OutputStream out = new FileOutputStream(file);
             Document dokumen = new Document(PageSize.A4)) {
            PdfWriter.getInstance(dokumen, out);
            dokumen.open();
            dokumen.add(new Paragraph("SIRentKam - Sistem Informasi Rental Kamera", fontTebal));
            dokumen.add(new Paragraph(laporan.judul(), fontJudul));
            for (String s : laporan.keterangan()) {
                dokumen.add(new Paragraph(s, fontBiasa));
            }

            PdfPTable tabel = new PdfPTable(laporan.kolom().length);
            tabel.setWidthPercentage(100);
            tabel.setSpacingBefore(10);
            tabel.setSpacingAfter(10);
            tabel.setHeaderRows(1);
            for (String k : laporan.kolom()) {
                PdfPCell sel = new PdfPCell(new Phrase(k, fontKepala));
                sel.setBackgroundColor(new Color(0x7F0000));
                sel.setHorizontalAlignment(Element.ALIGN_CENTER);
                sel.setPadding(5);
                tabel.addCell(sel);
            }
            for (String[] baris : laporan.baris()) {
                for (String nilai : baris) {
                    PdfPCell sel = new PdfPCell(new Phrase(nilai, fontBiasa));
                    sel.setPadding(4);
                    tabel.addCell(sel);
                }
            }
            dokumen.add(tabel);
            for (String s : laporan.ringkasan()) {
                dokumen.add(new Paragraph(s, fontTebal));
            }
        } catch (DocumentException e) {
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }
}
