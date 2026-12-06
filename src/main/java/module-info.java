module cl.duoc.tecnorescate {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.tecnorescate to javafx.fxml;
    exports cl.duoc.tecnorescate;
}