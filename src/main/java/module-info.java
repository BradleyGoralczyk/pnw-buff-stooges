module edu.pnw.buffstooges {
    requires javafx.controls;
    requires com.fasterxml.jackson.databind;

    exports edu.pnw.buffstooges;
    opens edu.pnw.buffstooges.model to com.fasterxml.jackson.databind;
}
