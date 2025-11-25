module com.vku.ebanking.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.rmi;
    requires com.google.gson;
    
    opens com.vku.ebanking.client to javafx.fxml;
    opens com.vku.ebanking.client.controller to javafx.fxml;
    opens com.vku.ebanking.common to com.google.gson;
    
    exports com.vku.ebanking.client;
    exports com.vku.ebanking.client.controller;
    exports com.vku.ebanking.common;
}
