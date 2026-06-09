package tbms;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DbConnection {
    public static Connection getConnection(String propertiesPath)
            throws IOException, SQLException, ClassNotFoundException {
        Properties props = new Properties();
        try (InputStream fis = openPropertiesStream(propertiesPath)) {
            props.load(fis);
        }
        String driver = props.getProperty("jdbc.driver");
        String url = props.getProperty("jdbc.url");
        String username = props.getProperty("jdbc.username");
        String password = props.getProperty("jdbc.password");

        Class.forName(driver);
        return DriverManager.getConnection(url, username, password);
    }

    public static Connection getConnectionWithSSL(
            String propertiesPath, String keystorePath,
            String keystorePassword, String truststorePath,
            String truststorePassword)
            throws IOException, SQLException, ClassNotFoundException {

        Properties props = new Properties();
        try (InputStream fis = openPropertiesStream(propertiesPath)) {
            props.load(fis);
        }

        System.setProperty("javax.net.ssl.keyStore",         keystorePath);
        System.setProperty("javax.net.ssl.keyStorePassword", keystorePassword);
        System.setProperty("javax.net.ssl.keyStoreType",     "PKCS12");
        System.setProperty("javax.net.ssl.trustStore",         truststorePath);
        System.setProperty("javax.net.ssl.trustStorePassword", truststorePassword);
        System.setProperty("javax.net.ssl.trustStoreType",     "PKCS12");

        String driver   = props.getProperty("jdbc.driver");
        String baseUrl  = props.getProperty("jdbc.url");
        String sslUrl   = normalizeSslUrl(baseUrl);
        String username = props.getProperty("jdbc.username");
        String password = props.getProperty("jdbc.password");

        Class.forName(driver);
        return DriverManager.getConnection(sslUrl, username, password);
    }

    private static InputStream openPropertiesStream(String propertiesPath) throws IOException {
        InputStream classpathStream = DbConnection.class.getClassLoader().getResourceAsStream(propertiesPath);
        if (classpathStream != null) {
            return classpathStream;
        }

        File directFile = new File(propertiesPath);
        if (directFile.isFile()) {
            return new FileInputStream(directFile);
        }

        File baseDir = new File(DbConnection.class.getProtectionDomain().getCodeSource().getLocation().getPath()).getParentFile();
        if (baseDir != null) {
            File jarRelativeFile = new File(baseDir, propertiesPath);
            if (jarRelativeFile.isFile()) {
                return new FileInputStream(jarRelativeFile);
            }
        }

        throw new IOException("Could not find properties file: " + propertiesPath);
    }

    private static String normalizeSslUrl(String baseUrl) {
        if (baseUrl.contains("sslMode=")) {
            return baseUrl;
        }
        if (baseUrl.contains("useSSL=false")) {
            return baseUrl.replace("useSSL=false", "sslMode=REQUIRED");
        }
        if (baseUrl.contains("?")) {
            return baseUrl + "&sslMode=REQUIRED";
        }
        return baseUrl + "?sslMode=REQUIRED";
    }
}