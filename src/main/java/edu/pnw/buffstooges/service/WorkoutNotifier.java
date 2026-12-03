package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.NotificationPreference;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;

/** Presents workout alerts through the profile's preferred desktop or in-app channel. */
public final class WorkoutNotifier {
    private final Stage owner;
    private TrayIcon trayIcon;

    public WorkoutNotifier(Stage owner) {
        this.owner = owner;
    }

    public void notify(NotificationPreference preference, String title, String message, boolean playSound) {
        if (playSound) java.awt.Toolkit.getDefaultToolkit().beep();
        boolean desktopRequested = preference == NotificationPreference.DESKTOP;
        if (desktopRequested && showDesktop(title, message)) return;
        showInApp(title, message);
    }

    private boolean showDesktop(String title, String message) {
        try {
            if (!SystemTray.isSupported()) return false;
            if (trayIcon == null) {
                BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = image.createGraphics();
                graphics.setColor(new Color(38, 80, 120));
                graphics.fillRoundRect(0, 0, 16, 16, 4, 4);
                graphics.setColor(Color.WHITE);
                graphics.drawString("B", 4, 12);
                graphics.dispose();
                trayIcon = new TrayIcon(image, "Buff Stooges");
                trayIcon.setImageAutoSize(true);
                SystemTray.getSystemTray().add(trayIcon);
            }
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
            return true;
        } catch (AWTException | RuntimeException exception) {
            return false;
        }
    }

    private void showInApp(String title, String message) {
        Stage toast = new Stage(StageStyle.UNDECORATED);
        toast.initOwner(owner);
        toast.setAlwaysOnTop(true);
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label body = new Label(message);
        body.setWrapText(true);
        body.setStyle("-fx-text-fill: white;");
        VBox card = new VBox(6, heading, body);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #263238; -fx-background-radius: 8;");
        toast.setScene(new Scene(card, 300, 92));
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        toast.setX(bounds.getMaxX() - 320);
        toast.setY(bounds.getMaxY() - 112);
        toast.show();
        PauseTransition timeout = new PauseTransition(Duration.seconds(6));
        timeout.setOnFinished(event -> toast.close());
        timeout.play();
    }
}
