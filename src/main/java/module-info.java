module me.oscaranaya.legalrecordsmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires org.apache.logging.log4j;
    requires de.siegmar.fastcsv;
    requires org.apache.pdfbox;
    requires java.desktop;
    requires jasypt;

    opens me.oscaranaya.legalrecordsmanager to javafx.fxml;
    exports me.oscaranaya.legalrecordsmanager;
    exports me.oscaranaya.legalrecordsmanager.controllers;
    opens me.oscaranaya.legalrecordsmanager.controllers to javafx.fxml;
    exports me.oscaranaya.legalrecordsmanager.templates;
    opens me.oscaranaya.legalrecordsmanager.templates to javafx.fxml;
    exports me.oscaranaya.legalrecordsmanager.utils;
    opens me.oscaranaya.legalrecordsmanager.utils to javafx.fxml;
    exports me.oscaranaya.legalrecordsmanager.models;
    opens me.oscaranaya.legalrecordsmanager.models to javafx.fxml;
}