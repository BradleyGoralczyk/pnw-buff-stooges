package edu.pnw.buffstooges;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import edu.pnw.buffstooges.model.CardioEntry;
import edu.pnw.buffstooges.model.Exercise;
import edu.pnw.buffstooges.model.FoodEntry;
import edu.pnw.buffstooges.model.LiftingSet;
import edu.pnw.buffstooges.model.NotificationPreference;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.model.WorkoutPlan;
import edu.pnw.buffstooges.model.WorkoutSession;
import edu.pnw.buffstooges.model.WorkoutSession.SessionType;
import edu.pnw.buffstooges.service.BmiCalculator;
import edu.pnw.buffstooges.service.CalorieTargetService;
import edu.pnw.buffstooges.service.DashboardService;
import edu.pnw.buffstooges.service.DashboardSnapshot;
import edu.pnw.buffstooges.service.ExerciseService;
import edu.pnw.buffstooges.service.FoodEntryService;
import edu.pnw.buffstooges.service.HydrationReminderSchedule;
import edu.pnw.buffstooges.service.MuscleGroupHistoryService;
import edu.pnw.buffstooges.service.MuscleGroupHistoryService.BodyCategory;
import edu.pnw.buffstooges.service.MuscleGroupHistoryService.DateFilter;
import edu.pnw.buffstooges.service.MuscleGroupHistoryService.SortOrder;
import edu.pnw.buffstooges.service.ProfileService;
import edu.pnw.buffstooges.service.ProteinRangeCalculator;
import edu.pnw.buffstooges.service.RestTimer;
import edu.pnw.buffstooges.service.WorkoutCalendarService;
import edu.pnw.buffstooges.service.WorkoutNotifier;
import edu.pnw.buffstooges.service.WorkoutPlanService;
import edu.pnw.buffstooges.service.WorkoutService;
import edu.pnw.buffstooges.storage.ProfileStore;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.util.Duration;

/** JavaFX entry point for local profile selection and management. */
public class BuffStoogesApplication extends Application {
    private final ProfileStore profileStore = new ProfileStore();
    private final ProfileService profileService = new ProfileService(profileStore);
    private final ExerciseService exerciseService = new ExerciseService();
    private final WorkoutService workoutService = new WorkoutService(profileStore);
    private final WorkoutPlanService workoutPlanService = new WorkoutPlanService(profileStore);
    private final FoodEntryService foodEntryService = new FoodEntryService(profileStore);
    private final CalorieTargetService calorieTargetService = new CalorieTargetService(profileStore);
    private final DashboardService dashboardService = new DashboardService(calorieTargetService);
    private final WorkoutCalendarService workoutCalendarService = new WorkoutCalendarService();
    private final MuscleGroupHistoryService muscleGroupHistoryService = new MuscleGroupHistoryService();
    private final List<Profile> profiles = new ArrayList<>();
    private Stage stage;
    private Profile activeProfile;
    private WorkoutNotifier workoutNotifier;
    private Timeline workoutAlertClock;
    private final RestTimer restTimer = new RestTimer();
    private final HydrationReminderSchedule hydrationReminderSchedule = new HydrationReminderSchedule();
    private java.util.UUID alertSessionId;
    private Label restTimerDisplay;

    private record WorkoutPlanDialogResult(String name, List<String> exerciseNames) {
    }

    private record ExercisePlanChoice(UUID planId, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private record WorkoutPlanChoice(String label, WorkoutPlan plan) {
        @Override
        public String toString() {
            return label;
        }
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        this.workoutNotifier = new WorkoutNotifier(stage);
        workoutAlertClock = new Timeline(new KeyFrame(Duration.seconds(1), event -> tickWorkoutAlerts()));
        workoutAlertClock.setCycleCount(Timeline.INDEFINITE);
        workoutAlertClock.play();
        stage.setTitle("Buff Stooges");
        try {
            profiles.addAll(profileService.listProfiles());
            showProfilePicker();
        } catch (IOException exception) {
            showStorageError("Profiles could not be loaded", exception);
            setThemedScene(new Scene(new VBox(new Label("Close and check the profile data folder.")), 420, 160));
        }
    }

    private void setThemedScene(Scene scene) {
        scene.getStylesheets().add(getClass().getResource("/app.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    private VBox createSidebar(String activeSection) {
        Label brand = new Label("Buff Stooges");
        brand.getStyleClass().add("brand");
        Label profileName = new Label(activeProfile == null ? "Find your fuel" : activeProfile.getName());
        profileName.getStyleClass().add("profile-subtitle");
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(22, 16, 22, 16));
        sidebar.setPrefWidth(210);

        java.util.function.Function<String, Button> navButton = label -> {
            Button button = new Button(label);
            button.getStyleClass().addAll("nav-button");
            if (label.equals(activeSection)) button.getStyleClass().add("nav-button-active");
            return button;
        };

        Button home = navButton.apply("Home");
        Button discovery = navButton.apply("Discovery");
        Button streak = navButton.apply("Streak");
        Button dailyCalories = navButton.apply("Daily Calories");
        home.setOnAction(event -> showActiveProfile());
        discovery.setOnAction(event -> showExerciseLibrary());
        streak.setOnAction(event -> showMuscleGroups());
        dailyCalories.setOnAction(event -> showFoodLog());

        Label library = new Label("Library");
        library.getStyleClass().add("sidebar-section");
        Button createRoutine = navButton.apply("Create Plan / Routine");
        Button workoutPlans = navButton.apply("Workout Plans");
        Button workouts = navButton.apply("Your Workouts");
        Button settings = navButton.apply("Settings");
        createRoutine.setOnAction(event -> showWorkoutPlans());
        workoutPlans.setOnAction(event -> showWorkoutPlans());
        workouts.setOnAction(event -> showWorkouts());
        settings.setOnAction(event -> showProfileForm(activeProfile));

        Label help = new Label("Profiles");
        help.getStyleClass().add("sidebar-section");
        Button switchProfile = navButton.apply("Switch Profile");
        switchProfile.setOnAction(event -> {
            activeProfile = null;
            showProfilePicker();
        });

        sidebar.getChildren().addAll(brand, profileName, home, discovery, streak, dailyCalories,
                library, createRoutine, workoutPlans, workouts, settings, help, switchProfile);
        return sidebar;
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
        Button export = new Button("Export");
        Button importProfile = new Button("Import");
        select.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
        edit.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
        export.disableProperty().bind(list.getSelectionModel().selectedItemProperty().isNull());
        select.setDefaultButton(true);
        select.setOnAction(event -> {
            Profile selected = list.getSelectionModel().getSelectedItem();
            try {
                activeProfile = profileService.selectProfile(selected.getId()).orElse(null);
                if (activeProfile == null) {
                    showMessage(Alert.AlertType.WARNING, "Profile unavailable", "This profile no longer exists.");
                    showProfilePicker();
                } else {
                    refreshWorkoutAlerts();
                    showActiveProfile();
                }
            } catch (IOException exception) {
                showStorageError("Profile could not be selected", exception);
            }
        });
        create.setOnAction(event -> showProfileForm(null));
        edit.setOnAction(event -> showProfileForm(list.getSelectionModel().getSelectedItem()));
        delete.setOnAction(event -> deleteProfile(list.getSelectionModel().getSelectedItem()));
        export.setOnAction(event -> exportProfile(list.getSelectionModel().getSelectedItem()));
        importProfile.setOnAction(event -> importProfile());
        list.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && list.getSelectionModel().getSelectedItem() != null) {
                select.fire();
            }
        });

