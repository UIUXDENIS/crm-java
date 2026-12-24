module crm {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // Exportăm pachetele principale
    exports crm;
    exports crm.controllers;
    exports crm.models;
    exports crm.dao;
    exports crm.services;
    exports crm.database;
    exports crm.utils;

    // Permitem accesul FXML la controlere
    opens crm to javafx.fxml;
    opens crm.controllers to javafx.fxml;
    opens crm.models to javafx.base;
}
