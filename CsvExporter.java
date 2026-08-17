package com.binarybrains.Project;

import java.io.FileWriter;
import java.sql.*;

public class CsvExporter {

    public static void exportCSV(int userId, String filePath) {
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/userinfo", "root", "sa123");
            FileWriter writer = new FileWriter(filePath);

            writer.append("--- DETAILED TRANSACTIONS ---\n");
            writer.append("Date,Category,Type,Amount\n");
            PreparedStatement pst1 = con.prepareStatement("SELECT date, category, type, amount FROM transactions WHERE user_id=?");
            pst1.setInt(1, userId);
            ResultSet rs1 = pst1.executeQuery();
            while (rs1.next()) {
                writer.append(rs1.getString(1)).append(",").append(rs1.getString(2)).append(",")
                        .append(rs1.getString(3)).append(",").append(rs1.getString(4)).append("\n");
            }

            writer.append("\n--- PIE CHART DATA (Category Summary) ---\n");
            writer.append("Category,Total Expense\n");
            PreparedStatement pst2 = con.prepareStatement("SELECT category, SUM(amount) FROM transactions WHERE user_id=? AND type='Expense' GROUP BY category");
            pst2.setInt(1, userId);
            ResultSet rs2 = pst2.executeQuery();
            while (rs2.next()) {
                writer.append(rs2.getString(1)).append(",").append(rs2.getString(2)).append("\n");
            }

            writer.append("\n--- LINE CHART DATA (Monthly Trends) ---\n");
            writer.append("Month Code,Total Expense\n");
            PreparedStatement pst3 = con.prepareStatement("SELECT MONTH(date), SUM(amount) FROM transactions WHERE user_id=? AND type='Expense' GROUP BY MONTH(date)");
            pst3.setInt(1, userId);
            ResultSet rs3 = pst3.executeQuery();
            while (rs3.next()) {
                writer.append(rs3.getString(1)).append(",").append(rs3.getString(2)).append("\n");
            }

            writer.flush();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}