module me.oscaranaya.legalrecordsmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.github.librepdf.openpdf;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires org.apache.logging.log4j;
    requires de.siegmar.fastcsv;


    opens me.oscaranaya.legalrecordsmanager to javafx.fxml;
    exports me.oscaranaya.legalrecordsmanager;
}