package tbms.gui.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import tbms.DbConnection;

import java.io.*;
import java.net.URL;
import java.sql.Connection;
import java.util.*;

public class LoginController implements Initializable {

    private static final Map<String, String> SERVER_DSN = new LinkedHashMap<>();
    private static final Map<String, String> SERVER_TRUSTSTORE = new LinkedHashMap<>();
    private static final String TRUSTSTORE_PASSWORD = "trustpass";
    private static final String CLIENTS_DIR = "certs/clients";

    static {
        SERVER_DSN.put("SA - 127.0.0.1:3306", "resources/dsn_sa.properties");
        SERVER_DSN.put("SB - 127.0.0.1:3307", "resources/dsn_sb.properties");
        SERVER_TRUSTSTORE.put("SA - 127.0.0.1:3306", "certs/clients/tbms_sa.truststore.jks");
        SERVER_TRUSTSTORE.put("SB - 127.0.0.1:3307", "certs/clients/tbms_sb.truststore.jks");
    }

    @FXML private ComboBox<String>  comboServer;
    @FXML private ComboBox<String>  comboClient;
    @FXML private TextField         fieldKeystorePath;
    @FXML private PasswordField     fieldKeystorePassword;
    @FXML private Label             labelTruststore;
    @FXML private Label             labelLoginStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        comboServer.setItems(FXCollections.observableArrayList(SERVER_DSN.keySet()));
        comboServer.getSelectionModel().selectFirst();
        // populate clients list from certs/clients
        List<String> clients = discoverClients();
        comboClient.setItems(FXCollections.observableArrayList(clients));
        if (!clients.isEmpty()) comboClient.getSelectionModel().selectFirst();

        updateTruststoreLabel();
        comboServer.setOnAction(e -> {
            updateTruststoreLabel();
            autoSelectKeystore();
        });
        comboClient.setOnAction(e -> autoSelectKeystore());
        autoSelectKeystore();
    }

    private void updateTruststoreLabel() {
        String selected = comboServer.getValue();
        if (selected != null) {
            labelTruststore.setText(SERVER_TRUSTSTORE.getOrDefault(selected, "unknown"));
        }
    }

    private List<String> discoverClients() {
        File dir = new File(CLIENTS_DIR);
        if (!dir.isDirectory()) return Collections.emptyList();
        String[] names = dir.list((current, name) -> new File(current, name).isDirectory());
        if (names == null) return Collections.emptyList();
        Arrays.sort(names);
        return Arrays.asList(names);
    }

    private void autoSelectKeystore() {
        String server = comboServer.getValue();
        String client = comboClient.getValue();
        if (server == null || client == null) return;
        String clientDir = CLIENTS_DIR + "/" + client;
        // prefer a keystore matching the server: look for -sa or -sb suffixes
        String preferred = server.contains("SA") ? (client + "-sa.keystore.p12") : (client + "-sb.keystore.p12");
        File fPreferred = new File(clientDir, preferred);
        if (fPreferred.isFile()) {
            fieldKeystorePath.setText(fPreferred.getAbsolutePath());
            return;
        }
        // fallbacks: client.keystore.p12 or any .keystore.p12 in client dir
        File fDefault = new File(clientDir, client + ".keystore.p12");
        if (fDefault.isFile()) {
            fieldKeystorePath.setText(fDefault.getAbsolutePath());
            return;
        }
        File[] choices = new File(clientDir).listFiles((d, name) -> name.toLowerCase().endsWith(".keystore.p12") || name.toLowerCase().endsWith(".p12") || name.toLowerCase().endsWith(".pfx"));
        if (choices != null && choices.length > 0) {
            fieldKeystorePath.setText(choices[0].getAbsolutePath());
            return;
        }
        // nothing found
        fieldKeystorePath.setText("");
    }

    private String resolveServerSpecificKeystore(String server, String selectedKeystorePath) {
        if (selectedKeystorePath == null || selectedKeystorePath.isEmpty() || server == null) {
            return selectedKeystorePath;
        }

        File selected = new File(selectedKeystorePath);
        String name = selected.getName().toLowerCase(Locale.ROOT);

        String suffix = server.contains("SA") ? "-sa.keystore.p12" : "-sb.keystore.p12";
        if (name.endsWith(suffix)) {
            return selectedKeystorePath;
        }

        String base = selected.getName();
        if (base.toLowerCase(Locale.ROOT).endsWith(".keystore.p12")) {
            base = base.substring(0, base.length() - ".keystore.p12".length());
        } else if (base.toLowerCase(Locale.ROOT).endsWith(".p12")) {
            base = base.substring(0, base.length() - ".p12".length());
        } else if (base.toLowerCase(Locale.ROOT).endsWith(".pfx")) {
            base = base.substring(0, base.length() - ".pfx".length());
        }
        if (base.endsWith("-sa") || base.endsWith("-sb")) {
            base = base.substring(0, base.length() - 3);
        }

        File sibling = new File(selected.getParentFile(), base + suffix);
        if (sibling.isFile()) {
            return sibling.getAbsolutePath();
        }
        return selectedKeystorePath;
    }

    @FXML
    private void browseKeystore() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Select Client Keystore");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PKCS12 Keystore", "*.p12", "*.pfx"));
        File f = fc.showOpenDialog(null);
        if (f != null) fieldKeystorePath.setText(f.getAbsolutePath());
    }

    @FXML
    private void handleConnect() {
        String server        = comboServer.getValue();
        String keystorePath  = fieldKeystorePath.getText().trim();
        String resolvedKeystorePath = resolveServerSpecificKeystore(server, keystorePath);
        String keystorePass  = fieldKeystorePassword.getText();
        String truststorePath = SERVER_TRUSTSTORE.get(server);
        String dsnPath       = SERVER_DSN.get(server);

        if (server == null || keystorePath.isEmpty()) {
            labelLoginStatus.setText("Please select a server and keystore.");
            return;
        }

        File keystoreFile = new File(resolvedKeystorePath);
        if (!keystoreFile.isFile()) {
            labelLoginStatus.setText("Please select the client keystore file, not a folder.");
            return;
        }

        if (!resolvedKeystorePath.equals(keystorePath)) {
            fieldKeystorePath.setText(resolvedKeystorePath);
        }

        try {
            Connection con = DbConnection.getConnectionWithSSL(
                dsnPath, resolvedKeystorePath, keystorePass,
                truststorePath, TRUSTSTORE_PASSWORD);

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/tbms/gui/view/main.fxml"));
            Scene scene = new Scene(loader.load(), 1024, 700);
            MainController ctrl = loader.getController();
            ctrl.setConnection(con);
            ctrl.setDsnPath(dsnPath);

            Stage stage = (Stage) comboServer.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("TBMS - Connected to " + server);

        } catch (Exception e) {
            labelLoginStatus.setText("Connection failed: " + e.getMessage());
        }
    }
}