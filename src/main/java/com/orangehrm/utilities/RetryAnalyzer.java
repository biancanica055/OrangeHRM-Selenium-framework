package com.orangehrm.utilities;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer{

    private int retryCount = 0; //nb of retries
    public static final int maxRetryCount = 2; //max nb of retries

    @Override
    public boolean retry(ITestResult result) {
        if(retryCount<maxRetryCount){
            retryCount++;
            return true; //retry the test
        }
        return false; //won't execute the case again
    }
}
