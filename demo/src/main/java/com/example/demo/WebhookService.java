package com.example.demo;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {
	private final RestTemplate restTemplate = new RestTemplate();
	
	
	
	public void executeFlow() {
		
		 try {

	            // STEP 1: Generate Webhook
	            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

	            GenerateWebhookRequest request = new GenerateWebhookRequest(
	                    "John Doe",
	                    "REG12347",
	                    "john@example.com"
	            );
	            
	            ResponseEntity<GenerateWebhookResponse> response =
	                    restTemplate.postForEntity(generateUrl, request, GenerateWebhookResponse.class);

	            if (response.getBody() == null) {
	                System.out.println("Failed to generate webhook");
	                return;
	            }
	            
	            String webhookUrl = response.getBody().getWebhook();
	            String accessToken = response.getBody().getAccessToken();

	            System.out.println("Webhook URL: " + webhookUrl);
	            System.out.println("Access Token received.");

	            // STEP 2: Solve SQL based on RegNo
	            String finalQuery = solveSqlBasedOnRegNo("REG12347");

	            // STEP 3: Submit Final Query
	            submitFinalQuery(webhookUrl, accessToken, finalQuery);
	            
	            
	            
		 } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	
	private String solveSqlBasedOnRegNo(String regNo) {

        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));

        if (lastTwoDigits % 2 == 0) {

            // EVEN → Question 2
            return """
                    SELECT e.name, e.salary
                    FROM employees e
                    WHERE e.salary > (
                        SELECT AVG(salary) FROM employees
                    )
                    """;

        } else {

            // ODD → Question 1
            return """
                    SELECT department, COUNT(*) AS total_employees
                    FROM employees
                    GROUP BY department
                    """;
        }
    }
	
	
	private void submitFinalQuery(String webhookUrl, String token, String finalQuery) {

        FinalQueryRequest request = new FinalQueryRequest(finalQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // If API expects Bearer:
        headers.set("Authorization", token);


        HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(webhookUrl, entity, String.class);

        System.out.println("Submission Response: " + response.getStatusCode());
        System.out.println("Submission Body: " + response.getBody());
    }
		


}
