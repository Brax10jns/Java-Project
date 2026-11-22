// Main.java (JavaFX version)

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.File;

public class Main extends Application {

    // Same window size as the Swing version
    private static final double WIDTH = 1920;
    private static final double HEIGHT = 1080;

    public static void main(String[] args) {
        launch(args); // starts JavaFX and calls start(...)
    }

    @Override
    public void start(Stage stage) {

        // Look for the image in the working directory first,
        // then next to the compiled class file.
        File imageFile = new File("GPA Calculator Template.png");
        if (!imageFile.exists()) {
            try {
                File classDir = new File(Main.class.getProtectionDomain()
                        .getCodeSource().getLocation().toURI());
                if (classDir.isFile()) classDir = classDir.getParentFile();
                imageFile = new File(classDir, "GPA Calculator Template.png");
            } catch (Exception ignored) { }
        }
        Image backgroundImage = new Image(imageFile.toURI().toString());

        if (backgroundImage.isError() || backgroundImage.getWidth() <= 0) {
            // Warn, but keep running so the calculator still works
            showMessage(null, Alert.AlertType.WARNING, "Image Warning",
                    "Could not load the image:\n"
                            + imageFile.getAbsolutePath()
                            + "\n\nThe calculator will open without the background.");
        }

        // A Pane places children at exact x/y positions,
        // just like a JPanel with setLayout(null).
        Pane background = new Pane();

        // The background picture, stretched to fill the window
        // (replaces the paintComponent override).
        ImageView bgView = new ImageView(backgroundImage);
        bgView.setFitWidth(WIDTH);
        bgView.setFitHeight(HEIGHT);
        background.getChildren().add(bgView);

        TextField hBox1 = makeBox(414, 295, 172, 101);
        TextField gBox1 = makeBox(596, 295, 172, 101);

        TextField hBox2 = makeBox(414, 406, 172, 101);
        TextField gBox2 = makeBox(596, 406, 172, 101);

        TextField hBox3 = makeBox(414, 518, 172, 101);
        TextField gBox3 = makeBox(596, 518, 172, 101);

        TextField hBox4 = makeBox(414, 630, 172, 101);
        TextField gBox4 = makeBox(596, 630, 172, 101);

        TextField hBox5 = makeBox(414, 742, 172, 101);
        TextField gBox5 = makeBox(596, 742, 172, 101);

        TextField hBox6 = makeBox(798, 295, 172, 101);
        TextField gBox6 = makeBox(980, 295, 172, 101);

        TextField hBox7 = makeBox(798, 406, 172, 101);
        TextField gBox7 = makeBox(980, 406, 172, 101);

        TextField hBox8 = makeBox(798, 518, 172, 101);
        TextField gBox8 = makeBox(980, 518, 172, 101);

        TextField hBox9 = makeBox(798, 630, 172, 101);
        TextField gBox9 = makeBox(980, 630, 172, 101);

        TextField hBox10 = makeBox(798, 742, 172, 101);
        TextField gBox10 = makeBox(980, 742, 172, 101);

        TextField gpaBox = makeBox(1185, 184, 238, 166);
        gpaBox.setEditable(false); // output only, the user shouldn't type here

        // ---------- connect the GUI to GpaCalculator ----------

        // Put the boxes in arrays so we can loop over them.
        // hourBoxes[i] and gradeBoxes[i] are the same course (row).
        TextField[] hourBoxes = {hBox1, hBox2, hBox3, hBox4, hBox5,
                                 hBox6, hBox7, hBox8, hBox9, hBox10};
        TextField[] gradeBoxes = {gBox1, gBox2, gBox3, gBox4, gBox5,
                                  gBox6, gBox7, gBox8, gBox9, gBox10};

        GpaCalculator calculator = new GpaCalculator();

        Font boxFont = Font.font("Times New Roman", 44);
        for (int i = 0; i < hourBoxes.length; i++) {
            hourBoxes[i].setFont(boxFont);
            gradeBoxes[i].setFont(boxFont);

            hourBoxes[i].setAlignment(Pos.CENTER);
            gradeBoxes[i].setAlignment(Pos.CENTER);
        }

        gpaBox.setFont(Font.font("Times New Roman", FontWeight.BOLD, 60));
        gpaBox.setAlignment(Pos.CENTER);

        Button calcButton = new Button("Calculate GPA");
        calcButton.relocate(1185, 370);
        calcButton.setPrefSize(238, 60);
        calcButton.setFont(Font.font("Arial", FontWeight.BOLD, 25));

        calcButton.setOnAction(e -> {
            calculator.reset(); // start fresh each time the button is clicked
            int coursesEntered = 0;

            for (int i = 0; i < hourBoxes.length; i++) {
                String hoursText = hourBoxes[i].getText().trim();
                String gradeText = gradeBoxes[i].getText().trim();

                if (hoursText.isEmpty() && gradeText.isEmpty()) {
                    continue;
                }

                try {
                    int hours = Integer.parseInt(hoursText);
                    calculator.addCourse(hours, gradeText);
                    coursesEntered++;
                } catch (NumberFormatException ex) {
                    showMessage(stage, Alert.AlertType.ERROR, "Input Error",
                            "Course " + (i + 1) + ": credit hours must be a whole number.");
                    return;
                } catch (IllegalArgumentException ex) {
                    showMessage(stage, Alert.AlertType.ERROR, "Input Error",
                            "Course " + (i + 1) + ": " + ex.getMessage());
                    return;
                }
            }

            if (coursesEntered == 0) {
                showMessage(stage, Alert.AlertType.ERROR, "Input Error",
                        "Enter at least one course.");
                return;
            }

            gpaBox.setText(String.format("%.2f", calculator.getGpa()));
        });

        // Add everything on top of the background image
        background.getChildren().addAll(hourBoxes);
        background.getChildren().addAll(gradeBoxes);
        background.getChildren().addAll(gpaBox, calcButton);

        Scene scene = new Scene(background, WIDTH, HEIGHT);
        stage.setTitle("College GPA Calculator");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show(); // closing the window exits the program by default
    }

