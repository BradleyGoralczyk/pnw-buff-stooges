package edu.pnw.buffstooges;

import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.service.ProfileService;
import edu.pnw.buffstooges.storage.ProfileStore;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** JavaFX entry point for local profile selection and management. */
public class BuffStoogesApplication extends Application {
    private final ProfileService profileService = new ProfileService(new ProfileStore());
    private final List<Profile> profiles = new ArrayList<>();
    private Stage stage;
    private Profile activeProfile;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Buff Stooges");
        try {
            profiles.addAll(profileService.listProfiles());
            showProfilePicker();
        } catch (IOException exception) {
            showStorageError("Profiles could not be loaded", exception);
            stage.setScene(new Scene(new VBox(new Label("Close and check the profile data folder.")), 420, 160));
            stage.show();
        }
    }

    private void showProfilePicker() {
        Label heading = new Label("Choose a profile");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label hint = new Label(profiles.isEmpty()
                ? "Create a profile to get started. Each profile has separate local data."
                : "Select a profile to continue, or create a new one.");

        ListView<Profile> list = new ListView<>(FXCollections.observableArrayList(profiles));
        list.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Profile profile, boolean empty) {
                super.updateItem(profile, empty);
                setText(empty || profile == null ? null : profile.getName());
            }
        });
        list.setPrefHeight(220);

        Button select = new Button("Use Profile");
        Button create = new Button("Create Profile");
        Button edit = new Button("Edit");
        Button delete = new Button("Delete");
        select.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
        edit.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
        select.setDefaultButton(true);
        select.setOnAction(event -> {
            Profile selected = list.getSelectionModel().getSelectedItem();
            try {
                activeProfile = profileService.selectProfile(selected.getId()).orElse(null);
                if (activeProfile == null) {
                    showMessage(Alert.AlertType.WARNING, "Profile unavailable", "This profile no longer exists.");
                    showProfilePicker();
                } else {
                    showActiveProfile();
                }
            } catch (IOException exception) {
                showStorageError("Profile could not be selected", exception);
            }
        });
        create.setOnAction(event -> showProfileForm(null));
        edit.setOnAction(event -> showProfileForm(list.getSelectionModel().getSelectedItem()));
        delete.setOnAction(event -> deleteProfile(list.getSelectionModel().getSelectedItem()));
        list.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && list.getSelectionModel().getSelectedItem() != null) {
                select.fire();
            }
        });

        HBox actions = new HBox(10, select, create, edit, delete);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(14, heading, hint, list, actions);
        content.setPadding(new Insets(28));
        stage.setScene(new Scene(content, 560, 410));
        stage.show();
    }

    private void showProfileForm(Profile existing) {
        boolean editing = existing != null;
        Label heading = new Label(editing ? "Edit Profile" : "Create Profile");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        TextField name = new TextField(editing ? existing.getName() : "");
        name.setPromptText("Name");
        ComboBox<Profile.Sex> sex = new ComboBox<>(FXCollections.observableArrayList(Profile.Sex.values()));
        sex.setValue(editing ? existing.getSex() : null);
        sex.setPromptText("Choose sex");
        ComboBox<Profile.UnitPreference> units = new ComboBox<>(
                FXCollections.observableArrayList(Profile.UnitPreference.values()));
        units.setValue(editing ? existing.getPreferredUnits() : Profile.UnitPreference.IMPERIAL);
        TextField height = new TextField(editing ? Double.toString(existing.getHeight()) : "");
        TextField weight = new TextField(editing ? Double.toString(existing.getWeight()) : "");
        height.setPromptText(units.getValue() == Profile.UnitPreference.METRIC ? "centimeters" : "inches");
        weight.setPromptText(units.getValue() == Profile.UnitPreference.METRIC ? "kilograms" : "pounds");
        units.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                height.setPromptText(newValue == Profile.UnitPreference.METRIC ? "centimeters" : "inches");
                weight.setPromptText(newValue == Profile.UnitPreference.METRIC ? "kilograms" : "pounds");
                if (editing && oldValue != null && oldValue != newValue) {
                    convertField(height, oldValue, newValue, true);
                    convertField(weight, oldValue, newValue, false);
                }
            }
        });

        GridPane fields = new GridPane();
        fields.setHgap(14);
        fields.setVgap(12);
        fields.addRow(0, new Label("Name"), name);
        fields.addRow(1, new Label("Sex"), sex);
        fields.addRow(2, new Label("Preferred units"), units);
        fields.addRow(3, new Label("Height"), height);
        fields.addRow(4, new Label("Weight"), weight);
        Button save = new Button(editing ? "Save Changes" : "Create Profile");
        Button cancel = new Button("Cancel");
        save.setDefaultButton(true);
        save.setOnAction(event -> {
            try {
                double parsedHeight = ProfileService.parsePositiveMeasurement(height.getText(), "Height");
                double parsedWeight = ProfileService.parsePositiveMeasurement(weight.getText(), "Weight");
                Profile saved = editing
                        ? profileService.updateProfile(existing.getId(), name.getText(), sex.getValue(),
                                parsedHeight, parsedWeight, units.getValue())
                        : profileService.createProfile(name.getText(), sex.getValue(), parsedHeight,
                                parsedWeight, units.getValue());
                if (editing) {
                    profiles.set(profiles.indexOf(existing), saved);
                    if (activeProfile != null && activeProfile.getId().equals(saved.getId())) activeProfile = saved;
                    showProfilePicker();
                } else {
                    profiles.add(saved);
                    activeProfile = saved;
                    showActiveProfile();
                }
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Check profile details", exception.getMessage());
            } catch (IOException exception) {
                showStorageError("Profile could not be saved", exception);
            }
        });
        cancel.setOnAction(event -> showProfilePicker());
        HBox actions = new HBox(10, save, cancel);
        VBox content = new VBox(20, heading, fields, actions);
        content.setPadding(new Insets(30));
        stage.setScene(new Scene(content, 500, 390));
    }

    private void showActiveProfile() {
        Profile profile = activeProfile;
        Label heading = new Label("Welcome, " + profile.getName());
        heading.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
        String measurement = profile.getPreferredUnits() == Profile.UnitPreference.METRIC
                ? String.format("Height: %.1f cm   |   Weight: %.1f kg", profile.getHeight(), profile.getWeight())
                : String.format("Height: %.1f in   |   Weight: %.1f lb", profile.getHeight(), profile.getWeight());
        Label details = new Label(profile.getSex() + "   |   " + profile.getPreferredUnits() + "\n" + measurement);
        details.setStyle("-fx-font-size: 15px;");
        Label note = new Label("Profile data is stored locally and kept separate from other profiles.");
        Button edit = new Button("Edit Profile");
        Button switchProfile = new Button("Switch Profile");
        edit.setOnAction(event -> showProfileForm(profile));
        switchProfile.setOnAction(event -> {
            activeProfile = null;
            showProfilePicker();
        });
        VBox content = new VBox(18, heading, details, note, new HBox(10, edit, switchProfile));
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(36));
        stage.setScene(new Scene(content, 560, 300));
    }

    private void deleteProfile(Profile profile) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + profile.getName() + " and all workout and food data owned by this profile?",
                ButtonType.CANCEL, ButtonType.OK);
        confirm.setTitle("Delete Profile");
        confirm.setHeaderText("This cannot be undone.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                profileService.deleteProfile(profile.getId());
                profiles.remove(profile);
                if (activeProfile != null && activeProfile.getId().equals(profile.getId())) activeProfile = null;
                showProfilePicker();
            } catch (IOException exception) {
                showStorageError("Profile could not be deleted", exception);
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Profile unavailable", exception.getMessage());
                showProfilePicker();
            }
        }
    }

    private static void convertField(TextField field, Profile.UnitPreference from,
                                     Profile.UnitPreference to, boolean isHeight) {
        try {
            double value = Double.parseDouble(field.getText().trim());
            double converted = isHeight
                    ? ProfileService.convertHeight(value, from, to)
                    : ProfileService.convertWeight(value, from, to);
            field.setText(String.format(Locale.ROOT, "%.1f", converted));
        } catch (NumberFormatException ignored) {
            // Keep invalid text visible so the save action can report the field to the user.
        }
    }

    private void showStorageError(String title, Exception exception) {
        showMessage(Alert.AlertType.ERROR, title,
                exception.getMessage() == null ? "Check the local application data folder." : exception.getMessage());
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
