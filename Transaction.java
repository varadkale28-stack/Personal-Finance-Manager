package com.binarybrains.Project;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Date;

public class Transaction implements ActionListener {

    JFrame frame;
    JSpinner dateSpinner;
    JTextField tAmount;
    JComboBox<String> typeBox, categoryBox;
    JButton bAdd, bCancel;

    Connection con;
    int userId;

    Color cBg = new Color(245, 245, 245);
    Color cBlue = new Color(12, 117, 237);
    Color cRed = new Color(174, 37, 37);
    Color cDark = new Color(44, 62, 80);

    public Transaction(int userId) {
        this.userId = userId;

        frame = new JFrame("Add Transaction");
        frame.setSize(450, 450);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(cBg);

        JLabel lTitle = new JLabel("Add Transaction", SwingConstants.CENTER);
        lTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lTitle.setForeground(cDark);
        lTitle.setBounds(50, 20, 350, 30);
        frame.add(lTitle);

        JLabel lDate = new JLabel("Date");
        styleLabel(lDate, 70);
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setBounds(180, 70, 200, 35);
        dateSpinner.setValue(new Date());

        JLabel lType = new JLabel("Type");
        styleLabel(lType, 120);
        typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        typeBox.setBounds(180, 120, 200, 35);
        styleCombo(typeBox);

        JLabel lCategory = new JLabel("Category");
        styleLabel(lCategory, 170);
        String[] categories = {"Food", "Transport", "Shopping", "HealthCare", "Entertainment", "Rent", "Education", "EMI", "Clothing", "Electronics", "Bills", "Others"};
        categoryBox = new JComboBox<>(categories);
        categoryBox.setBounds(180, 170, 200, 35);
        categoryBox.setEditable(true);
        styleCombo(categoryBox);

        JLabel lAmount = new JLabel("Amount (₹)");
        styleLabel(lAmount, 220);
        tAmount = new JTextField();
        tAmount.setBounds(180, 220, 200, 35);
        tAmount.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        bAdd = new JButton("Add");
        bAdd.setBounds(80, 310, 130, 45);
        styleButton(bAdd, cBlue);

        bCancel = new JButton("Cancel");
        bCancel.setBounds(230, 310, 130, 45);
        styleButton(bCancel, cRed);

        frame.add(lDate);
        frame.add(dateSpinner);
        frame.add(lType);
        frame.add(typeBox);
        frame.add(lCategory);
        frame.add(categoryBox);
        frame.add(lAmount);
        frame.add(tAmount);
        frame.add(bAdd);
        frame.add(bCancel);

        bAdd.addActionListener(this);
        bCancel.addActionListener(this);

        connectDB();
        frame.setVisible(true);
    }

    private void styleLabel(JLabel lbl, int y) {
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(80, 80, 80));
        lbl.setBounds(50, y, 120, 30);
    }

    private void styleCombo(JComboBox<?> cb)
    {
        cb.setBackground(Color.WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private void styleButton(JButton btn, Color bg)
    {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(0, 0, 0, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void connectDB() {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/userinfo", "root", "sa123");
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource()==bCancel) {
            frame.dispose();
        }
        else if (e.getSource()==bAdd)
        {
            try {
                double amount = Double.parseDouble(tAmount.getText());
                Date selectedDate = (Date) dateSpinner.getValue();
                java.sql.Date sqlDate = new java.sql.Date(selectedDate.getTime());

                String sql = "INSERT INTO transactions(user_id,date,type,category,amount) VALUES(?,?,?,?,?)";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, userId);
                pst.setDate(2, sqlDate);
                pst.setString(3, typeBox.getSelectedItem().toString());
                pst.setString(4, categoryBox.getSelectedItem().toString());
                pst.setDouble(5, amount);

                pst.executeUpdate();
                JOptionPane.showMessageDialog(frame, "Transaction Added Successfully");

                frame.dispose();
                new Dashboard(userId);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid Input! Please check your amount.");
            }
        }
    }
}