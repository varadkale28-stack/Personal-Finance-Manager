package com.binarybrains.Project;

import java.sql.*;

public class DBConnection
{
    public static void main(String[] args)
    {
        try{
            String url = "jdbc:mysql://localhost:3306/userinfo";
            String username = "root";
            String pass="sa123";

            Connection con = DriverManager.getConnection(url, username, pass);

            System.out.println("Connected to database successfully");

            PreparedStatement stmt = con.prepareStatement("SELECT * FROM users");

            ResultSet rs = stmt.executeQuery();

            if(rs.next()==true)
            {
                System.out.println("User ID: " + rs.getInt("user_id"));
                System.out.println("Username: " + rs.getString("username"));
                System.out.println("Password: " + rs.getString("password"));
                System.out.println("Email: " + rs.getString("email"));
            }
            else
            {
                System.out.println("Data not found");
            }

            con.close();
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}