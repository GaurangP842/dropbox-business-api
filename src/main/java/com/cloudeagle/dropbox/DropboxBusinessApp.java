package com.cloudeagle.dropbox;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Main application class for Dropbox Business API Integration
 * Demonstrates OAuth2 authentication and API calls
 * 
 * @author CloudEagle Assignment
 */
public class DropboxBusinessApp {
    
    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  Dropbox Business API Integration Demo");
        System.out.println("==============================================\n");
        
        try {
            // Check if access token is already provided
            String accessToken = null;
            
            if (args.length > 0 && !args[0].isEmpty()) {
                // Access token provided as command line argument
                accessToken = args[0];
                System.out.println("Using provided access token...\n");
            } else {
                // Manual OAuth flow
                System.out.println("Starting OAuth2 Authentication Flow...\n");
                accessToken = performOAuthFlow();
            }
            
            if (accessToken == null || accessToken.trim().isEmpty()) {
                System.err.println("ERROR: Failed to obtain access token. Exiting...");
                return;
            }
            
            System.out.println("Authentication successful!");
            System.out.println("Access Token: " + maskToken(accessToken) + "\n");
            
            // Create API client
            DropboxApiClient apiClient = new DropboxApiClient(accessToken);
            
            // Display menu and get user choice
            displayMenu();
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            System.out.print("\nEnter your choice (1-4): ");
            String choice = reader.readLine();
            
            System.out.println("\n==============================================");
            executeApiCall(apiClient, choice);
            System.out.println("==============================================\n");
            
            System.out.println("Demo completed successfully!");
            
        } catch (Exception e) {
            System.err.println("\nERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Perform OAuth2 authentication flow
     * 
     * @return Access token
     */
    private static String performOAuthFlow() throws Exception {
        System.out.println("Step 1: Authorization URL");
        System.out.println("--------------------------");
        String authUrl = DropboxOAuthHelper.getAuthorizationUrl();
        System.out.println("Please visit the following URL in your browser:");
        System.out.println(authUrl);
        System.out.println();
        
        System.out.println("Step 2: Authorization Code");
        System.out.println("--------------------------");
        System.out.println("After authorizing, you will be redirected to:");
        System.out.println(DropboxConfig.REDIRECT_URI + "?code=AUTHORIZATION_CODE");
        System.out.print("\nEnter the authorization code from the redirect URL: ");
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String authCode = reader.readLine();
        
        if (authCode == null || authCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Authorization code cannot be empty");
        }
        
        System.out.println("\nStep 3: Exchange Code for Access Token");
        System.out.println("---------------------------------------");
        System.out.println("Exchanging authorization code for access token...");
        
        String accessToken = DropboxOAuthHelper.getAccessToken(authCode.trim());
        return accessToken;
    }
    
    /**
     * Display API options menu
     */
    private static void displayMenu() {
        System.out.println("\n==============================================");
        System.out.println("  Available API Operations");
        System.out.println("==============================================");
        System.out.println("1. Get Team/Organization Information");
        System.out.println("2. Get List of All Users");
        System.out.println("3. Get Team Devices (Sign-in Activity)");
        System.out.println("4. Execute All APIs");
        System.out.println("==============================================");
    }
    
    /**
     * Execute API call based on user choice
     * 
     * @param apiClient Dropbox API client
     * @param choice User's menu choice
     */
    private static void executeApiCall(DropboxApiClient apiClient, String choice) {
        switch (choice) {
            case "1":
                executeGetTeamInfo(apiClient);
                break;
            case "2":
                executeListTeamMembers(apiClient);
                break;
            case "3":
                executeListTeamDevices(apiClient);
                break;
            case "4":
                executeGetTeamInfo(apiClient);
                System.out.println("\n----------------------------------------------\n");
                executeListTeamMembers(apiClient);
                System.out.println("\n----------------------------------------------\n");
                executeListTeamDevices(apiClient);
                break;
            default:
                System.out.println("Invalid choice. Please select 1-4.");
        }
    }
    
    /**
     * Execute Get Team Info API
     */
    private static void executeGetTeamInfo(DropboxApiClient apiClient) {
        System.out.println("API: Get Team/Organization Information");
        System.out.println("Endpoint: " + DropboxConfig.TEAM_INFO_URL);
        System.out.println("Scope Required: team_info.read\n");
        
        try {
            String response = apiClient.getTeamInfo();
            System.out.println("Response:");
            System.out.println(DropboxApiClient.formatJson(response));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Execute List Team Members API
     */
    private static void executeListTeamMembers(DropboxApiClient apiClient) {
        System.out.println("API: Get List of All Users");
        System.out.println("Endpoint: " + DropboxConfig.TEAM_MEMBERS_LIST_URL);
        System.out.println("Scope Required: members.read\n");
        
        try {
            String response = apiClient.listTeamMembers();
            System.out.println("Response:");
            System.out.println(DropboxApiClient.formatJson(response));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Execute List Team Devices API
     */
    private static void executeListTeamDevices(DropboxApiClient apiClient) {
        System.out.println("API: Get Team Devices (Sign-in Activity)");
        System.out.println("Endpoint: " + DropboxConfig.TEAM_DEVICES_LIST_URL);
        System.out.println("Scope Required: sessions.list\n");
        
        try {
            String response = apiClient.listTeamDevices();
            System.out.println("Response:");
            System.out.println(DropboxApiClient.formatJson(response));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Mask access token for display (show only first and last few characters)
     * 
     * @param token Access token to mask
     * @return Masked token string
     */
    private static String maskToken(String token) {
        if (token == null || token.length() < 10) {
            return "***";
        }
        String start = token.substring(0, 4);
        String end = token.substring(token.length() - 4);
        return start + "..." + end;
    }
}
