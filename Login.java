package com.binarybrains.Project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Login implements ActionListener {

    JFrame frame;
    JPanel panel;
    JLabel title, lName, lPass;
    JTextField tName;
    JPasswordField tPass;
    JButton bLogin;

    Connection con;

    public Login(){

        frame=new JFrame("Login");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLayout(null);
        frame.getContentPane().setBackground(new Color(188, 203, 218));

        panel=new JPanel();
        panel.setLayout(null);
        panel.setBounds(550, 200, 400, 350);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));

        title=new JLabel("LOGIN", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBounds(100, 20, 200, 40);

        lName=new JLabel("Username");
        lName.setBounds(40,90,100,25);
        lName.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tName=new JTextField();
        tName.setBounds(150,90,200,30);
        tName.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        lPass=new JLabel("Password");
        lPass.setBounds(40,140,100,25);
        lPass.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tPass=new JPasswordField();
        tPass.setBounds(150,140,200,30);
        tPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        bLogin=new JButton("LOGIN");
        bLogin.setBounds(120,220,150,45);
        bLogin.setBackground(new Color(52, 152, 219));
        bLogin.setForeground(Color.WHITE);
        bLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bLogin.setFocusPainted(false);
        bLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panel.add(title);
        panel.add(lName);
        panel.add(tName);
        panel.add(lPass);
        panel.add(tPass);
        panel.add(bLogin);

        frame.add(panel);

        bLogin.addActionListener(this);

        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        connectDB();
    }

    public void connectDB()
    {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/userinfo",
                    "root",
                    "sa123"
            );
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        try{
            String name = tName.getText();
            String password = String.valueOf(tPass.getPassword());

            String sql = "SELECT user_id FROM users WHERE username=? AND password=?";

            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, name);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if(rs.next())
            {
                int userId = rs.getInt("user_id");

                frame.dispose();

                new Dashboard(userId);
            }
            else
            {
                JOptionPane.showMessageDialog(frame,"Invalid Username or Password");
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}