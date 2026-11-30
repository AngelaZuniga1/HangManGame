module com.example.hangmangame {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.hangmangame to javafx.fxml;
    exports com.example.hangmangame;
    exports com.example.hangmangame.controller;

    opens com.example.hangmangame.controller to javafx.fxml, org.junit.platform.commons;
}