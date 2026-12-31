module com.mydisciples2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.desktop;   // для ImageStubGenerator (BufferedImage, ImageIO)
    requires javafx.swing;

    opens com.mydisciples2.view to javafx.fxml;
    exports com.mydisciples2;
}