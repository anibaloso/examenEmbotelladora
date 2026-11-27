module divas.pruebaexamen {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
//    requires divas.pruebaexamen;

    opens divas.pruebaexamen.modelo to javafx.base;
    opens divas.pruebaexamen.controller to javafx.fxml;
    exports divas.pruebaexamen;
}