    /** Creates a text box at an exact position and size (like setBounds in Swing). */
    private static TextField makeBox(double x, double y, double width, double height) {
        TextField box = new TextField();
        box.relocate(x, y);
        box.setPrefSize(width, height);
        return box;
    }

    /** Shows a pop-up message (replaces JOptionPane.showMessageDialog). */
    private static void showMessage(Stage owner, Alert.AlertType type,
                                    String title, String message) {
        Alert alert = new Alert(type);
        if (owner != null) alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

/**
 * Handles all of the GPA math. It has no Scanner and no println,
 * so the GUI (or any other class) can use it.
 */
class GpaCalculator {

    private double totalQualityPoints = 0; // sum of (grade points * credit hours)
    private int totalCreditHours = 0;

    /** Converts a letter grade to grade points. Returns -1 if the grade isn't recognized. */
    public static double gradeToPoints(String grade) {
        grade = grade.trim().toUpperCase();

        if (grade.equals("A")) {
            return 4.0;
        } else if (grade.equals("B")) {
            return 3.0;
        } else if (grade.equals("C")) {
            return 2.0;
        } else if (grade.equals("D")) {
            return 1.0;
        } else if (grade.equals("F")) {
            return 0.0;
        } else {
            return -1;
        }
    }

    /** Adds one course to the running totals. */
    public void addCourse(int creditHours, String grade) {
        double points = gradeToPoints(grade);
        if (points < 0) {
            throw new IllegalArgumentException("Invalid letter grade: " + grade);
        }
        if (creditHours <= 0) {
            throw new IllegalArgumentException("Credit hours must be greater than 0.");
        }
        totalQualityPoints += points * creditHours;
        totalCreditHours += creditHours;
    }

    /** Returns the credit-weighted GPA, or 0 if no courses were added. */
    public double getGpa() {
        if (totalCreditHours == 0) {
            return 0;
        }
        return totalQualityPoints / totalCreditHours;
    }

    /** Clears everything so the calculator can be reused. */
    public void reset() {
        totalQualityPoints = 0;
        totalCreditHours = 0;
    }
}