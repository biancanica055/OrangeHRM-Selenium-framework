package com.orangehrm.utilities;

import com.orangehrm.base.BaseClass;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class DBConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3307/orangehrm";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "";
    public static final Logger Logger = BaseClass.Logger;

    public static Connection getDBConnection() throws SQLException {
        try {
            Logger.info("Starting DB Connection...");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            Logger.info("DB Connection successful!");
            return conn;
        } catch (SQLException e){
            Logger.error("Error while establishing the DB Connection...");
            e.printStackTrace();
            return null;
        }
    }

    //Get emp details from the database and store them in a map
    public static Map<String,String> getEmployeeDetails(String employee_id){
        String query = "SELECT emp_firstname, emp_middle_name, emp_lastname FROM hs_hr_employee WHERE employee_id ="+employee_id;

        Map<String,String> employeeDetails = new HashMap<>();
// store the result of the query
        try(Connection conn = getDBConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query)){
            Logger.info("Executing query: "+query);
            if(rs.next()){
                String firstName = rs.getString("emp_firstname");
                String middleName = rs.getString("emp_middle_name");
                String lastName = rs.getString("emp_lastname");
                // Store in the map
                employeeDetails.put("firstName", firstName);
                employeeDetails.put("middleName", middleName!=null ? middleName:""); // if middle name is null we will print blank
                employeeDetails.put("lastName", lastName);

                Logger.info("Query executed successfully");
                Logger.info("Employee Data Fetched: "+employeeDetails);
            }
            else{
                Logger.error("Employee not found");
            }

        }catch (Exception e){
            Logger.error("Error while executing the query");
            e.printStackTrace();
        }
        return employeeDetails;
// We use try with resources so won't need the finally block because the resources will be automatically closed
    }

}
