package com.binarybrains.Project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.*;
import org.jfree.data.category.*;

public class Budget implements ActionListener {

    JFrame frame;
    JPanel inputCard, tableCard, chartCard;

    JLabel lTitle, lMonth, lCategory, lLimit;
    JComboBox<String> monthBox, categoryBox;
    JTextField tLimit;
    JButton bSave, bBack;

    JTable table;
    DefaultTableModel model;
    JScrollPane scrollPane;
    ChartPanel chartPanel;

    Connection con;
    int userId;

    Color primary = new Color(12,117,237);
    Color bg = new Color(196,198,197);

    public Budget(int userId) {

        this.userId = userId;

        frame = new JFrame("Budget Planning");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(null);
        frame.getContentPane().setBackground(bg);

        lTitle = new JLabel("Budget vs Spendings", SwingConstants.CENTER);
        lTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lTitle.setBounds(350, 20, 600, 50);
        lTitle.setForeground(new Color(44,62,80));

        frame.add(lTitle);

        inputCard = createCard(50,100,350,260);

        lMonth = new JLabel("Month");
        lMonth.setBounds(20,20,100,30);

        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        monthBox = new JComboBox<>(months);
        monthBox.setBounds(140,20,170,30);

        lCategory = new JLabel("Category");
        lCategory.setBounds(20,70,100,30);

        String[] categories = {
                "Food","Transport","Shopping","HealthCare","Entertainment",
                "Rent","Education","EMI","Clothing","Electronics","Bills","Others"
        };

        categoryBox = new JComboBox<>(categories);
        categoryBox.setEditable(true);
        categoryBox.setBounds(140,70,170,30);

        lLimit = new JLabel("Limit (₹)");
        lLimit.setBounds(20,120,100,30);

        tLimit = new JTextField();
        tLimit.setBounds(140,120,170,30);

        bSave = new JButton("Set Budget");
        bSave.setBounds(20,180,130,40);
        styleButton(bSave);

        bBack = new JButton("Dashboard");
        bBack.setBounds(170,180,130,40);
        styleButton(bBack);

        inputCard.add(lMonth);
        inputCard.add(monthBox);
        inputCard.add(lCategory);
        inputCard.add(categoryBox);
        inputCard.add(lLimit);
        inputCard.add(tLimit);
        inputCard.add(bSave);
        inputCard.add(bBack);

        frame.add(inputCard);

        tableCard = createCard(50,380,600,350);

        model = new DefaultTableModel(
                new String[]{"Budget ID","User ID","Month","Category","Limit","Spent","Remaining","Status"},0
        );

        table = new JTable(model);
        table.setRowHeight(28);

        scrollPane = new JScrollPane(table);
        scrollPane.setBounds(10,10,580,330);

        tableCard.add(scrollPane);
        frame.add(tableCard);

        chartCard = createCard(700,100,650,630);
        frame.add(chartCard);

        bSave.addActionListener(this);
        bBack.addActionListener(this);

        connectDB();
        loadBudgetData();

        frame.setVisible(true);
    }

    private JPanel createCard(int x,int y,int w,int h){
        JPanel panel = new JPanel(null);
        panel.setBounds(x,y,w,h);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5,0,0,0, primary),
                BorderFactory.createLineBorder(new Color(230,230,230))
        ));
        return panel;
    }

    private void styleButton(JButton btn){
        btn.setBackground(primary);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
    }

    public void connectDB(){
        try{
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/userinfo",
                    "root",
                    "sa123"
            );
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public void loadBudgetData(){

        model.setRowCount(0);
        DefaultCategoryDataset ds = new DefaultCategoryDataset();

        try{
            PreparedStatement pst = con.prepareStatement(
                    "SELECT * FROM budgets WHERE user_id=?"
            );
            pst.setInt(1,userId);

            ResultSet rs = pst.executeQuery();

            while(rs.next()){

                String month = rs.getString("month");
                String category = rs.getString("category");
                double limit = rs.getDouble("limit_amount");

                double spent = 0;

                PreparedStatement pst2 = con.prepareStatement(
                        "SELECT IFNULL(SUM(amount),0) FROM transactions " +
                                "WHERE user_id=? AND category=? AND type='Expense' AND MONTH(date)=?"
                );

                pst2.setInt(1,userId);
                pst2.setString(2,category);
                pst2.setInt(3,getMonthNumber(month));

                ResultSet rs2 = pst2.executeQuery();
                if(rs2.next()) spent = rs2.getDouble(1);

                double remaining = limit - spent;

                String status = "Safe";
                if(spent > limit) status = "EXCEEDED";
                else if(spent >= limit*0.8) status = "WARNING";

                model.addRow(new Object[]{
                        rs.getInt("budget_id"),
                        rs.getInt("user_id"),
                        month,
                        category,
                        limit,
                        spent,
                        remaining,
                        status
                });

                ds.addValue(limit,"Budget Limit",category);
                ds.addValue(spent,"Actual Spent",category);
            }

            showChart(ds);

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    private int getMonthNumber(String m){
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        for(int i=0;i<months.length;i++)
            if(months[i].equalsIgnoreCase(m)) return i+1;
        return 1;
    }

    public void showChart(DefaultCategoryDataset ds){

        JFreeChart chart = ChartFactory.createBarChart(
                "Spending Efficiency",
                "Categories",
                "Amount (₹)",
                ds,
                PlotOrientation.VERTICAL,
                true,true,false
        );

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0,new Color(189,195,199));
        renderer.setSeriesPaint(1,primary);

        if(chartPanel!=null) chartCard.remove(chartPanel);

        chartPanel = new ChartPanel(chart);
        chartPanel.setBounds(20,20,600,550);

        chartCard.add(chartPanel);
        chartCard.revalidate();
        chartCard.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e){

        if(e.getSource()==bBack){
            frame.dispose();
            new Dashboard(userId);
        }

        else if(e.getSource()==bSave){
            try{
                PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO budgets(user_id,month,category,limit_amount) VALUES(?,?,?,?)"
                );

                pst.setInt(1,userId);
                pst.setString(2,monthBox.getSelectedItem().toString());
                pst.setString(3,categoryBox.getSelectedItem().toString());
                pst.setDouble(4,Double.parseDouble(tLimit.getText()));

                pst.executeUpdate();

                JOptionPane.showMessageDialog(frame,"Budget Saved");

                tLimit.setText("");
                loadBudgetData();

            }catch(Exception ex){
                ex.printStackTrace();
            }
        }
    }
}