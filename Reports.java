package com.binarybrains.Project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class Reports implements ActionListener {

    JFrame frame;
    JTable table;
    DefaultTableModel model;
    JButton bDelete, bEdit, bCSV, bPDF, bBack;

    ChartPanel pieChartPanel, lineChartPanel;

    Connection con;
    int userId;

    Color cBlue = new Color(12, 117, 237);
    Color cBg = new Color(245, 245, 245);

    public Reports(int userId)
    {
        this.userId = userId;

        frame = new JFrame("Financial Reports");
        frame.setSize(1000, 750);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(cBg);

        model = new DefaultTableModel(
                new String[]{"ID", "Date", "Type", "Category", "Amount (₹)"}, 0);

        table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 940, 200);
        frame.add(scroll);

        bDelete = new JButton("Delete");
        bDelete.setBounds(20, 230, 110, 40);
        styleButton(bDelete, new Color(174, 37, 37));

        bEdit = new JButton("Edit");
        bEdit.setBounds(140, 230, 110, 40);
        styleButton(bEdit, new Color(23, 73, 205));

        bCSV = new JButton("Export CSV");
        bCSV.setBounds(260, 230, 120, 40);
        styleButton(bCSV, new Color(94, 246, 6));

        bPDF = new JButton("Export PDF");
        bPDF.setBounds(390, 230, 120, 40);
        styleButton(bPDF, cBlue);

        bBack = new JButton("Back to Dashboard");
        bBack.setBounds(760, 230, 200, 40);
        styleButton(bBack, Color.BLUE);

        frame.add(bDelete);
        frame.add(bEdit);
        frame.add(bCSV);
        frame.add(bPDF);
        frame.add(bBack);

        bDelete.addActionListener(this);
        bEdit.addActionListener(this);
        bCSV.addActionListener(this);
        bPDF.addActionListener(this);
        bBack.addActionListener(this);

        connectDB();
        loadData();
        refreshCharts();

        frame.setVisible(true);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void connectDB()
    {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/userinfo", "root", "sa123");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void loadData() {
        model.setRowCount(0);
        try {
            PreparedStatement pst = con.prepareStatement(
                    "SELECT transaction_id, date, type, category, amount FROM transactions WHERE user_id=?");
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getDate(2), rs.getString(3), rs.getString(4), rs.getDouble(5)});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void deleteTransaction() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a row to delete.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete this record?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement pst = con.prepareStatement("DELETE FROM transactions WHERE transaction_id=?");
                pst.setInt(1, id);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(frame, "Transaction Deleted Successfully");
                loadData();
                refreshCharts();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public void editTransaction() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a row to edit.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String currentCat = model.getValueAt(row, 3).toString();
        String currentAmt = model.getValueAt(row, 4).toString();

        String newCategory = JOptionPane.showInputDialog(frame, "Update Category:", currentCat);
        String newAmount = JOptionPane.showInputDialog(frame, "Update Amount:", currentAmt);

        if (newCategory!=null && newAmount!=null) {
            try {
                PreparedStatement pst = con.prepareStatement("UPDATE transactions SET category=?, amount=? WHERE transaction_id=?");
                pst.setString(1, newCategory);
                pst.setDouble(2, Double.parseDouble(newAmount));
                pst.setInt(3, id);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(frame, "Transaction Updated Successfully");
                loadData();
                refreshCharts();
            }
            catch(Exception e)
            {
                JOptionPane.showMessageDialog(frame, "Invalid Data Entry!");
            }
        }
    }

    public void exportCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".csv")) path += ".csv";

            // Calling external CsvExporter
            CsvExporter.exportCSV(userId, path);
            JOptionPane.showMessageDialog(frame, "CSV Report Exported Successfully");
        }
    }

    public void exportPDF() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".pdf")) path += ".pdf";

            JFreeChart pie = pieChartPanel.getChart();
            JFreeChart line = lineChartPanel.getChart();

            PdfExporter.generateReport(userId, path, pie, line);
        }
    }

    public void showPieChart() {
        DefaultPieDataset ds = new DefaultPieDataset();
        try {
            PreparedStatement pst = con.prepareStatement("SELECT category, SUM(amount) FROM transactions WHERE user_id=? AND type='Expense' GROUP BY category");
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) ds.setValue(rs.getString(1), rs.getDouble(2));
        } catch (Exception e) { e.printStackTrace(); }

        JFreeChart chart = ChartFactory.createPieChart("Expense by Category", ds, true, true, false);
        chart.setAntiAlias(true);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);

        pieChartPanel = new ChartPanel(chart);
        pieChartPanel.setBounds(20, 300, 450, 350);
        frame.add(pieChartPanel);
    }

    public void showLineChart()
    {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        try {
            PreparedStatement pst = con.prepareStatement("SELECT MONTH(date), SUM(amount) FROM transactions WHERE user_id=? AND type='Expense' GROUP BY MONTH(date)");
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            String[] months = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            while (rs.next()) ds.setValue(rs.getDouble(2), "Expense", months[rs.getInt(1)]);
        }
        catch (Exception e) { e.printStackTrace(); }

        JFreeChart chart = ChartFactory.createLineChart("Monthly Trend", "Month", "Amount (₹)", ds);
        chart.setAntiAlias(true);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);

        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        plot.setRenderer(renderer);

        lineChartPanel = new ChartPanel(chart);
        lineChartPanel.setBounds(500, 300, 450, 350);
        frame.add(lineChartPanel);
    }

    public void refreshCharts()
    {
        if (pieChartPanel!=null) frame.remove(pieChartPanel);
        if (lineChartPanel!=null) frame.remove(lineChartPanel);
        showPieChart();
        showLineChart();
        frame.revalidate();
        frame.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == bDelete) deleteTransaction();
        else if (e.getSource() == bEdit) editTransaction();
        else if (e.getSource() == bCSV) exportCSV();
        else if (e.getSource() == bPDF) exportPDF();
        else if (e.getSource() == bBack)
        {
            frame.dispose();
            new Dashboard(userId);
        }
    }
}