package com.cloudeagle.dropbox;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Base64;

/**
 * Helper class to handle OAuth2 authentication flow for Dropbox
 * Implements OAuth2 Authorization Code Flow
 */
public class DropboxOAuthHelper {
    
    /**
     * Step 1: Generate authorization URL
     * User needs to visit this URL in browser to authorize the app
     * 
     * @return Authorization URL string
     */
    public static String getAuthorizationUrl() {
        try {
            String encodedRedirectUri = URLEncoder.encode(DropboxConfig.REDIRECT_URI, "UTF-8");
            String encodedScopes = URLEncoder.encode(DropboxConfig.REQUIRED_SCOPES, "UTF-8");
            
            return DropboxConfig.AUTH_URL + 
                   "?client_id=" + DropboxConfig.CLIENT_ID +
                   "&response_type=code" +
                   "&redirect_uri=" + encodedRedirectUri +
                   "&token_access_type=offline" +
                   "&scope=" + encodedScopes;
        } catch (Exception e) {
            throw new RuntimeException("Error generating authorization URL: " + e.getMessage(), e);
        }
    }
    
    /**
     * Step 2: Exchange authorization code for access token
     * After user authorizes, they get redirected with a code parameter
     * 
     * @param authorizationCode The authorization code received from redirect
     * @return Access token string
     */
    public static String getAccessToken(String authorizationCode) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(DropboxConfig.TOKEN_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            
            // Basic Authentication with Client ID and Secret
            String auth = DropboxConfig.CLIENT_ID + ":" + DropboxConfig.CLIENT_SECRET;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes("UTF-8"));
            connection.setRequestProperty("Authorization", "Basic " + encodedAuth);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            
            // Request body
            String requestBody = "code=" + URLEncoder.encode(authorizationCode, "UTF-8") +
                               "&grant_type=authorization_code" +
                               "&redirect_uri=" + URLEncoder.encode(DropboxConfig.REDIRECT_URI, "UTF-8");
            
            // Send request
            OutputStream outputStream = connection.getOutputStream();
            outputStream.write(requestBody.getBytes("UTF-8"));
            outputStream.flush();
            outputStream.close();
            
            // Read response
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream())
                );
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                
                // Parse access token from JSON response
                String jsonResponse = response.toString();
                return extractAccessToken(jsonResponse);
            } else {
                BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream())
                );
                StringBuilder errorResponse = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) {
                    errorResponse.append(errorLine);
                }
                errorReader.close();
                throw new RuntimeException("Failed to get access token. Response code: " + 
                    responseCode + ", Error: " + errorResponse.toString());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error getting access token: " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
    
    /**
     * Simple JSON parser to extract access_token from response
     * Uses basic string manipulation (Java 8 compatible, no external libraries)
     * 
     * @param jsonResponse JSON response string
     * @return Access token
     */
    private static String extractAccessToken(String jsonResponse) {
        // Try with space after colon first (Dropbox format)
        String searchKey = "\"access_token\": \"";
        int startIndex = jsonResponse.indexOf(searchKey);
        
        // If not found, try without space
        if (startIndex == -1) {
            searchKey = "\"access_token\":\"";
            startIndex = jsonResponse.indexOf(searchKey);
        }
        
        if (startIndex == -1) {
            throw new RuntimeException("Access token not found in response: " + jsonResponse);
        }
        
        startIndex += searchKey.length();
        int endIndex = jsonResponse.indexOf("\"", startIndex);
        return jsonResponse.substring(startIndex, endIndex);
    }
    
    /**
     * Validate if access token is present and not empty
     * 
     * @param accessToken Token to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidToken(String accessToken) {
        return accessToken != null && !accessToken.trim().isEmpty();
    }
}
