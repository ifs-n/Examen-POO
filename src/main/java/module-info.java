module cl.duoc.tecnorescate {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.tecnorescate.controller to javafx.fxml;
    opens cl.duoc.tecnorescate.model to javafx.base;

    exports cl.duoc.tecnorescate.controller;
    exports cl.duoc.tecnorescate.app;
    opens cl.duoc.tecnorescate.app to javafx.fxml, javafx.graphics;
}