        HBox actions = new HBox(10, select, create, edit, delete, export, importProfile);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(14, heading, hint, list, actions);
        content.setPadding(new Insets(28));
        setThemedScene(new Scene(content, 560, 410));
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
        TextField height = new TextField(editing
                ? formatMeasurement(ProfileService.convertHeight(existing.getHeightCentimeters(),
                        Profile.UnitPreference.METRIC, existing.getPreferredUnits())) : "");
        TextField weight = new TextField(editing
                ? formatMeasurement(ProfileService.convertWeight(existing.getWeightKilograms(),
                        Profile.UnitPreference.METRIC, existing.getPreferredUnits())) : "");
        TextField lowerCalorieTarget = new TextField(editing && existing.getLowerCalorieTarget().signum() != 0
                ? existing.getLowerCalorieTarget().toPlainString() : "");
        lowerCalorieTarget.setPromptText("kcal (blank or 0 = off)");
        TextField upperCalorieTarget = new TextField(editing && existing.getUpperCalorieTarget().signum() != 0
                ? existing.getUpperCalorieTarget().toPlainString() : "");
        upperCalorieTarget.setPromptText("kcal (blank or 0 = off)");
        ComboBox<NotificationPreference> notificationPreference = new ComboBox<>(
                FXCollections.observableArrayList(NotificationPreference.values()));
        notificationPreference.setValue(editing
                ? existing.getNotificationPreference() : NotificationPreference.DESKTOP);
        TextField hydrationInterval = new TextField(editing
                ? Integer.toString(existing.getHydrationReminderIntervalMinutes()) : "20");
        hydrationInterval.setPromptText("minutes between reminders");
        boolean[] editedMeasurements = {false, false};
        boolean[] convertingForDisplay = {false};
        height.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!convertingForDisplay[0]) editedMeasurements[0] = true;
        });
        weight.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!convertingForDisplay[0]) editedMeasurements[1] = true;
        });
        height.setPromptText(units.getValue() == Profile.UnitPreference.METRIC ? "centimeters" : "inches");
        weight.setPromptText(units.getValue() == Profile.UnitPreference.METRIC ? "kilograms" : "pounds");
        units.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                height.setPromptText(newValue == Profile.UnitPreference.METRIC ? "centimeters" : "inches");
                weight.setPromptText(newValue == Profile.UnitPreference.METRIC ? "kilograms" : "pounds");
                if (editing && oldValue != null && oldValue != newValue) {
                    convertingForDisplay[0] = true;
                    try {
                        convertField(height, oldValue, newValue, true);
                        convertField(weight, oldValue, newValue, false);
                    } finally {
                        convertingForDisplay[0] = false;
                    }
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
        fields.addRow(5, new Label("Lower daily calorie target"), lowerCalorieTarget);
        fields.addRow(6, new Label("Upper daily calorie target"), upperCalorieTarget);
        fields.addRow(7, new Label("Workout notifications"), notificationPreference);
        fields.addRow(8, new Label("Hydration reminder interval (minutes)"), hydrationInterval);
        Button save = new Button(editing ? "Save Changes" : "Create Profile");
        Button cancel = new Button("Cancel");
        save.setDefaultButton(true);
        save.setOnAction(event -> {
            try {
                if (units.getValue() == null) throw new IllegalArgumentException("Choose preferred units.");
                double parsedHeight = ProfileService.parsePositiveMeasurement(height.getText(), "Height");
                double parsedWeight = ProfileService.parsePositiveMeasurement(weight.getText(), "Weight");
                BigDecimal parsedLowerCalorieTarget = parseOptionalCalorieTarget(lowerCalorieTarget.getText());
                BigDecimal parsedUpperCalorieTarget = parseOptionalCalorieTarget(upperCalorieTarget.getText());
                int parsedHydrationInterval = WorkoutService.parsePositiveInteger(
                        hydrationInterval.getText(), "Hydration reminder interval");
                double heightCentimeters = editing
                        ? ProfileService.resolveEditedHeightCentimeters(existing.getHeightCentimeters(),
                                parsedHeight, units.getValue(), editedMeasurements[0])
                        : ProfileService.convertHeight(parsedHeight, units.getValue(), Profile.UnitPreference.METRIC);
                double weightKilograms = editing
                        ? ProfileService.resolveEditedWeightKilograms(existing.getWeightKilograms(),
                                parsedWeight, units.getValue(), editedMeasurements[1])
                        : ProfileService.convertWeight(parsedWeight, units.getValue(), Profile.UnitPreference.METRIC);
                Profile saved = editing
                        ? profileService.updateProfile(existing.getId(), name.getText(), sex.getValue(),
                                heightCentimeters, weightKilograms, units.getValue(),
                                parsedLowerCalorieTarget, parsedUpperCalorieTarget)
                        : profileService.createProfile(name.getText(), sex.getValue(), heightCentimeters,
                                weightKilograms, units.getValue(),
                                parsedLowerCalorieTarget, parsedUpperCalorieTarget);
                saved.setNotificationPreference(notificationPreference.getValue());
                saved.setHydrationReminderIntervalMinutes(parsedHydrationInterval);
                profileStore.save(saved);
                if (editing) {
                    int profileIndex = indexOfProfile(saved.getId());
                    if (profileIndex >= 0) profiles.set(profileIndex, saved);
                    else profiles.add(saved);
                    boolean editingActiveProfile = activeProfile != null
                            && activeProfile.getId().equals(saved.getId());
                    if (editingActiveProfile) {
                        activeProfile = saved;
                        alertSessionId = null;
                        refreshWorkoutAlerts();
                        showActiveProfile();
                    } else {
                        showProfilePicker();
                    }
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
        cancel.setOnAction(event -> {
            boolean editingActiveProfile = editing && activeProfile != null
                    && activeProfile.getId().equals(existing.getId());
            if (editingActiveProfile) showActiveProfile();
            else showProfilePicker();
        });
        HBox actions = new HBox(10, save, cancel);
        VBox content = new VBox(20, heading, fields, actions);
        content.setPadding(new Insets(30));
        setThemedScene(new Scene(content, 680, 610));
    }

    private int indexOfProfile(java.util.UUID profileId) {
        for (int index = 0; index < profiles.size(); index++) {
            if (profiles.get(index).getId().equals(profileId)) return index;
        }
        return -1;
    }

    private void showActiveProfile() {
        Profile profile = activeProfile;
        DashboardSnapshot dashboard = dashboardService.getDashboard(profile);
        Label heading = new Label("Welcome, " + profile.getName() + "!");
        heading.getStyleClass().add("page-title");
        boolean metric = profile.getPreferredUnits() == Profile.UnitPreference.METRIC;
        double displayedHeight = ProfileService.convertHeight(profile.getHeightCentimeters(),
                Profile.UnitPreference.METRIC, profile.getPreferredUnits());
        double displayedWeight = ProfileService.convertWeight(profile.getWeightKilograms(),
                Profile.UnitPreference.METRIC, profile.getPreferredUnits());
        String measurement = metric
                ? String.format(Locale.ROOT, "Height: %.1f cm   |   Weight: %.1f kg", displayedHeight, displayedWeight)
                : String.format(Locale.ROOT, "Height: %.1f in   |   Weight: %.1f lb", displayedHeight, displayedWeight);
        String bmi = BmiCalculator.calculate(profile.getHeightCentimeters(),
                profile.getWeightKilograms()).formatted();
        Label details = new Label(profile.getSex() + "  |  " + profile.getPreferredUnits()
                + "  |  " + measurement + "  |  BMI: " + bmi);
        details.setStyle("-fx-font-size: 15px;");

        Label proteinTitle = new Label("Recommended protein");
        proteinTitle.getStyleClass().add("sidebar-section");
        Label protein = new Label(dashboard.proteinRange().formatted());
        protein.setStyle("-fx-font-size: 15px;");
        protein.setWrapText(true);
        VBox proteinCard = new VBox(2, proteinTitle, protein);
        proteinCard.getStyleClass().add("card");
        proteinCard.setPadding(new Insets(10, 14, 10, 14));
        proteinCard.setPrefWidth(300);

        Label proteinWarning = new Label(ProteinRangeCalculator.warningMessage(
                dashboard.proteinWarning(), dashboard.proteinRange()));
        proteinWarning.setStyle("-fx-text-fill: #9a6700; -fx-font-weight: bold;");
        proteinWarning.setWrapText(true);
        proteinCard.getChildren().add(proteinWarning);
        Label today = new Label("Today (" + dashboard.date() + ")");
        today.getStyleClass().add("section-title");
        Label macros = new Label(String.format(Locale.ROOT,
                "Carbohydrates: %.1fg   |   Protein: %.1fg   |   Fat: %.1fg",
                dashboard.carbohydrates(), dashboard.protein(), dashboard.fat()));
        Label calories = new Label(String.format(Locale.ROOT, "Calories: %s kcal  |  Target range: %s",
                dashboard.calories().stripTrailingZeros().toPlainString(),
                CalorieTargetService.formatTargetRange(dashboard.lowerCalorieTarget(),
                        dashboard.upperCalorieTarget())));
        String warningText = calorieTargetService.warningMessage(dashboard.lowerCalorieTarget(),
                dashboard.upperCalorieTarget(), dashboard.calories());
        Label warning = new Label(warningText);
        warning.setStyle("-fx-text-fill: #9a6700; -fx-font-weight: bold;");
        warning.setWrapText(true);
        String streakStatus = dashboard.newUser()
                ? "No workouts logged yet."
                : dashboard.streakLost()
                        ? "Your streak was lost after two days without a workout."
                        : dashboard.workoutStreak() == 1
                                ? "Current streak: 1 workout day."
                                : "Current streak: " + dashboard.workoutStreak() + " workout days.";
        String streakNextStep = dashboard.newUser()
                ? "Log workouts with no more than one rest day between them to build a daily streak."
                : dashboard.streakLost()
                        ? "Log a workout to start a new streak."
                        : "Log workouts with no more than one rest day between them to keep it up!";
        Label streak = new Label(streakStatus);
        streak.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Label streakGuidance = new Label(streakNextStep);
        streakGuidance.setWrapText(true);
        streakGuidance.setMaxWidth(680);
        VBox streakCard = new VBox(3, streak, streakGuidance);
        streakCard.getStyleClass().add("card");
        streakCard.setPadding(new Insets(10, 14, 10, 14));

        VBox nutritionCard = new VBox(4, today, macros, calories, warning);
        nutritionCard.getStyleClass().add("card");
        nutritionCard.setPadding(new Insets(10, 14, 10, 14));
        nutritionCard.setPrefWidth(620);

        HBox summaryRow = dashboard.newUser()
                ? new HBox(10, proteinCard, streakCard)
                : new HBox(10, proteinCard);
        summaryRow.setAlignment(Pos.CENTER_LEFT);
        HBox lowerSummaryRow = dashboard.newUser()
                ? new HBox(10, nutritionCard)
                : new HBox(10, nutritionCard, streakCard);
        lowerSummaryRow.setAlignment(Pos.TOP_LEFT);
        Label note = new Label("Profile data is stored locally and kept separate from other profiles.");
        Button edit = new Button("Edit Profile");
        Button exerciseLibrary = new Button("Exercise Library");
        Button workoutPlans = new Button("Workout Plans");
        Button workouts = new Button("Workouts");
        Button foodLog = new Button("Food Log");
        Button muscleGroups = new Button("Muscle Groups");
        VBox workoutCalendar = createWorkoutCalendar(profile);
        Button switchProfile = new Button("Switch Profile");
        edit.setOnAction(event -> showProfileForm(profile));
        exerciseLibrary.setOnAction(event -> showExerciseLibrary());
        workoutPlans.setOnAction(event -> showWorkoutPlans());
        workouts.setOnAction(event -> showWorkouts());
        foodLog.setOnAction(event -> showFoodLog());
        muscleGroups.setOnAction(event -> showMuscleGroups());
        switchProfile.setOnAction(event -> {
            activeProfile = null;
            showProfilePicker();
        });
        VBox content = new VBox(8, heading, details, summaryRow, lowerSummaryRow, workoutCalendar, note);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(28, 36, 36, 36));
        content.getStyleClass().add("main-content");
        ScrollPane dashboardView = new ScrollPane(content);
        dashboardView.setFitToWidth(true);
        BorderPane shell = new BorderPane();
        shell.setLeft(createSidebar("Home"));
        shell.setCenter(dashboardView);
        setThemedScene(new Scene(shell, 1100, 720));
    }

    private VBox createWorkoutCalendar(Profile profile) {
        Label title = new Label("Workout history");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        GridPane grid = new GridPane();
        grid.setHgap(4);
        grid.setVgap(4);
        grid.setGridLinesVisible(false);

        final LocalDate[] anchor = {LocalDate.now()};
        ComboBox<String> viewMode = new ComboBox<>(FXCollections.observableArrayList("Month", "Year"));
        viewMode.setValue("Year");
        ComboBox<Integer> month = new ComboBox<>();
        for (int value = 1; value <= 12; value++) month.getItems().add(value);
        month.setValue(anchor[0].getMonthValue());
        month.setDisable(true);
        TextField year = new TextField(Integer.toString(anchor[0].getYear()));
        year.setPrefWidth(70);
        Label yearError = new Label();
        yearError.setStyle("-fx-text-fill: #b42318;");

        Button previous = new Button("Previous");
        Button next = new Button("Next");
        Label period = new Label();

        String[] shades = {"#ebedf0", "#9be9a8", "#40c463", "#30a14e", "#216e39"};
        Label summary = new Label();
        summary.setWrapText(true);

        Runnable refresh = () -> {
            grid.getChildren().clear();
            if (month.getValue() == null) month.setValue(anchor[0].getMonthValue());
            Integer selectedYear;
            try {
                selectedYear = parseCalendarYear(year.getText());
                yearError.setText("");
                year.setStyle("");
            } catch (IllegalArgumentException exception) {
                yearError.setText(exception.getMessage());
                year.setStyle("-fx-border-color: #b42318;");
                period.setText("Choose a valid year");
                summary.setText("");
                grid.getChildren().clear();
                return;
            }
            anchor[0] = LocalDate.of(selectedYear, month.getValue(), 1);
            boolean monthView = "Month".equals(viewMode.getValue());
            LocalDate start = monthView ? anchor[0] : LocalDate.of(anchor[0].getYear(), 1, 1);
            LocalDate end = monthView
                    ? YearMonth.from(anchor[0]).atEndOfMonth()
                    : LocalDate.of(anchor[0].getYear(), 12, 31);
            period.setText(monthView
                    ? anchor[0].getMonth().getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
                            + " " + anchor[0].getYear()
                    : "Year " + anchor[0].getYear());

            WorkoutCalendarService.CalendarData data = workoutCalendarService.buildRange(profile, start, end);
            for (WorkoutCalendarService.Month calendarMonth : data.months()) {
                Label monthLabel = new Label(calendarMonth.month().getMonth().getDisplayName(
                        java.time.format.TextStyle.SHORT, Locale.getDefault()));
                grid.add(monthLabel, calendarMonth.weekIndex() + 1, 0, 3, 1);
            }
            String[] weekdays = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            for (int row = 0; row < weekdays.length; row++) {
                Label dayLabel = new Label(weekdays[row]);
                dayLabel.setMinSize(20, 14);
                dayLabel.setPrefSize(20, 14);
                dayLabel.setMaxSize(20, 14);
                dayLabel.setStyle("-fx-font-size: 9px; -fx-padding: 0; -fx-alignment: center; -fx-text-alignment: center;");
                grid.add(dayLabel, 0, row + 1);
            }
            for (int index = 0; index < data.days().size(); index++) {
                WorkoutCalendarService.Day day = data.days().get(index);
                int column = index / 7 + 1;
                int row = day.date().getDayOfWeek().getValue();
                Label cell = new Label();
                cell.setMinSize(14, 14);
                cell.setPrefSize(14, 14);
                cell.setMaxSize(14, 14);
                cell.setStyle(day.inRange()
                        ? "-fx-background-color: " + shades[day.intensity()] + "; -fx-background-radius: 2px;"
                        : "-fx-background-color: transparent;");
                if (day.inRange()) {
                    String detail;
                    if (day.sessionCount() == 0) {
                        detail = "No workout";
                    } else {
                        String duration = day.durationKnown() ? day.durationMinutes() + " min" : "Duration unavailable";
                        String exercises = day.exerciseCount() + (day.exerciseCount() == 1 ? " exercise" : " exercises");
                        detail = day.sessionCount() + (day.sessionCount() == 1 ? " workout · " : " workouts · ")
                                + duration + " · " + exercises;
                    }
                    Tooltip tooltip = new Tooltip(day.date() + " — " + detail);
                    tooltip.setShowDelay(Duration.ZERO);
                    cell.setTooltip(tooltip);
                }
                grid.add(cell, column, row);
            }
            WorkoutCalendarService.RangeSummary range = workoutCalendarService.summarizeRange(profile, start, end);
            summary.setText(range.workoutDays() + " workout days in this range · "
                    + "Longest streak: " + range.longestStreak()
                    + (range.longestStreak() == 1 ? " workout day" : " workout days"));
        };

        viewMode.valueProperty().addListener((observable, oldValue, newValue) -> {
            month.setDisable("Year".equals(newValue));
            refresh.run();
        });
        month.valueProperty().addListener((observable, oldValue, newValue) -> refresh.run());
        year.textProperty().addListener((observable, oldValue, newValue) -> refresh.run());
        previous.setOnAction(event -> {
            if ("Month".equals(viewMode.getValue()) && anchor[0].getYear() == 1
                    && anchor[0].getMonthValue() == 1) return;
            if ("Year".equals(viewMode.getValue()) && anchor[0].getYear() == 1) return;
            if ("Month".equals(viewMode.getValue())) {
                anchor[0] = anchor[0].minusMonths(1);
                month.setValue(anchor[0].getMonthValue());
                year.setText(Integer.toString(anchor[0].getYear()));
            } else {
                anchor[0] = anchor[0].minusYears(1);
                year.setText(Integer.toString(anchor[0].getYear()));
            }
            refresh.run();
        });
        next.setOnAction(event -> {
            if ("Month".equals(viewMode.getValue()) && anchor[0].getYear() == 9999
                    && anchor[0].getMonthValue() == 12) return;
            if ("Year".equals(viewMode.getValue()) && anchor[0].getYear() == 9999) return;
            if ("Month".equals(viewMode.getValue())) {
                anchor[0] = anchor[0].plusMonths(1);
                month.setValue(anchor[0].getMonthValue());
                year.setText(Integer.toString(anchor[0].getYear()));
            } else {
                anchor[0] = anchor[0].plusYears(1);
                year.setText(Integer.toString(anchor[0].getYear()));
            }
            refresh.run();
        });

        Label less = new Label("Less");
        Label more = new Label("More");
        HBox legend = new HBox(5, less);
        for (String shade : shades) {
            Label swatch = new Label();
            swatch.setMinSize(13, 13);
            swatch.setStyle("-fx-background-color: " + shade + "; -fx-background-radius: 2px;");
            legend.getChildren().add(swatch);
        }
        legend.getChildren().add(more);
        Label explanation = new Label("Color intensity reflects session duration and logged exercise volume. Hover over a day for details.");
        explanation.setWrapText(true);
        HBox controls = new HBox(8,
                new VBox(3, new Label("Year"), year, yearError),
                new VBox(3, new Label("Month"), month),
                new VBox(3, new Label("View"), viewMode),
                previous, next, period);
        controls.setAlignment(Pos.CENTER_LEFT);
        refresh.run();
        return new VBox(6, title, controls, grid, summary, legend, explanation);
    }

    private void showFoodLog() {
        showFoodLog(LocalDate.now());
    }

    private void showFoodLog(LocalDate logDate) {
        Label heading = new Label("Food Log — " + activeProfile.getName());
        heading.getStyleClass().add("page-title");
        DatePicker selectedDate = new DatePicker(logDate);
        ListView<FoodEntry> entries = new ListView<>();
        entries.setPrefHeight(310);
        entries.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(FoodEntry entry, boolean empty) {
                super.updateItem(entry, empty);
                setText(empty || entry == null ? null : String.format(Locale.ROOT,
                        "%s  |  %s  |  %.1f kcal  |  C %.1fg  P %.1fg  F %.1fg",
                        entry.date(), entry.name(), entry.calories(), entry.carbohydrates(),
                        entry.protein(), entry.fat()));
            }
        });
        Button add = new Button("Add Food");
        add.disableProperty().bind(selectedDate.valueProperty().isNull());
        BigDecimal lowerTarget = activeProfile.getLowerCalorieTarget();
        BigDecimal upperTarget = activeProfile.getUpperCalorieTarget();
        Label calorieSummary = new Label();
        Label calorieWarning = new Label();
        calorieWarning.setStyle("-fx-text-fill: #9a6700; -fx-font-weight: bold;");
        Button setTarget = new Button("Set Calorie Range");
        setTarget.setOnAction(event -> showCalorieTargetForm(selectedDate.getValue()));
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");
        Button back = new Button("Back");
        edit.disableProperty().bind(entries.getSelectionModel().selectedItemProperty().isNull());
        delete.disableProperty().bind(entries.getSelectionModel().selectedItemProperty().isNull());
        add.setOnAction(event -> showFoodEntryForm(null, selectedDate.getValue()));
        edit.setOnAction(event -> showFoodEntryForm(entries.getSelectionModel().getSelectedItem(),
                selectedDate.getValue()));
        delete.setOnAction(event -> {
            FoodEntry selected = entries.getSelectionModel().getSelectedItem();
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete food entry “" + selected.name() + "”?", ButtonType.CANCEL, ButtonType.OK);
            confirm.setTitle("Delete Food Entry");
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    foodEntryService.deleteEntry(activeProfile, selected.id());
                    showFoodLog(selectedDate.getValue());
                } catch (IOException exception) {
                    showStorageError("Food entry could not be deleted", exception);
                }
            }
        });
        back.setOnAction(event -> showActiveProfile());
        Runnable refresh = () -> {
            LocalDate date = selectedDate.getValue();
            List<FoodEntry> dayEntries = date == null ? List.of()
                    : foodEntryService.listEntries(activeProfile, date);
            entries.setItems(FXCollections.observableArrayList(dayEntries));
            BigDecimal total = date == null ? BigDecimal.ZERO
                    : calorieTargetService.totalForDate(activeProfile, date);
            BigDecimal carbs = BigDecimal.ZERO;
            BigDecimal protein = BigDecimal.ZERO;
            BigDecimal fat = BigDecimal.ZERO;
            for (FoodEntry entry : dayEntries) {
                carbs = carbs.add(entry.carbohydrates());
                protein = protein.add(entry.protein());
                fat = fat.add(entry.fat());
            }
            calorieSummary.setText(String.format(Locale.ROOT,
                    "%s: %s kcal  |  C %sg  P %sg  F %sg  |  Target range: %s",
                    date == null ? "No date selected" : date,
                    total.stripTrailingZeros().toPlainString(), carbs.stripTrailingZeros().toPlainString(),
                    protein.stripTrailingZeros().toPlainString(), fat.stripTrailingZeros().toPlainString(),
                    CalorieTargetService.formatTargetRange(lowerTarget, upperTarget)));
            calorieWarning.setText(date == null ? ""
                    : calorieTargetService.warningMessage(lowerTarget, upperTarget, total)
                            .replace("today's", "selected day's"));
        };
        selectedDate.valueProperty().addListener((observable, oldValue, newValue) -> refresh.run());
        VBox content = new VBox(14, heading, new HBox(10, new Label("Date"), selectedDate),
                calorieSummary, calorieWarning, entries,
                new HBox(10, add, edit, delete, setTarget, back));
        content.setPadding(new Insets(28, 36, 36, 36));
        content.getStyleClass().add("main-content");
        refresh.run();
        BorderPane shell = new BorderPane();
        shell.setLeft(createSidebar("Daily Calories"));
        shell.setCenter(content);
        setThemedScene(new Scene(shell, 1050, 620));
    }

    private void showCalorieTargetForm(LocalDate returnDate) {
        Label heading = new Label("Daily Calorie Target Range");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        BigDecimal storedLowerTarget = activeProfile.getLowerCalorieTarget();
        BigDecimal storedUpperTarget = activeProfile.getUpperCalorieTarget();
        TextField lowerTarget = new TextField(storedLowerTarget.signum() == 0
                ? "" : storedLowerTarget.toPlainString());
        TextField upperTarget = new TextField(storedUpperTarget.signum() == 0
                ? "" : storedUpperTarget.toPlainString());
        lowerTarget.setPromptText("Lower kcal target (0 = off)");
        upperTarget.setPromptText("Upper kcal target (0 = off)");
        Button save = new Button("Save Range");
        Button cancel = new Button("Cancel");
        save.setDefaultButton(true);
        save.setOnAction(event -> {
            try {
                calorieTargetService.setTargets(activeProfile,
                        parseOptionalCalorieTarget(lowerTarget.getText()),
                        parseOptionalCalorieTarget(upperTarget.getText()));
                showFoodLog(returnDate);
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Check calorie targets", exception.getMessage());
            } catch (IOException exception) {
                showStorageError("Calorie range could not be saved", exception);
            }
        });
        cancel.setOnAction(event -> showFoodLog(returnDate));
        VBox content = new VBox(16, heading,
                new Label("Enter lower and upper calorie targets. Set either side to 0 or leave it blank to disable it."),
                lowerTarget, upperTarget, new HBox(10, save, cancel));
        content.setPadding(new Insets(30));
        setThemedScene(new Scene(content, 560, 300));
    }

    private void showFoodEntryForm(FoodEntry existing, LocalDate returnDate) {
        boolean editing = existing != null;
        Label heading = new Label(editing ? "Edit Food Entry" : "Add Food Entry");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        DatePicker date = new DatePicker(editing ? existing.date() : returnDate);
        TextField name = new TextField(editing ? existing.name() : "");
        TextField calories = foodNumberField(editing ? existing.calories() : null, "Calories");
        TextField carbohydrates = foodNumberField(editing ? existing.carbohydrates() : null, "Carbohydrates (g)");
        TextField protein = foodNumberField(editing ? existing.protein() : null, "Protein (g)");
        TextField fat = foodNumberField(editing ? existing.fat() : null, "Fat (g)");
        GridPane fields = new GridPane();
        fields.setHgap(14);
        fields.setVgap(12);
        fields.addRow(0, new Label("Date"), date);
        fields.addRow(1, new Label("Food name"), name);
        fields.addRow(2, new Label("Calories"), calories);
        fields.addRow(3, new Label("Carbohydrates (g)"), carbohydrates);
        fields.addRow(4, new Label("Protein (g)"), protein);
        fields.addRow(5, new Label("Fat (g)"), fat);
        Button save = new Button(editing ? "Save Changes" : "Save Food Entry");
        Button cancel = new Button("Cancel");
        save.setDefaultButton(true);
        save.setOnAction(event -> {
            try {
                BigDecimal kcal = parseFoodNumber(calories.getText(), "Calories");
                BigDecimal carbs = parseFoodNumber(carbohydrates.getText(), "Carbohydrates");
                BigDecimal proteinGrams = parseFoodNumber(protein.getText(), "Protein");
                BigDecimal fatGrams = parseFoodNumber(fat.getText(), "Fat");
                if (editing) {
                    foodEntryService.updateEntry(activeProfile, existing.id(), date.getValue(), name.getText(),
                            kcal, carbs, proteinGrams, fatGrams);
                } else {
                    foodEntryService.addEntry(activeProfile, date.getValue(), name.getText(),
                            kcal, carbs, proteinGrams, fatGrams);
                }
                showFoodLog(date.getValue());
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Check food entry", exception.getMessage());
            } catch (IOException exception) {
                showStorageError("Food entry could not be saved", exception);
            }
        });
        cancel.setOnAction(event -> showFoodLog(returnDate));
        VBox content = new VBox(18, heading, fields, new HBox(10, save, cancel));
        content.setPadding(new Insets(30));
        setThemedScene(new Scene(content, 540, 390));
    }

    private static TextField foodNumberField(BigDecimal value, String prompt) {
        TextField field = new TextField(value == null ? "" : value.toPlainString());
        field.setPromptText(prompt);
        return field;
    }

    private static BigDecimal parseFoodNumber(String text, String field) {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException | NullPointerException exception) {
            throw new IllegalArgumentException(field + " must be a number.");
        }
    }

    private static BigDecimal parseOptionalCalorieTarget(String text) {
        return text == null || text.isBlank() ? BigDecimal.ZERO : parseFoodNumber(text, "Calorie target");
    }

    private static int parseCalendarYear(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Year is required.");
        }
        try {
            int year = Integer.parseInt(text.trim());
            if (year < 1 || year > 9999) {
                throw new IllegalArgumentException("Year must be from 1 to 9999.");
            }
            return year;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Year must be a whole number.");
        }
    }

    private void showMuscleGroups() {
        Label heading = new Label("Muscle Groups - " + activeProfile.getName());
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        ComboBox<String> sort = new ComboBox<>(FXCollections.observableArrayList(
                "Oldest exercised first", "Newest exercised first"));
        sort.setValue("Oldest exercised first");
        ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList(
                "All categories", "Upper body", "Lower body", "Core"));
        category.setValue("All categories");
        ComboBox<String> dateFilter = new ComboBox<>(FXCollections.observableArrayList(
                "All dates", "Exercised on or after", "Exercised on or before", "Never exercised"));
        dateFilter.setValue("All dates");
        DatePicker comparisonDate = new DatePicker(LocalDate.now());

        ListView<MuscleGroupHistoryService.MuscleGroupSnapshot> groups = new ListView<>();
        groups.setPrefHeight(300);
        groups.setPrefWidth(520);
        groups.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(MuscleGroupHistoryService.MuscleGroupSnapshot snapshot, boolean empty) {
                super.updateItem(snapshot, empty);
                if (empty || snapshot == null) {
                    setText(null);
                } else {
                    String dateText = snapshot.lastExercised() == null
                            ? "Never exercised"
                            : "Last exercised: " + snapshot.lastExercised();
                    setText(snapshot.group() + "   |   " + dateText);
                }
            }
        });

        Runnable refresh = () -> {
            SortOrder sortOrder = "Oldest exercised first".equals(sort.getValue())
                    ? SortOrder.FORWARD : SortOrder.REVERSE;
            BodyCategory selectedCategory = "All categories".equals(category.getValue())
                    ? null : bodyCategoryForLabel(category.getValue());
            DateFilter selectedFilter = switch (dateFilter.getValue()) {
                case "Exercised on or after" -> DateFilter.ON_OR_AFTER;
                case "Exercised on or before" -> DateFilter.ON_OR_BEFORE;
                case "Never exercised" -> DateFilter.NEVER;
                default -> DateFilter.ANY;
            };
            groups.setItems(FXCollections.observableArrayList(
                    muscleGroupHistoryService.query(activeProfile, sortOrder, selectedCategory,
                            selectedFilter, comparisonDate.getValue())));
        };
        sort.valueProperty().addListener((observable, oldValue, newValue) -> refresh.run());
        category.valueProperty().addListener((observable, oldValue, newValue) -> refresh.run());
        dateFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            comparisonDate.setDisable(newValue == null
                    || "All dates".equals(newValue)
                    || "Never exercised".equals(newValue));
            refresh.run();
        });
        comparisonDate.valueProperty().addListener((observable, oldValue, newValue) -> refresh.run());

        Button back = new Button("Back");
        back.setOnAction(event -> showActiveProfile());
        HBox controls = new HBox(10,
                new VBox(4, new Label("Sort"), sort),
                new VBox(4, new Label("Body category"), category),
                new VBox(4, new Label("Date filter"), dateFilter),
                new VBox(4, new Label("Comparison date"), comparisonDate));
        VBox content = new VBox(12, heading, controls, groups, back);
        content.setPadding(new Insets(36));
        refresh.run();
        setThemedScene(new Scene(content, 760, 520));
    }

    private static BodyCategory bodyCategoryForLabel(String label) {
        for (BodyCategory category : BodyCategory.values()) {
            if (category.toString().equalsIgnoreCase(label)) {
                return category;
            }
        }
        return null;
    }

    private void showExerciseLibrary() {
        Label heading = new Label("Exercise Library");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        ComboBox<String> typeFilter = new ComboBox<>(FXCollections.observableArrayList(
                "All exercises", "Strength", "Cardio"));
        typeFilter.setValue("All exercises");
        ComboBox<String> groupFilter = new ComboBox<>(FXCollections.observableArrayList(
                "All groups", "Arms", "Chest", "Core", "Glutes", "Upper Legs",
                "Lower Legs", "Shoulders", "Back"));
        groupFilter.setValue("All groups");

        ListView<Exercise> exercises = new ListView<>();
        exercises.setPrefHeight(260);
        exercises.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Exercise exercise, boolean empty) {
                super.updateItem(exercise, empty);
                setText(empty || exercise == null ? null : exercise.getName());
            }
        });

        TextArea details = new TextArea("Select an exercise to view its description.");
        details.setEditable(false);
        details.setWrapText(true);
        details.setPrefWidth(420);
        details.setPrefHeight(150);

        Runnable refresh = () -> {
            String selected = groupFilter.getValue();
            Exercise.Type type = switch (typeFilter.getValue()) {
                case "Strength" -> Exercise.Type.STRENGTH;
                case "Cardio" -> Exercise.Type.CARDIO;
                default -> null;
            };
            List<Exercise> results;
            try {
                results = exerciseService.getAllExercises(activeProfile).stream()
                        .filter(exercise -> type == null || exercise.getType() == type)
                        .filter(exercise -> type == Exercise.Type.CARDIO || "All groups".equals(selected)
                                || exercise.getMuscleGroups().stream().anyMatch(group -> group.toString().equals(selected)))
                        .toList();
            } catch (IOException exception) {
                showStorageError("Exercises could not be loaded", exception);
                results = List.of();
            }
            exercises.setItems(FXCollections.observableArrayList(results));
            details.setText(results.isEmpty()
                    ? "No exercises match this muscle group."
                    : "Select an exercise to view its equipment and description.");
        };
        typeFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            groupFilter.setDisable("Cardio".equals(newValue));
            refresh.run();
        });
        groupFilter.valueProperty().addListener((observable, oldValue, newValue) -> refresh.run());
        exercises.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) -> {
            if (selected != null) {
                details.setText(selected.getName()
                        + "\nEquipment: " + selected.getEquipment()
                        + (selected.getType() == Exercise.Type.CARDIO ? "\nType: Cardio"
                        : "\nMuscle groups: " + selected.getMuscleGroups())
                        + "\n\n" + selected.getDescription());
            }
        });

        Button back = new Button("Back");
        back.setOnAction(event -> showActiveProfile());
        Button createCustom = new Button("Create Custom Exercise");
        createCustom.setOnAction(event -> showCreateCustomExercise(refresh));
        Button addToPlan = new Button("Add to Workout Plan");
        addToPlan.setOnAction(event -> {
            Exercise selected = exercises.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try {
                List<WorkoutPlan> plans = workoutPlanService.listPlans(activeProfile.getId());
                if (plans.isEmpty()) {
                    String name = showNewSingleExercisePlanDialog(selected.getName());
                    if (name != null) {
                        workoutPlanService.createPlan(activeProfile.getId(), name,
                                List.of(selected.getName()));
                        showMessage(Alert.AlertType.INFORMATION, "Workout plan created",
                                "\"" + name + "\" now contains " + selected.getName() + ".");
                    }
                    return;
                }
                List<ExercisePlanChoice> choices = new ArrayList<>();
                for (WorkoutPlan plan : plans) {
                    choices.add(new ExercisePlanChoice(plan.getId(), plan.getName()));
                }
                choices.add(new ExercisePlanChoice(null, "Create new workout plan"));
                ChoiceDialog<ExercisePlanChoice> choose =
                        new ChoiceDialog<>(choices.getFirst(), choices);
                choose.setTitle("Add Exercise to Plan");
                choose.setHeaderText("Add " + selected.getName());
                choose.setContentText("Workout plan");
                choose.showAndWait().ifPresent(choice -> {
                    try {
                        if (choice.planId() == null) {
                            String name = showNewSingleExercisePlanDialog(selected.getName());
                            if (name != null) {
                                workoutPlanService.createPlan(activeProfile.getId(), name,
                                        List.of(selected.getName()));
                                showMessage(Alert.AlertType.INFORMATION, "Workout plan created",
                                        "\"" + name + "\" now contains " + selected.getName() + ".");
                            }
                        } else {
                            WorkoutPlan plan = workoutPlanService.addExercise(
                                    activeProfile.getId(), choice.planId(), selected.getName());
                            showMessage(Alert.AlertType.INFORMATION, "Exercise added",
                                    selected.getName() + " was added to \"" + plan.getName() + "\".");
                        }
                    } catch (IOException exception) {
                        showStorageError("Exercise could not be added to the workout plan", exception);
                    }
                });
            } catch (IOException exception) { showStorageError("Workout plans could not be loaded", exception); }
        });
        VBox content = new VBox(14, heading,
                new HBox(10, new Label("Exercise type"), typeFilter,
                        new Label("Muscle group"), groupFilter),
                exercises, details, new HBox(10, addToPlan, createCustom, back));
        content.setPadding(new Insets(28));
        refresh.run();
        setThemedScene(new Scene(content, 560, 520));
    }

    private void showCreateCustomExercise(Runnable refreshLibrary) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create Custom Exercise");
        dialog.setHeaderText("Add an exercise to the library");
        TextField name = new TextField();
        TextField equipment = new TextField();
        equipment.setPromptText("Enter None if no equipment is needed");
        TextArea description = new TextArea();
        description.setPromptText("Instructions");
        description.setPrefRowCount(4);
        ComboBox<Exercise.Type> type = new ComboBox<>(FXCollections.observableArrayList(Exercise.Type.values()));
        type.setValue(Exercise.Type.STRENGTH);
        ListView<Exercise.MuscleGroup> groups = new ListView<>(
                FXCollections.observableArrayList(Exercise.MuscleGroup.values()));
        groups.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        groups.setPrefHeight(130);
        CheckBox shared = new CheckBox("Share with all profiles on this computer");
        Label error = new Label();
        error.setStyle("-fx-text-fill: #b00020;");
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Name"), name);
        form.addRow(1, new Label("Type"), type);
        form.addRow(2, new Label("Equipment"), equipment);
        form.addRow(3, new Label("Muscle groups"), groups);
        form.addRow(4, new Label("Instructions"), description);
        form.add(shared, 1, 5);
        form.add(error, 1, 6);
        type.valueProperty().addListener((observable, oldValue, value) -> {
            boolean strength = value == Exercise.Type.STRENGTH;
            groups.setDisable(!strength);
            if (!strength) groups.getSelectionModel().clearSelection();
        });
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                exerciseService.createCustomExercise(activeProfile, name.getText(), equipment.getText(),
                        description.getText(), groups.getSelectionModel().getSelectedItems(),
                        type.getValue(), shared.isSelected());
                refreshLibrary.run();
                error.setText("");
            } catch (IOException exception) {
                error.setText("Custom exercise could not be saved: " + exception.getMessage());
                event.consume();
            } catch (IllegalArgumentException exception) {
                error.setText(exception.getMessage());
                event.consume();
            }
        });
        dialog.showAndWait();
    }

    private void showWorkoutPlans() {
        Label heading = new Label("Workout Plans");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        ListView<WorkoutPlan> plans = new ListView<>();
        plans.setPrefHeight(180);
        plans.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(WorkoutPlan plan, boolean empty) {
                super.updateItem(plan, empty);
                setText(empty || plan == null ? null : plan.getName());
            }
        });

        TextArea exercises = new TextArea("Select a plan to view its ordered exercises.");
        exercises.setEditable(false);
        exercises.setWrapText(true);
        exercises.setPrefHeight(180);

        Runnable refresh = () -> {
            try {
                List<WorkoutPlan> values = workoutPlanService.listPlans(activeProfile.getId());
                plans.setItems(FXCollections.observableArrayList(values));
                if (!values.isEmpty() && plans.getSelectionModel().getSelectedItem() == null) {
                    plans.getSelectionModel().select(0);
                }
                updatePlanDetails(plans, exercises);
            } catch (IOException | IllegalArgumentException exception) {
                showStorageError("Workout plans could not be loaded", exception);
            }
        };
        plans.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selected) -> updatePlanDetails(plans, exercises));

        Button create = new Button("Create");
        create.setOnAction(event -> {
            WorkoutPlanDialogResult result = showWorkoutPlanDialog();
            if (result == null) return;
            try {
                workoutPlanService.createPlan(activeProfile.getId(),
                        result.name(), result.exerciseNames());
                refresh.run();
            } catch (IOException exception) {
                showStorageError("Workout plan could not be saved", exception);
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Check plan details", exception.getMessage());
            }
        });

        Button rename = new Button("Rename");
        rename.setOnAction(event -> {
            WorkoutPlan selected = plans.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            String name = showUniquePlanNameDialog(
                    "Rename Workout Plan", "Plan name", selected.getName(), selected.getId());
            if (name != null) {
                try {
                    workoutPlanService.renamePlan(activeProfile.getId(), selected.getId(), name);
                    refresh.run();
                } catch (IOException exception) {
                    showStorageError("Workout plan could not be renamed", exception);
                } catch (IllegalArgumentException exception) {
                    showMessage(Alert.AlertType.WARNING, "Check plan name", exception.getMessage());
                }
            }
        });

        Button edit = new Button("Edit");
        edit.setOnAction(event -> {
            WorkoutPlan selected = plans.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            WorkoutPlanDialogResult result = showWorkoutPlanDialog(
                    "Edit Workout Plan", selected.getName(), selected.getExerciseNames(),
                    selected.getId());
            if (result == null) return;
            try {
                workoutPlanService.updatePlan(activeProfile.getId(), selected.getId(),
                        result.name(), result.exerciseNames());
                refresh.run();
            } catch (IOException exception) {
                showStorageError("Workout plan could not be saved", exception);
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Check plan details", exception.getMessage());
            }
        });

        Button clone = new Button("Clone");
        clone.setOnAction(event -> {
            WorkoutPlan selected = plans.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            String suggestedName = uniqueCloneName(selected.getName());
            String name = showUniquePlanNameDialog(
                    "Clone Workout Plan", "Clone name", suggestedName, null);
            if (name != null) {
                try {
                    WorkoutPlan cloned = workoutPlanService.clonePlan(
                            activeProfile.getId(), selected.getId(), name);
                    refresh.run();
                    for (WorkoutPlan plan : plans.getItems()) {
                        if (plan.getId().equals(cloned.getId())) {
                            plans.getSelectionModel().select(plan);
                            break;
                        }
                    }
                } catch (IOException exception) {
                    showStorageError("Workout plan could not be cloned", exception);
                } catch (IllegalArgumentException exception) {
                    showMessage(Alert.AlertType.WARNING, "Check clone name", exception.getMessage());
                }
            }
        });

        Button delete = new Button("Delete");
        delete.setOnAction(event -> {
            WorkoutPlan selected = plans.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete workout plan \"" + selected.getName() + "\"?",
                    ButtonType.CANCEL, ButtonType.OK);
            confirm.setTitle("Delete Workout Plan");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    workoutPlanService.deletePlan(activeProfile.getId(), selected.getId());
                    refresh.run();
                } catch (IOException exception) {
                    showStorageError("Workout plan could not be deleted", exception);
                } catch (IllegalArgumentException exception) {
                    showMessage(Alert.AlertType.WARNING, "Workout plan unavailable", exception.getMessage());
                }
            }
        });

        Button back = new Button("Back");
        back.setOnAction(event -> showActiveProfile());
        VBox content = new VBox(12, heading, plans, exercises,
                new HBox(10, create, rename, edit, clone, delete, back));
        content.setPadding(new Insets(24));
        refresh.run();
        setThemedScene(new Scene(content, 600, 520));
    }

    private String uniqueCloneName(String sourceName) {
        String suggested = sourceName + " Copy";
        int copyNumber = 2;
        java.util.Set<String> names = plansInScopeNames();
        while (names.contains(suggested.toLowerCase())) {
            suggested = sourceName + " Copy " + copyNumber++;
        }
        return suggested;
    }

    private java.util.Set<String> plansInScopeNames() {
        try {
            java.util.Set<String> names = new java.util.HashSet<>();
            for (WorkoutPlan plan : workoutPlanService.listPlans(activeProfile.getId())) {
                names.add(plan.getName().toLowerCase());
            }
            return names;
        } catch (IOException exception) {
            showStorageError("Workout plans could not be loaded", exception);
            return java.util.Set.of();
        }
    }

    private void updatePlanDetails(ListView<WorkoutPlan> plans, TextArea exercises) {
        WorkoutPlan selected = plans.getSelectionModel().getSelectedItem();
        if (selected == null) {
            exercises.setText("Select a plan to view its ordered exercises.");
            return;
        }
        StringBuilder text = new StringBuilder(selected.getName()).append("\n");
        List<Exercise> catalog;
        try {
            catalog = exerciseService.getAllExercises(activeProfile);
        } catch (IOException exception) {
            showStorageError("Exercises could not be loaded", exception);
            catalog = List.of();
        }
        for (int index = 0; index < selected.getExerciseNames().size(); index++) {
            String name = selected.getExerciseNames().get(index);
            String description = catalog.stream()
                    .filter(exercise -> exercise.getName().equals(name)).findFirst()
                    .map(Exercise::getDescription).orElse("");
            text.append(index + 1).append(". ").append(name).append(" — ").append(description).append("\n\n");
        }
        exercises.setText(text.toString());
    }

    private WorkoutPlanDialogResult showWorkoutPlanDialog() {
        return showWorkoutPlanDialog("Create Workout Plan", "", List.of());
    }

    private WorkoutPlanDialogResult showWorkoutPlanDialog(
            String title, String initialName, List<String> initialExerciseNames) {
        return showWorkoutPlanDialog(title, initialName, initialExerciseNames, null);
    }

    private WorkoutPlanDialogResult showWorkoutPlanDialog(
            String title, String initialName, List<String> initialExerciseNames,
            UUID excludedPlanId) {
        Dialog<WorkoutPlanDialogResult> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField name = new TextField();
        name.setText(initialName);
        name.setPromptText("Plan name");
        ComboBox<String> typeFilter = new ComboBox<>(FXCollections.observableArrayList(
                "All exercises", "Strength", "Cardio"));
        typeFilter.setValue("All exercises");
        ComboBox<String> groupFilter = new ComboBox<>(FXCollections.observableArrayList(
                "All groups", "Arms", "Chest", "Core", "Glutes", "Upper Legs",
                "Lower Legs", "Shoulders", "Back"));
        groupFilter.setValue("All groups");
        ListView<Exercise> available = new ListView<>();
        available.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        available.setPrefHeight(220);
        available.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Exercise exercise, boolean empty) {
                super.updateItem(exercise, empty);
                setText(empty || exercise == null ? null : exercise.getName());
            }
        });
        Runnable refreshAvailable = () -> {
            String group = groupFilter.getValue();
            Exercise.Type selectedType = switch (typeFilter.getValue()) {
                case "Strength" -> Exercise.Type.STRENGTH;
                case "Cardio" -> Exercise.Type.CARDIO;
                default -> null;
            };
            List<Exercise> matches;
            try {
                matches = exerciseService.getAllExercises(activeProfile).stream()
                        .filter(exercise -> selectedType == null || exercise.getType() == selectedType)
                        .filter(exercise -> selectedType == Exercise.Type.CARDIO || "All groups".equals(group)
                                || exercise.getMuscleGroups().stream().anyMatch(value -> value.toString().equals(group)))
                        .toList();
            } catch (IOException exception) {
                showStorageError("Exercises could not be loaded", exception);
                matches = List.of();
            }
            available.setItems(FXCollections.observableArrayList(matches));
        };
        typeFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            groupFilter.setDisable("Cardio".equals(newValue));
            refreshAvailable.run();
        });
        groupFilter.valueProperty().addListener((observable, oldValue, newValue) -> refreshAvailable.run());
        refreshAvailable.run();
        TextArea exerciseDescription = new TextArea("Select an exercise to view its description.");
        exerciseDescription.setEditable(false);
        exerciseDescription.setWrapText(true);
        exerciseDescription.setPrefRowCount(4);
        available.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) ->
                exerciseDescription.setText(selected == null ? "Select an exercise to view its description."
                        : selected.getName() + " — " + selected.getDescription()));
        ListView<String> ordered = new ListView<>();
        ordered.setItems(FXCollections.observableArrayList(initialExerciseNames));
        ordered.setPrefHeight(220);

        Button add = new Button("Add");
        add.setOnAction(event -> {
            for (Exercise exercise : available.getSelectionModel().getSelectedItems()) {
                ordered.getItems().add(exercise.getName());
            }
        });
        Button remove = new Button("Remove");
        remove.setOnAction(event -> {
            String selected = ordered.getSelectionModel().getSelectedItem();
            if (selected != null) ordered.getItems().remove(selected);
        });
        Button up = new Button("Up");
        up.setOnAction(event -> movePlanExercise(ordered, -1));
        Button down = new Button("Down");
        down.setOnAction(event -> movePlanExercise(ordered, 1));
        Label error = new Label();
        error.setStyle("-fx-text-fill: #b00020;");

        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(10);
        fields.add(new Label("Plan name"), 0, 0);
        fields.add(name, 1, 0);
        fields.add(new Label("Exercise library"), 0, 1);
        fields.add(new VBox(6, new HBox(8, typeFilter, groupFilter), available, exerciseDescription), 0, 2);
        VBox orderedPane = new VBox(8, new Label("Ordered exercises"), ordered,
                new HBox(8, add, remove, up, down));
        fields.add(orderedPane, 1, 1, 1, 2);
        fields.add(error, 0, 3, 2, 1);
        pane.setContent(fields);

        Button ok = (Button) pane.lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            if (name.getText().trim().isEmpty()) {
                error.setText("Plan name is required.");
                event.consume();
            } else if (ordered.getItems().isEmpty()) {
                error.setText("At least one exercise is required.");
                event.consume();
            } else {
                try {
                    boolean duplicate = workoutPlanService.listPlans(activeProfile.getId()).stream()
                            .filter(plan -> excludedPlanId == null
                                    || !plan.getId().equals(excludedPlanId))
                            .anyMatch(plan -> plan.getName().equalsIgnoreCase(name.getText().trim()));
                    if (duplicate) {
                        error.setText("Plan name must be unique.");
                        event.consume();
                        return;
                    }
                } catch (IOException exception) {
                    showStorageError("Workout plan names could not be checked", exception);
                    event.consume();
                    return;
                }
                dialog.setResult(new WorkoutPlanDialogResult(name.getText().trim(),
                        new ArrayList<>(ordered.getItems())));
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? dialog.getResult() : null);
        return dialog.showAndWait().orElse(null);
    }

    private String showUniquePlanNameDialog(
            String title, String contentText, String initialName, UUID excludedPlanId) {
        TextInputDialog dialog = new TextInputDialog(initialName);
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(contentText);

        Label error = new Label();
        error.setStyle("-fx-text-fill: #b00020;");
        dialog.getDialogPane().setHeader(error);

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            String name = dialog.getEditor().getText();
            if (name == null || name.isBlank()) {
                error.setText("Plan name is required.");
                event.consume();
                return;
            }
            try {
                boolean duplicate = workoutPlanService.listPlans(activeProfile.getId()).stream()
                        .filter(plan -> excludedPlanId == null
                                || !plan.getId().equals(excludedPlanId))
                        .anyMatch(plan -> plan.getName().equalsIgnoreCase(name.trim()));
                if (duplicate) {
                    error.setText("Plan name must be unique.");
                    event.consume();
                }
            } catch (IOException exception) {
                showStorageError("Workout plan names could not be checked", exception);
                event.consume();
            }
        });

        return dialog.showAndWait().orElse(null);
    }

    private String showNewSingleExercisePlanDialog(String exerciseName) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Create Workout Plan");
        dialog.setHeaderText("Create a plan containing only " + exerciseName);
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField name = new TextField();
        name.setPromptText("Plan name");
        Label error = new Label();
        error.setStyle("-fx-text-fill: #b00020;");
        pane.setContent(new VBox(10, new Label("Plan name"), name, error));

        Button ok = (Button) pane.lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            if (name.getText().trim().isEmpty()) {
                error.setText("Plan name is required.");
                event.consume();
                return;
            }
            try {
                boolean duplicate = workoutPlanService.listPlans(activeProfile.getId()).stream()
                        .anyMatch(plan -> plan.getName().equalsIgnoreCase(name.getText().trim()));
                if (duplicate) {
                    error.setText("Plan name must be unique.");
                    event.consume();
                    return;
                }
            } catch (IOException exception) {
                showStorageError("Workout plan names could not be checked", exception);
                event.consume();
                return;
            }
            dialog.setResult(name.getText().trim());
        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? dialog.getResult() : null);
        return dialog.showAndWait().orElse(null);
    }

    private static void movePlanExercise(ListView<String> ordered, int offset) {
        int index = ordered.getSelectionModel().getSelectedIndex();
        int destination = index + offset;
        if (index < 0 || destination < 0 || destination >= ordered.getItems().size()) return;
        String exercise = ordered.getItems().remove(index);
        ordered.getItems().add(destination, exercise);
        ordered.getSelectionModel().select(destination);
    }

    private void showWorkouts() {
        Label heading = new Label("Workouts");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        ComboBox<String> planTypeFilter = new ComboBox<>(FXCollections.observableArrayList(
                "All plans", "Lifting", "Cardio", "Mixed"));
        planTypeFilter.setValue("All plans");
        ComboBox<WorkoutPlanChoice> planChoice = new ComboBox<>();
        Runnable refreshPlanChoices = () -> {
            try {
                SessionType filter = switch (planTypeFilter.getValue()) {
                    case "Lifting" -> SessionType.LIFTING;
                    case "Cardio" -> SessionType.CARDIO;
                    case "Mixed" -> SessionType.MIXED;
                    default -> null;
                };
                List<WorkoutPlan> plans = workoutPlanService.listPlans(activeProfile.getId(), filter);
                WorkoutPlanChoice selected = planChoice.getValue();
                List<WorkoutPlanChoice> choices = new ArrayList<>();
                WorkoutPlanChoice noPlanChoice = new WorkoutPlanChoice("No Plan", null);
                choices.add(noPlanChoice);
                plans.stream()
                        .map(plan -> new WorkoutPlanChoice(plan.getName(), plan))
                        .forEach(choices::add);
                planChoice.setItems(FXCollections.observableArrayList(choices));
                WorkoutPlanChoice matchingChoice = selected == null || selected.plan() == null
                        ? noPlanChoice
                        : choices.stream()
                                .filter(choice -> choice.plan() != null
                                        && choice.plan().getId().equals(selected.plan().getId()))
                                .findFirst()
                                .orElse(noPlanChoice);
                planChoice.setValue(matchingChoice);
            } catch (IOException exception) {
                showStorageError("Workout plans could not be loaded", exception);
            }
        };
        refreshPlanChoices.run();
        planTypeFilter.valueProperty().addListener(
                (observable, oldValue, selected) -> refreshPlanChoices.run());
        planChoice.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override protected void updateItem(WorkoutPlanChoice choice, boolean empty) {
                super.updateItem(choice, empty); setText(empty || choice == null ? null : choice.label());
            }
        });
        planChoice.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override protected void updateItem(WorkoutPlanChoice choice, boolean empty) {
                super.updateItem(choice, empty);
                setText(empty || choice == null ? "No Plan" : choice.label());
            }
        });
        ListView<WorkoutSession> sessions = new ListView<>();
        sessions.setPrefHeight(150);
        sessions.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(WorkoutSession session, boolean empty) {
                super.updateItem(session, empty);
                setText(empty || session == null ? null
                        : session.getType() + " · " + session.getDate() + " · " + formatSessionTime(session.getStartTime())
                        + " – " + (session.getEndTime() == null ? "Active" : formatSessionTime(session.getEndTime()))
                        + (session.getPlanName() == null ? "" : " · " + session.getPlanName()));
            }
        });

        ListView<LiftingSet> liftingSets = new ListView<>();
        liftingSets.setPrefHeight(130);
        liftingSets.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(LiftingSet set, boolean empty) {
                super.updateItem(set, empty);
                setText(empty || set == null ? null
                        : set.getExerciseName() + " - "
                        + formatWeight(ProfileService.convertWeight(set.getWeightKilograms(),
                                Profile.UnitPreference.METRIC, activeProfile.getPreferredUnits())) + " "
                        + (activeProfile.getPreferredUnits() == Profile.UnitPreference.METRIC ? "kg" : "lb")
                        + " x " + set.getReps());
            }
        });

        ListView<CardioEntry> cardioEntries = new ListView<>();
        cardioEntries.setPrefHeight(130);
        cardioEntries.setCellFactory(view -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(CardioEntry entry, boolean empty) {
                super.updateItem(entry, empty);
                setText(empty || entry == null ? null
                        : entry.getActivityName() + " - "
                        + entry.getDurationSeconds() / 60 + " min "
                        + entry.getDurationSeconds() % 60 + " sec");
            }
        });

        Button startStop = new Button("Start");
        TextField restDuration = new TextField(Integer.toString(RestTimer.DEFAULT_DURATION_SECONDS));
        restDuration.setPrefColumnCount(5);
        restDuration.setPromptText("seconds");
        restTimerDisplay = new Label("Rest timer ready");
        Label nextExercise = new Label("Next exercise: Choose an optional plan");
        Button startRestTimer = new Button("Start Rest Timer");
        Button resetRestTimer = new Button("Reset");
        startRestTimer.setOnAction(event -> {
            try {
                int seconds = WorkoutService.parsePositiveInteger(restDuration.getText(), "Rest duration");
                restTimer.start(Instant.now(), seconds);
                updateRestTimerDisplay();
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Check rest duration", exception.getMessage());
            }
        });
        resetRestTimer.setOnAction(event -> {
            restTimer.reset();
            restTimerDisplay.setText("Rest timer ready");
        });
        updateRestTimerDisplay();
        Button addSet = new Button("Add Set");
        Button editSet = new Button("Edit Set");
        Button deleteSet = new Button("Delete Set");
        Button addCardio = new Button("Add Cardio");
        Button editCardio = new Button("Edit Cardio");
        Button deleteCardio = new Button("Delete Cardio");
        Runnable refreshControls = () -> {
            WorkoutSession active = sessions.getItems().stream()
                    .filter(WorkoutSession::isActive)
                    .findFirst()
                    .orElse(null);
            startStop.setText(active == null ? "Start" : active.getLiftingSets().isEmpty()
                    && active.getCardioEntries().isEmpty() ? "Cancel" : "Stop");
            planTypeFilter.setDisable(active != null);
            planChoice.setDisable(active != null);

            WorkoutSession selected = sessions.getSelectionModel().getSelectedItem();
            boolean selectedActive = selected != null && selected.isActive();
            String nextPlanned = selectedActive ? selected.getNextPlannedExerciseName() : null;
            boolean nextIsCardio = nextPlanned != null && isCardioExercise(nextPlanned);
            if (!selectedActive || selected.getPlanName() == null) {
                addSet.setText("Add Set");
                addCardio.setText("Add Cardio");
            } else {
                addSet.setText(nextPlanned != null && !nextIsCardio
                        ? "Add Next Set" : "Add Extra Set");
                addCardio.setText(nextIsCardio ? "Add Next Cardio" : "Add Extra Cardio");
            }
            addSet.setDisable(!selectedActive);
            editSet.setDisable(!selectedActive);
            deleteSet.setDisable(!selectedActive);
            addCardio.setDisable(!selectedActive);
            editCardio.setDisable(!selectedActive);
            deleteCardio.setDisable(!selectedActive);

            if (active == null) {
                WorkoutPlanChoice chosenPlan = planChoice.getValue();
                nextExercise.setText(chosenPlan == null || chosenPlan.plan() == null
                        ? "Next exercise: No Plan selected"
                        : describeNextExercise(chosenPlan.plan().getExerciseNames().getFirst()));
            } else {
                String next = active.getNextPlannedExerciseName();
                nextExercise.setText(next == null
                        ? (active.getPlanName() == null
                                ? "Next exercise: Not following a plan"
                                : "Next exercise: Plan complete")
                        : describeNextExercise(next));
            }
        };
        planChoice.valueProperty().addListener(
                (observable, oldValue, selected) -> refreshControls.run());
        Runnable refreshSessions = () -> {
            try {
                List<WorkoutSession> values = workoutService.listSessions(activeProfile.getId());
                sessions.setItems(FXCollections.observableArrayList(values));
                int activeIndex = -1;
                for (int index = 0; index < values.size(); index++) {
                    if (values.get(index).isActive()) {
                        activeIndex = index;
                        break;
                    }
                }
                if (activeIndex >= 0) {
                    sessions.getSelectionModel().select(activeIndex);
                } else if (!values.isEmpty()) {
                    sessions.getSelectionModel().select(values.size() - 1);
                }
                refreshControls.run();
            } catch (IOException | IllegalArgumentException exception) {
                showStorageError("Workouts could not be loaded", exception);
            }
        };
        Runnable refreshEntries = () -> {
            WorkoutSession selected = sessions.getSelectionModel().getSelectedItem();
            liftingSets.setItems(FXCollections.observableArrayList(
                    selected == null ? List.of() : selected.getLiftingSets()));
            cardioEntries.setItems(FXCollections.observableArrayList(
                    selected == null ? List.of() : selected.getCardioEntries()));
        };
        sessions.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selected) -> {
                    refreshEntries.run();
                    refreshControls.run();
                });

        startStop.setOnAction(event -> {
            try {
                WorkoutSession active = sessions.getItems().stream()
                        .filter(WorkoutSession::isActive)
                        .findFirst()
                        .orElse(null);
                if (active == null) {
                    WorkoutPlanChoice selectedPlan = planChoice.getValue();
                    if (selectedPlan == null || selectedPlan.plan() == null) {
                        workoutService.startSession(activeProfile.getId(), SessionType.MIXED);
                    } else {
                        workoutService.startSession(activeProfile.getId(), selectedPlan.plan().getId());
                    }
                } else if (active.getLiftingSets().isEmpty() && active.getCardioEntries().isEmpty()) {
                    workoutService.cancelEmptySession(activeProfile.getId(), active.getId());
                } else {
                    WorkoutSession finished = workoutService.finishSession(activeProfile.getId(), active.getId());
                    if (finished.getPlanName() == null) {
                        offerSaveWorkoutAsPlan(finished, planTypeFilter, planChoice, refreshPlanChoices);
                    }
                }
                activeProfile = profileService.selectProfile(activeProfile.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Profile no longer exists."));
                refreshWorkoutAlerts();
                refreshSessions.run();
            } catch (IOException exception) {
                showStorageError("Workout could not be updated", exception);
            } catch (IllegalArgumentException exception) {
                showMessage(Alert.AlertType.WARNING, "Workout unavailable", exception.getMessage());
            }
        });

        addSet.setOnAction(event -> addLiftingSet(sessions, refreshSessions));
        editSet.setOnAction(event -> editLiftingSet(sessions, liftingSets, refreshSessions));
        deleteSet.setOnAction(event -> deleteLiftingSet(sessions, liftingSets, refreshSessions));
        HBox setActions = new HBox(8, addSet, editSet, deleteSet);

        addCardio.setOnAction(event -> addCardio(sessions, refreshSessions));
        editCardio.setOnAction(event -> editCardio(sessions, cardioEntries, refreshSessions));
        deleteCardio.setOnAction(event -> deleteCardio(sessions, cardioEntries, refreshSessions));
        HBox cardioActions = new HBox(8, addCardio, editCardio, deleteCardio);

        Button back = new Button("Back");
        back.setOnAction(event -> showActiveProfile());
        VBox liftingSection = new VBox(6, new Label("Lifting sets"), liftingSets, setActions);
        VBox cardioSection = new VBox(6, new Label("Cardio entries"), cardioEntries, cardioActions);
        VBox content = new VBox(8, heading,
                new HBox(8, new Label("Rest timer (seconds)"), restDuration, startRestTimer,
                        resetRestTimer, restTimerDisplay),
                new HBox(10, new Label("Plan type"), planTypeFilter,
                        new Label("Plan"), planChoice, startStop),
                nextExercise,
                new Label("Sessions"), sessions, liftingSection, cardioSection, back);
        content.setPadding(new Insets(20));
        refreshSessions.run();
        setThemedScene(new Scene(content, 720, 710));
    }

    private void offerSaveWorkoutAsPlan(WorkoutSession session, ComboBox<String> planTypeFilter,
                                       ComboBox<WorkoutPlanChoice> planChoice,
                                       Runnable refreshPlanChoices) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Would you like to save this workout as a new workout plan?",
                ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Save Workout Plan");
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        String planName = showUniquePlanNameDialog(
                "Save Workout as Plan", "Plan name:", "", null);
        if (planName == null) {
            return;
        }
        try {
            WorkoutPlan plan = workoutPlanService.createPlan(
                    activeProfile.getId(), planName,
                    workoutPlanService.getExerciseNamesFromSession(session));
            showMessage(Alert.AlertType.INFORMATION, "Workout plan created",
                    "\"" + plan.getName() + "\" was added to your workout plans.");
            planTypeFilter.setValue("All plans");
            refreshPlanChoices.run();
            planChoice.getItems().stream()
                    .filter(choice -> choice.plan() != null
                            && choice.plan().getId().equals(plan.getId()))
                    .findFirst()
                    .ifPresent(planChoice::setValue);
        } catch (IOException exception) {
            showStorageError("Workout plan could not be saved", exception);
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Check workout plan", exception.getMessage());
        }
    }

    private void refreshWorkoutAlerts() {
        if (activeProfile == null) {
            alertSessionId = null;
            hydrationReminderSchedule.stop();
            return;
        }
        try {
            WorkoutSession active = workoutService.listSessions(activeProfile.getId()).stream()
                    .filter(WorkoutSession::isActive).findFirst().orElse(null);
            if (active == null) {
                alertSessionId = null;
                hydrationReminderSchedule.stop();
            } else if (!active.getId().equals(alertSessionId)) {
                alertSessionId = active.getId();
                hydrationReminderSchedule.start(active.getId(), Instant.parse(active.getStartTime()),
                        activeProfile.getHydrationReminderIntervalMinutes(), Instant.now());
            }
        } catch (IOException | RuntimeException exception) {
            alertSessionId = null;
            hydrationReminderSchedule.stop();
        }
    }

    private void tickWorkoutAlerts() {
        Instant now = Instant.now();
        if (restTimer.poll(now)) {
            if (restTimerDisplay != null) restTimerDisplay.setText("Rest complete");
            notifyWorkout("Rest timer complete", "Your rest period is over.", true);
        } else if (restTimer.isRunning()) {
            updateRestTimerDisplay();
        }
        if (hydrationReminderSchedule.poll(alertSessionId, now)) {
            notifyWorkout("Hydration reminder", "Take a moment to drink some water.", false);
        }
    }

    private void updateRestTimerDisplay() {
        if (restTimerDisplay == null) return;
        if (!restTimer.isRunning()) {
            restTimerDisplay.setText("Rest timer ready");
            return;
        }
        long remaining = restTimer.remainingSeconds(Instant.now());
        restTimerDisplay.setText("Time remaining: " + (remaining / 60) + ":" + String.format("%02d", remaining % 60));
    }

    private void notifyWorkout(String title, String message, boolean playSound) {
        NotificationPreference preference = activeProfile == null
                ? NotificationPreference.DESKTOP : activeProfile.getNotificationPreference();
        workoutNotifier.notify(preference, title, message, playSound);
    }

    private boolean isCardioExercise(String exerciseName) {
        try {
            return exerciseService.getAllExercises(activeProfile).stream()
                .filter(exercise -> exercise.getName().equalsIgnoreCase(exerciseName))
                .findFirst()
                .map(exercise -> exercise.getType() == Exercise.Type.CARDIO)
                .orElse(false);
        } catch (IOException exception) {
            showStorageError("Exercises could not be loaded", exception);
            return false;
        }
    }

    private String describeNextExercise(String exerciseName) {
        return "Next exercise: " + (isCardioExercise(exerciseName) ? "Cardio" : "Strength")
                + " — " + exerciseName;
    }

    private void addLiftingSet(ListView<WorkoutSession> sessions, Runnable refreshSessions) {
        WorkoutSession session = sessions.getSelectionModel().getSelectedItem();
        if (session == null) return;
        String suggestedExercise = session.getNextPlannedExerciseName();
        if (suggestedExercise == null || isCardioExercise(suggestedExercise)) {
            suggestedExercise = "";
        }
        List<String> availableExercises = session.getPlanName() == null
                ? exerciseService.searchByType(Exercise.Type.STRENGTH).stream()
                        .map(Exercise::getName).toList()
                : null;
        String[] values = showLiftingSetDialog(
                "Add Lifting Set", suggestedExercise, "", "", availableExercises);
        if (values == null) return;
        try {
            workoutService.addLiftingSet(activeProfile.getId(), session.getId(), values[0],
                    ProfileService.convertWeight(WorkoutService.parsePositiveWeight(values[1]),
                            activeProfile.getPreferredUnits(), Profile.UnitPreference.METRIC),
                    WorkoutService.parsePositiveInteger(values[2], "Reps"));
            refreshSessions.run();
        } catch (IOException exception) {
            showStorageError("Set could not be saved", exception);
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Check set details", exception.getMessage());
        }
    }

    private void editLiftingSet(ListView<WorkoutSession> sessions, ListView<LiftingSet> sets,
                                Runnable refreshSessions) {
        WorkoutSession session = sessions.getSelectionModel().getSelectedItem();
        LiftingSet set = sets.getSelectionModel().getSelectedItem();
        if (session == null || set == null) return;
        String[] values = showLiftingSetDialog("Edit Lifting Set", set.getExerciseName(),
                formatWeight(ProfileService.convertWeight(set.getWeightKilograms(),
                        Profile.UnitPreference.METRIC, activeProfile.getPreferredUnits())),
                Integer.toString(set.getReps()));
        if (values == null) return;
        try {
            workoutService.updateLiftingSet(activeProfile.getId(), session.getId(), set.getId(), values[0],
                    ProfileService.convertWeight(WorkoutService.parsePositiveWeight(values[1]),
                            activeProfile.getPreferredUnits(), Profile.UnitPreference.METRIC),
                    WorkoutService.parsePositiveInteger(values[2], "Reps"));
            refreshSessions.run();
        } catch (IOException exception) {
            showStorageError("Set could not be updated", exception);
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Check set details", exception.getMessage());
        }
    }

    private void deleteLiftingSet(ListView<WorkoutSession> sessions, ListView<LiftingSet> sets,
                                  Runnable refreshSessions) {
        WorkoutSession session = sessions.getSelectionModel().getSelectedItem();
        LiftingSet set = sets.getSelectionModel().getSelectedItem();
        if (session == null || set == null) return;
        try {
            workoutService.deleteLiftingSet(activeProfile.getId(), session.getId(), set.getId());
            refreshSessions.run();
        } catch (IOException exception) {
            showStorageError("Set could not be deleted", exception);
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Set unavailable", exception.getMessage());
        }
    }

    private void addCardio(ListView<WorkoutSession> sessions, Runnable refreshSessions) {
        WorkoutSession session = sessions.getSelectionModel().getSelectedItem();
        if (session == null) return;
        String suggestedActivity = session.getNextPlannedExerciseName();
        if (suggestedActivity == null || !isCardioExercise(suggestedActivity)) {
            suggestedActivity = "";
        }
        List<String> availableActivities = session.getPlanName() == null
                ? exerciseService.searchByType(Exercise.Type.CARDIO).stream()
                        .map(Exercise::getName).toList()
                : null;
        String[] values = showCardioDialog(
                "Add Cardio Entry", suggestedActivity, "", availableActivities);
        if (values == null) return;
        try {
            int durationSeconds = (int) Math.round(
                    WorkoutService.parsePositiveDurationMinutes(values[1]) * 60);
            workoutService.addCardioEntry(activeProfile.getId(), session.getId(), values[0], durationSeconds);
            refreshSessions.run();
        } catch (IOException exception) {
            showStorageError("Cardio entry could not be saved", exception);
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Check cardio details", exception.getMessage());
        }
    }

    private void editCardio(ListView<WorkoutSession> sessions, ListView<CardioEntry> entries,
                            Runnable refreshSessions) {
        WorkoutSession session = sessions.getSelectionModel().getSelectedItem();
        CardioEntry entry = entries.getSelectionModel().getSelectedItem();
        if (session == null || entry == null) return;
        String[] values = showCardioDialog("Edit Cardio Entry", entry.getActivityName(),
                formatMeasurement(entry.getDurationSeconds() / 60.0));
        if (values == null) return;
        try {
            int durationSeconds = (int) Math.round(
                    WorkoutService.parsePositiveDurationMinutes(values[1]) * 60);
            workoutService.updateCardioEntry(activeProfile.getId(), session.getId(), entry.getId(),
                    values[0], durationSeconds);
            refreshSessions.run();
        } catch (IOException exception) {
            showStorageError("Cardio entry could not be updated", exception);
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Check cardio details", exception.getMessage());
        }
    }

    private void deleteCardio(ListView<WorkoutSession> sessions, ListView<CardioEntry> entries,
                              Runnable refreshSessions) {
        WorkoutSession session = sessions.getSelectionModel().getSelectedItem();
        CardioEntry entry = entries.getSelectionModel().getSelectedItem();
        if (session == null || entry == null) return;
        try {
            workoutService.deleteCardioEntry(activeProfile.getId(), session.getId(), entry.getId());
            refreshSessions.run();
        } catch (IOException exception) {
            showStorageError("Cardio entry could not be deleted", exception);
        } catch (IllegalArgumentException exception) {
            showMessage(Alert.AlertType.WARNING, "Cardio entry unavailable", exception.getMessage());
        }
    }

    private String[] showLiftingSetDialog(String title, String exerciseDefault,
                                          String weightDefault, String repsDefault) {
        return showLiftingSetDialog(title, exerciseDefault, weightDefault, repsDefault, null);
    }

    private String[] showLiftingSetDialog(String title, String exerciseDefault,
                                          String weightDefault, String repsDefault,
                                          List<String> exerciseOptions) {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final TextField exerciseField;
        final ComboBox<String> exerciseChoice;
        final javafx.scene.Node exerciseInput;
        if (exerciseOptions == null) {
            exerciseField = new TextField(exerciseDefault);
            exerciseField.setPromptText("Exercise name");
            exerciseChoice = null;
            exerciseInput = exerciseField;
        } else {
            exerciseField = null;
            exerciseChoice = new ComboBox<>(FXCollections.observableArrayList(exerciseOptions));
            exerciseChoice.setPromptText("Choose an exercise");
            if (exerciseOptions.contains(exerciseDefault)) {
                exerciseChoice.setValue(exerciseDefault);
            }
            exerciseInput = exerciseChoice;
        }
        TextField weight = new TextField(weightDefault);
        weight.setPromptText(activeProfile.getPreferredUnits() == Profile.UnitPreference.METRIC
                ? "Weight in kilograms" : "Weight in pounds");
        TextField reps = new TextField(repsDefault);
        reps.setPromptText("Number of reps");
        Label error = new Label();
        error.setStyle("-fx-text-fill: #b00020;");

        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(10);
        fields.addRow(0, new Label("Exercise"), exerciseInput);
        fields.addRow(1, new Label("Weight"), weight);
        fields.addRow(2, new Label("Reps"), reps);
        fields.add(error, 0, 3, 2, 1);
        pane.setContent(fields);

        Button ok = (Button) pane.lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                String exerciseName = exerciseField == null
                        ? exerciseChoice.getValue() : exerciseField.getText();
                if (exerciseName == null || exerciseName.trim().isEmpty()) {
                    throw new IllegalArgumentException("Exercise is required.");
                }
                double weightValue = WorkoutService.parsePositiveWeight(weight.getText());
                int repsValue = WorkoutService.parsePositiveInteger(reps.getText(), "Reps");
                dialog.setResult(new String[]{exerciseName.trim(),
                        Double.toString(weightValue), Integer.toString(repsValue)});
            } catch (IllegalArgumentException exception) {
                error.setText(exception.getMessage());
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? dialog.getResult() : null);
        return dialog.showAndWait().orElse(null);
    }

    private String[] showCardioDialog(String title, String activityDefault, String durationDefault) {
        return showCardioDialog(title, activityDefault, durationDefault, null);
    }

    private String[] showCardioDialog(String title, String activityDefault, String durationDefault,
                                      List<String> activityOptions) {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final TextField activityField;
        final ComboBox<String> activityChoice;
        final javafx.scene.Node activityInput;
        if (activityOptions == null) {
            activityField = new TextField(activityDefault);
            activityField.setPromptText("Activity name");
            activityChoice = null;
            activityInput = activityField;
        } else {
            activityField = null;
            activityChoice = new ComboBox<>(FXCollections.observableArrayList(activityOptions));
            activityChoice.setPromptText("Choose a cardio activity");
            if (activityOptions.contains(activityDefault)) {
                activityChoice.setValue(activityDefault);
            }
            activityInput = activityChoice;
        }
        TextField duration = new TextField(durationDefault);
        duration.setPromptText("Duration in minutes");
        Label error = new Label();
        error.setStyle("-fx-text-fill: #b00020;");

        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(10);
        fields.addRow(0, new Label("Cardio activity"), activityInput);
        fields.addRow(1, new Label("Duration"), duration);
        fields.add(error, 0, 2, 2, 1);
        pane.setContent(fields);

        Button ok = (Button) pane.lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                String activityName = activityField == null
                        ? activityChoice.getValue() : activityField.getText();
                if (activityName == null || activityName.trim().isEmpty()) {
                    throw new IllegalArgumentException("Cardio activity is required.");
                }
                double durationValue = WorkoutService.parsePositiveDurationMinutes(duration.getText());
                dialog.setResult(new String[]{activityName.trim(),
                        Double.toString(durationValue)});
            } catch (IllegalArgumentException exception) {
                error.setText(exception.getMessage());
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? dialog.getResult() : null);
        return dialog.showAndWait().orElse(null);
    }

    private static String formatWeight(double kilograms) {
        return String.format(Locale.ROOT, "%.1f", kilograms);
    }

    private static String formatSessionTime(String isoTime) {
        if (isoTime == null) return "Not recorded";
        try {
            return DateTimeFormatter.ofPattern("h:mm:ss a")
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.parse(isoTime));
        } catch (RuntimeException exception) {
            return isoTime;
        }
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

    private void exportProfile(Profile profile) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Profile");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Buff Stooges profile (*.json)", "*.json"));
        String safeName = profile.getName().replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        chooser.setInitialFileName((safeName.isBlank() ? "profile" : safeName) + ".json");
        java.io.File destination = chooser.showSaveDialog(stage);
        if (destination == null) {
            return;
        }
        Path path = destination.toPath();
        try {
            profileService.exportProfile(profile.getId(), path);
            showMessage(Alert.AlertType.INFORMATION, "Profile exported",
                    "Profile data was exported to " + path);
        } catch (IOException | IllegalArgumentException exception) {
            showStorageError("Profile could not be exported", exception);
        }
    }

    private void importProfile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import Profile");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Buff Stooges profile (*.json)", "*.json"));
        java.io.File source = chooser.showOpenDialog(stage);
        if (source == null) {
            return;
        }
        try {
            Profile imported = profileService.importProfile(source.toPath());
            profiles.clear();
            profiles.addAll(profileService.listProfiles());
            showProfilePicker();
            showMessage(Alert.AlertType.INFORMATION, "Profile imported",
                    imported.getName() + " was imported as a separate profile.");
        } catch (IOException | IllegalArgumentException exception) {
            showStorageError("Profile could not be imported", exception);
        }
    }

    private static void convertField(TextField field, Profile.UnitPreference from,
                                     Profile.UnitPreference to, boolean isHeight) {
        try {
            double value = Double.parseDouble(field.getText().trim());
            double converted = isHeight
                    ? ProfileService.convertHeight(value, from, to)
                    : ProfileService.convertWeight(value, from, to);
            field.setText(formatMeasurement(converted));
        } catch (NumberFormatException ignored) {
            // Keep invalid text visible so the save action can report the field to the user.
        }
    }

    private static String formatMeasurement(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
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
