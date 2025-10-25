package com.cloudeagle.dropbox;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Dropbox API Client for making authenticated API calls
 * Implements various Dropbox Business APIs
 */
public class DropboxApiClient {
    
    private String accessToken;
    
    /**
     * Constructor
     * 
     * @param accessToken OAuth2 access token for authentication
     */
    public DropboxApiClient(String accessToken) {
        if (accessToken == null || accessToken.trim().isEmpty()) {
            throw new IllegalArgumentException("Access token cannot be null or empty");
        }
        this.accessToken = accessToken;
    }
    
    /**
     * Get team/organization information
     * API: POST https://api.dropboxapi.com/2/team/get_info
     * Required scope: team_info.read
     * 
     * @return JSON response with team information
     */
    public String getTeamInfo() {
        return makeApiCall(DropboxConfig.TEAM_INFO_URL, "null");
    }
    
    /**
     * Get list of all users in the organization
     * API: POST https://api.dropboxapi.com/2/team/members/list_v2
     * Required scope: members.read
     * 
     * @return JSON response with list of team members
     */
    public String listTeamMembers() {
        String requestBody = "{\"limit\": 100}";
        return makeApiCall(DropboxConfig.TEAM_MEMBERS_LIST_URL, requestBody);
    }
    
    /**
     * Get list of team devices (can show sign-in activity)
     * API: POST https://api.dropboxapi.com/2/team/devices/list_team_devices
     * Required scope: sessions.list
     * 
     * @return JSON response with device information
     */
    public String listTeamDevices() {
        String requestBody = "{\"include_web_sessions\": true, \"include_desktop_clients\": true, \"include_mobile_clients\": true}";
        return makeApiCall(DropboxConfig.TEAM_DEVICES_LIST_URL, requestBody);
    }
    
    /**
     * Make an authenticated API call to Dropbox
     * 
     * @param apiUrl The API endpoint URL
     * @param requestBody The JSON request body (can be null for empty body)
     * @return API response as string
     */
    private String makeApiCall(String apiUrl, String requestBody) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(apiUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);
            connection.setRequestProperty("Content-Type", "application/json");
            
            // Send request body if provided
            if (requestBody != null && !requestBody.isEmpty()) {
                connection.setDoOutput(true);
                OutputStream outputStream = connection.getOutputStream();
                outputStream.write(requestBody.getBytes("UTF-8"));
                outputStream.flush();
                outputStream.close();
            }
            // If requestBody is null, don't send any body (some APIs like team/get_info require this)
            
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
                return response.toString();
            } else {
                // Read error response
                BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(connection.getErrorStream())
                );
                StringBuilder errorResponse = new StringBuilder();
                String errorLine;
                while ((errorLine = errorReader.readLine()) != null) {
                    errorResponse.append(errorLine);
                }
                errorReader.close();
                throw new RuntimeException("API call failed. Response code: " + 
                    responseCode + ", Error: " + errorResponse.toString());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error making API call to " + apiUrl + ": " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
    
    /**
     * Format JSON string for better readability (simple formatting)
     * 
     * @param json JSON string to format
     * @return Formatted JSON string
     */
    public static String formatJson(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        
        StringBuilder formatted = new StringBuilder();
        int indentLevel = 0;
        boolean inQuotes = false;
        
        for (int i = 0; i < json.length(); i++) {
            char currentChar = json.charAt(i);
            
            if (currentChar == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            }
            
            if (!inQuotes) {
                if (currentChar == '{' || currentChar == '[') {
                    formatted.append(currentChar);
                    formatted.append('\n');
                    indentLevel++;
                    appendIndent(formatted, indentLevel);
                } else if (currentChar == '}' || currentChar == ']') {
                    formatted.append('\n');
                    indentLevel--;
                    appendIndent(formatted, indentLevel);
                    formatted.append(currentChar);
                } else if (currentChar == ',') {
                    formatted.append(currentChar);
                    formatted.append('\n');
                    appendIndent(formatted, indentLevel);
                } else if (currentChar == ':') {
                    formatted.append(currentChar);
                    formatted.append(' ');
                } else if (currentChar != ' ' && currentChar != '\n' && currentChar != '\r') {
                    formatted.append(currentChar);
                }
            } else {
                formatted.append(currentChar);
            }
        }
        
        return formatted.toString();
    }
    
    /**
     * Helper method to append indentation
     * 
     * @param sb StringBuilder to append to
     * @param level Indentation level
     */
    private static void appendIndent(StringBuilder sb, int level) {
        for (int i = 0; i < level; i++) {
            sb.append("  ");
        }
    }
}
