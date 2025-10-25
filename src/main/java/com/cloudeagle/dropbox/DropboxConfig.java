package com.cloudeagle.dropbox;

/**
 * Configuration class for Dropbox OAuth2 credentials and endpoints
 */
public class DropboxConfig {
    
    // OAuth2 Endpoints
    public static final String AUTH_URL = "https://www.dropbox.com/oauth2/authorize";
    public static final String TOKEN_URL = "https://api.dropboxapi.com/oauth2/token";
    
    // OAuth2 Credentials (Replace these with your actual credentials from Dropbox App Console)
    public static final String CLIENT_ID = "bl5k42tyn1s2tya";
    public static final String CLIENT_SECRET = "pn75h2zexm3xheu";
    public static final String REDIRECT_URI = "http://localhost:8080/callback";
    
    // API Endpoints
    public static final String TEAM_INFO_URL = "https://api.dropboxapi.com/2/team/get_info";
    public static final String TEAM_MEMBERS_LIST_URL = "https://api.dropboxapi.com/2/team/members/list_v2";
    public static final String TEAM_DEVICES_LIST_URL = "https://api.dropboxapi.com/2/team/devices/list_team_devices";
    
    // Required Scopes for Dropbox Business APIs
    public static final String REQUIRED_SCOPES = "team_info.read members.read sessions.list";
    
}
