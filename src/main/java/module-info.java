module cl.duoc.ctrlaltreparar {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    exports cl.duoc.ctrlaltreparar;
    opens cl.duoc.ctrlaltreparar.controller to javafx.fxml;
}
