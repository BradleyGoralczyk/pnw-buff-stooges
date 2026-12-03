module edu.pnw.buffstooges {
    requires javafx.controls;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires java.desktop;

    exports edu.pnw.buffstooges;
    opens edu.pnw.buffstooges.model to com.fasterxml.jackson.databind;
}
