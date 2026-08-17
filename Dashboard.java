package com.binarybrains.Project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

public class Dashboard implements ActionListener {

    JFrame frame;
    JLabel title, lIncome, lExpense, lBalance;
    JButton bAdd, bReport, bBudget;
    ChartPanel chartPanel;

    Connection con;
    int userId;

    Color c1 = new Color(13, 240, 246);
    Color c2 = new Color(50, 243, 7);
    Color c3 = new Color(174, 37, 37);
    Color c4 = new Color(245, 245, 245);
    Color c6 = new Color(12, 117, 237);

    public Dashboard(int userId) {
        this.userId = userId;

        frame = new JFrame("Personal Finance Manager - Dashboard");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(null);
        frame.getContentPane().setBackground(c4);

        title = new JLabel("Personal Finance Manager", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setForeground(new Color(44, 62, 80));
        title.setBounds(350, 30, 600, 50);

        lBalance = new JLabel("Current Balance", SwingConstants.CENTER);
        lBalance.setBounds(200, 120, 250, 140);
        styleCard(lBalance, c1);

        lIncome = new JLabel("Income", SwingConstants.CENTER);
        lIncome.setBounds(500, 120, 250, 140);
        styleCard(lIncome, c2);

        lExpense = new JLabel("Expense", SwingConstants.CENTER);
        lExpense.setBounds(800, 120, 250, 140);
        styleCard(lExpense, c3);

        bAdd = new JButton("Add Transaction");
        bAdd.setBounds(1100, 300, 240, 55);
        styleButton(bAdd);

        bReport = new JButton("View Report");
        bReport.setBounds(1100, 380, 240, 55);
        styleButton(bReport);

        bBudget = new JButton("Budget Planning");
        bBudget.setBounds(1100, 460, 240, 55);
        styleButton(bBudget);

        frame.add(title);
        frame.add(lBalance);
        frame.add(lIncome);
        frame.add(lExpense);
        frame.add(bAdd);
        frame.add(bReport);
        frame.add(bBudget);

        bAdd.addActionListener(this);
        bReport.addActionListener(this);
        bBudget.addActionListener(this);

        connectDB();
        loadData();

        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void styleCard(JLabel lbl, Color topBorder)
    {
        lbl.setOpaque(true);
        lbl.setBackground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(6, 0, 0, 0, topBorder),
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1)
        ));
    }

    private void styleButton(JButton btn)
    {
        btn.setBackground(c6);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder());
    }

    public void connectDB() {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/userinfo", "root", "sa123");
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public void loadData() {
        try {
            double income = 0, expense = 0;

            PreparedStatement p1 = con.prepareStatement("SELECT IFNULL(SUM(amount),0) FROM transactions WHERE user_id=? AND type='Income'");
            p1.setInt(1, userId);
            ResultSet r1 = p1.executeQuery();
            if(r1.next()) income = r1.getDouble(1);

            PreparedStatement p2 = con.prepareStatement("SELECT IFNULL(SUM(amount),0) FROM transactions WHERE user_id=? AND type='Expense'");
            p2.setInt(1, userId);
            ResultSet r2 = p2.executeQuery();
            if(r2.next()) expense = r2.getDouble(1);

            lIncome.setText("<html><center><font color='gray' size='4'>TOTAL INCOME</font><br><br><font size='6'>₹ " + income + "</font></center></html>");
            lExpense.setText("<html><center><font color='gray' size='4'>TOTAL EXPENSE</font><br><br><font size='6'>₹ " + expense + "</font></center></html>");
            lBalance.setText("<html><center><font color='gray' size='4'>NET BALANCE</font><br><br><font size='6'>₹ " + (income - expense) + "</font></center></html>");

            updateChart();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public void updateChart() {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        try {
            String sql = "SELECT category, SUM(amount) FROM transactions WHERE user_id=? AND type='Expense' GROUP BY category";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            while(rs.next()) {
                ds.setValue(rs.getDouble(2), "Expense", rs.getString(1));
            }
        } catch(Exception e) {
            e.printStackTrace();
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Expense Breakdown by Category",
                "Category",
                "Amount (₹)",
                ds,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(new Color(230, 230, 230));

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, c6);
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 12);
        plot.getDomainAxis().setTickLabelFont(labelFont);
        plot.getRangeAxis().setTickLabelFont(labelFont);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 22));

        if(chartPanel != null) frame.remove(chartPanel);
        chartPanel = new ChartPanel(chart);
        chartPanel.setBounds(200, 320, 850, 450);
        chartPanel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));

        frame.add(chartPanel);
        frame.revalidate();
        frame.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if(e.getSource() == bAdd)
        {
            new Transaction(userId);
        }
        else if(e.getSource() == bReport)
        {
            new Reports(userId);
        }
        else if(e.getSource() == bBudget)
        {
            frame.dispose();
            new Budget(userId);
        }
    }
}