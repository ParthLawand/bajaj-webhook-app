package com.bajaj.Webhook.service;

import com.bajaj.Webhook.model.WebhookRequest;
import com.bajaj.Webhook.model.WebhookResponse;
import com.bajaj.Webhook.model.SolutionRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;
    private final SQLSolutionService sqlSolutionService;

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String SUBMIT_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    @Autowired
    public WebhookService(RestTemplate restTemplate, SQLSolutionService sqlSolutionService) {
        this.restTemplate = restTemplate;
        this.sqlSolutionService = sqlSolutionService;
    }

    public void processWebhookFlow() {
        try {
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();

            if (webhookResponse != null &&
                    webhookResponse.getWebhook() != null &&
                    webhookResponse.getAccessToken() != null) {

                // Step 2: Get SQL solution based on regNo
                String regNo = "22BCE8393"; // Using the example regNo from PDF
                String sqlQuery = sqlSolutionService.getSQLSolution(regNo);

                // Step 3: Submit solution
                submitSolution(webhookResponse.getWebhook(),
                        webhookResponse.getAccessToken(),
                        sqlQuery);

                System.out.println("Webhook flow completed successfully!");
                System.out.println("SQL Query submitted: " + sqlQuery);
            } else {
                System.err.println("Failed to generate webhook - invalid response");
            }

        } catch (Exception e) {
            System.err.println("Error in webhook flow: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private WebhookResponse generateWebhook() {
        try {
            // Create request body
            WebhookRequest request = new WebhookRequest(
                    "Parth Lawand",
                    "22BCE8393",
                    "parth.22bce8393@vitapstudent.ac.in"
            );

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

            // Make POST request
            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                    GENERATE_WEBHOOK_URL,
                    HttpMethod.POST,
                    entity,
                    WebhookResponse.class
            );

            System.out.println("Webhook generated successfully!");
            return response.getBody();

        } catch (Exception e) {
            System.err.println("Error generating webhook: " + e.getMessage());
            return null;
        }
    }

    private void submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        try {
            // Create solution request
            SolutionRequest solution = new SolutionRequest(sqlQuery);

            // Set headers with JWT token
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);

            HttpEntity<SolutionRequest> entity = new HttpEntity<>(solution, headers);

            // Submit to webhook URL (but fallback to standard URL if webhook URL fails)
            String submitUrl = webhookUrl != null ? webhookUrl : SUBMIT_WEBHOOK_URL;

            ResponseEntity<String> response = restTemplate.exchange(
                    submitUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            System.out.println("Solution submitted successfully!");
            System.out.println("Response: " + response.getBody());

        } catch (Exception e) {
            System.err.println("Error submitting solution: " + e.getMessage());
        }
    }
}