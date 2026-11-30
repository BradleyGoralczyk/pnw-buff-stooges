package edu.pnw.buffstooges;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Small JavaFX startup example for the Buff Stooges project. */
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        Label greeting = new Label("Hello World!");
        Button okButton = new Button("OK");
        okButton.setOnAction(event -> stage.close());

        VBox content = new VBox(12, greeting, okButton);
        content.setAlignment(Pos.CENTER);

        stage.setTitle("Buff Stooges");
        stage.setScene(new Scene(content, 360, 200));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
