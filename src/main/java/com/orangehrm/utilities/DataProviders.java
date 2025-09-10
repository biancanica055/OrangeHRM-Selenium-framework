package com.orangehrm.utilities;

import org.testng.annotations.DataProvider;

import java.util.List;

public class DataProviders {

    private static final String FILE_PATH = System.getProperty("user.dir")+"/src/test/resources/testdata/TestData.xlsx";

    @DataProvider(name="ValidLoginData")
    public  static  Object[][] validLoginData(){
        return getSheetData("ValidLoginData");
    }

    @DataProvider(name="InvalidLoginData")
    public  static  Object[][] invalidLoginData(){
        return getSheetData("InvalidLoginData");
    }

    @DataProvider(name="NoCredentials")
    public  static  Object[][] noCredentialsData(){
        return getSheetData("NoCredentials");
    }

    @DataProvider(name="EmployeeVerificationDB")
    public  static  Object[][] employeeVerificationDB(){
        return getSheetData("EmployeeVerificationDB");
    }



    private static Object[][] getSheetData(String sheetName){
        List<String[]> sheetData = ExcelReaderUtility.getSheetData(FILE_PATH, sheetName);

        // sheetData.size() - row nb,  sheetData.get(0).length - col nb
        Object[][] data = new Object[sheetData.size()][sheetData.get(0).length];

        //  reads data from Excel (sheetData as a list of rows) and converts it into an Object[][]
        //  array to be used by TestNG @DataProvider.
        for(int i=0; i< sheetData.size(); i++){
            data[i] = sheetData.get(i);
        }
        return data;

    }
}
