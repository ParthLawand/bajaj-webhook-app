package com.bajaj.Webhook.service;

import org.springframework.stereotype.Service;

@Service
public class SQLSolutionService {

    public String getSQLSolution(String regNo) {
        // Extract last two digits from registration number
        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));

        if (lastTwoDigits % 2 == 1) {
            // Odd - Question 1: Find highest salary not on 1st day of month
            return getQuestion1Solution();
        } else {
            // Even - Question 2: Count younger employees in same department
            return getQuestion2Solution();
        }
    }

    private String getQuestion1Solution() {
        // Question 1: Find highest salary not credited on 1st day of month
        return """
            SELECT 
                p.AMOUNT AS SALARY,
                CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
                TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
                d.DEPARTMENT_NAME
            FROM PAYMENTS p
            JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
            JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
            WHERE DAY(p.PAYMENT_TIME) != 1
            ORDER BY p.AMOUNT DESC
            LIMIT 1
            """;
    }

    private String getQuestion2Solution() {
        // Question 2: Count younger employees in same department
        return """
            SELECT 
                e1.EMP_ID,
                e1.FIRST_NAME,
                e1.LAST_NAME,
                d.DEPARTMENT_NAME,
                COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
            FROM EMPLOYEE e1
            JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
            LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT 
                AND e2.DOB > e1.DOB
            GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
            ORDER BY e1.EMP_ID DESC
            """;
    }
}