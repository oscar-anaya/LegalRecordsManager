package me.oscaranaya.legalrecordsmanager.models;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.properties.EncryptableProperties;
import java.io.InputStream;
import java.util.Properties;

/**
 * Full User model for 2026 Legal Records Manager.
 * Loads firm-wide settings and user-specific credentials/contact info.
 */
public class User {
    private String username;
    private String fullName;
    private String encryptedPassword;
    private String phone;
    private String lawftyEmail;
    private String lmlawEmail;

    // Global Firm Data (Matched to app_settings.properties keys)
    private String lawftyAddress;
    private String lawftyMailing;
    private String lawftyFax;
    private String lmlawAddress;
    private String lmlawMailing;
    private String lmlawFax;

    private String defaultSavePath;
    private static final String MASTER_KEY = "RomaineTheBest_2026!";

    public User(String username) {
        this.username = username.toLowerCase();
        loadUserData();
    }

    private void loadUserData() {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        encryptor.setPassword(MASTER_KEY);
        encryptor.setAlgorithm("PBEWithMD5AndTripleDES");

        // Use EncryptableProperties to handle the ENC() values for passwords
        Properties props = new EncryptableProperties(encryptor);
        try (InputStream is = getClass().getResourceAsStream("/config/app_settings.properties")) {
            if (is == null) {
                System.err.println("CRITICAL: Property file not found at /config/app_settings.properties");
                return;
            }
            props.load(is);

            // 1. Load User-Specific Data (Pre-fixed with username)
            this.fullName = props.getProperty(username + ".fullname");
            this.encryptedPassword = props.getProperty(username + ".password");
            this.phone = props.getProperty(username + ".phone");
            this.lawftyEmail = props.getProperty(username + ".lawfty.email");
            this.lmlawEmail = props.getProperty(username + ".lmlaw.email");

            // 2. Load Global Firm Data (Exact matches to your file keys)
            this.lawftyAddress = props.getProperty("lawfty.physicaladdress");
            this.lawftyMailing = props.getProperty("lawfty.mailingaddress");
            this.lawftyFax     = props.getProperty("lawfty.fax");

            this.lmlawAddress  = props.getProperty("lmlaw.physicaladdress");
            this.lmlawMailing  = props.getProperty("lmlaw.mailingaddress");
            this.lmlawFax      = props.getProperty("lmlaw.fax");

        } catch (Exception e) {
            System.err.println("Error loading config for user " + username + ": " + e.getMessage());
        }
    }

    /**
     * Authenticates the user. Jasypt automatically decrypts the password
     * from the properties file, so we compare raw input to the decrypted string.
     */
    public boolean authenticate(String inputPassword) {
        return encryptedPassword != null && encryptedPassword.equals(inputPassword);
    }

    // --- GETTERS & SETTERS ---
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getLawftyEmail() { return lawftyEmail; }
    public String getLMLawEmail() { return lmlawEmail; }

    public String getLawftyAddress() { return lawftyAddress; }
    public String getLawftyMailing() { return lawftyMailing; }
    public String getLawftyFax() { return lawftyFax; }

    public String getLMLawAddress() { return lmlawAddress; }
    public String getLMLawMailing() { return lmlawMailing; }
    public String getLMLawFax() { return lmlawFax; }

    public String getDefaultSavePath() { return defaultSavePath; }
    public void setDefaultSavePath(String path) { this.defaultSavePath = path; }
}