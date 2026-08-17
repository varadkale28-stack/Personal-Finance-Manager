package com.binarybrains.Project;

import com.lowagie.text.*;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.*;
import org.jfree.chart.JFreeChart;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.sql.*;
import java.awt.Color;

public class PdfExporter {

    public static void generateReport(int userId, String filePath, JFreeChart pieChart, JFreeChart lineChart) {
        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, Color.DARK_GRAY);
            Paragraph title = new Paragraph("Financial Report", headerFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            document.add(new Paragraph("Expense Breakdown by Category:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            BufferedImage pieBI = pieChart.createBufferedImage(500, 300);
            Image pieImg = Image.getInstance(pieBI, null);
            pieImg.setAlignment(Element.ALIGN_CENTER);
            pieImg.scalePercent(75);
            document.add(pieImg);

            document.add(new Paragraph(" "));

            document.add(new Paragraph("Monthly Expense Trend:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            BufferedImage lineBI = lineChart.createBufferedImage(500, 300);
            Image lineImg = Image.getInstance(lineBI, null);
            lineImg.setAlignment(Element.ALIGN_CENTER);
            lineImg.scalePercent(75);
            document.add(lineImg);

            document.add(new Paragraph("Transactions:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            String[] headers = {"Date", "Category", "Type", "Amount (₹)"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                cell.setBackgroundColor(new Color(12, 117, 237));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/userinfo", "root", "sa123");
            PreparedStatement pst = con.prepareStatement("SELECT date, category, type, amount FROM transactions WHERE user_id=?");
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                table.addCell(rs.getString("date"));
                table.addCell(rs.getString("category"));
                table.addCell(rs.getString("type"));
                table.addCell(rs.getString("amount"));
            }

            document.add(table);
            document.close();
            JOptionPane.showMessageDialog(null, "PDF Report Exported Successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}