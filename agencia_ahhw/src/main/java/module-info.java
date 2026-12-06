module cl.duoc.agencia_ahhw {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.agencia_ahhw to javafx.fxml;
    opens cl.duoc.agencia_ahhw.controller to javafx.fxml;

    exports cl.duoc.agencia_ahhw;
}