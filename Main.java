//J&B College GPA Calculator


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



class GpaCalculator {

    private double totalQualityPoints = 0; // sum of (grade points * credit hours)
    private int totalCreditHours = 0;

    // Converts a letter grade to grade points. Returns -1 if the grade isn't recognized.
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

    // Adds one course to the totals.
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

    // Returns the weighted GPA, or 0 if no courses were added.
    public double getGpa() {
        if (totalCreditHours == 0) {
            return 0;
        }
        return totalQualityPoints / totalCreditHours;
    }

    // Clears everything so the calculator can be reused without restarting the program.
    public void reset() {
        totalQualityPoints = 0;
        totalCreditHours = 0;
    }
}


//Establishes the GUI and its parameters
public class Main extends Application {

    
    private static final double WIDTH = 960;
    private static final double HEIGHT = 500;

    // Launches the JavaFX application
    public static void main(String[] args) {
        launch(args);
    }

    
    public void start(Stage stage) {

        // First looks for the program background in the project folder directory searching for the "GPA Calculator Template" png file. 
        // If it doesn't find it, it looks in then checks the directory of the .class file.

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

        // A Pane places children at exact x/y positions,
        Pane background = new Pane();

        ImageView backGround = new ImageView(backgroundImage);
        background.getChildren().add(backGround);

        TextField hBox1 = makeBox(288, 175, 80, 5);
        TextField gBox1 = makeBox(410, 175, 80, 5);

        TextField hBox2 = makeBox(288, 240, 80, 5);
        TextField gBox2 = makeBox(410, 240, 80, 5);

        TextField hBox3 = makeBox(288, 305, 80, 5);
        TextField gBox3 = makeBox(410, 305, 80, 5);

        TextField hBox4 = makeBox(288, 370, 80, 5);
        TextField gBox4 = makeBox(410, 370, 80, 5);

        TextField hBox5 = makeBox(288, 435, 80, 5);
        TextField gBox5 = makeBox(410, 435, 80, 5);

        TextField hBox6 = makeBox(540, 175, 80, 5);
        TextField gBox6 = makeBox(665, 175, 80, 5);

        TextField hBox7 = makeBox(540, 240, 80, 5);
        TextField gBox7 = makeBox(665, 240, 80, 5);

        TextField hBox8 = makeBox(540, 305, 80, 5);
        TextField gBox8 = makeBox(665, 305, 80, 5);

        TextField hBox9 = makeBox(540, 370, 80, 5);
        TextField gBox9 = makeBox(665, 370, 80, 5);

        TextField hBox10 = makeBox(540, 435, 80, 5);
        TextField gBox10 = makeBox(665, 435, 80, 5);

        // Ability to edit the GPA box is disabled so that it can only be changed by the program.
        TextField gpaBox = makeBox(786, 110, 162, 130);
        gpaBox.setEditable(false); 

        // Where the GUI is connected to the GPA calculator class and the calculations are performed.

        // Put the boxes in arrays so you can loop over them.
        // hourBoxes[i] and gradeBoxes[i] are the same course or row.
        TextField[] hourBoxes = {hBox1, hBox2, hBox3, hBox4, hBox5,
                                 hBox6, hBox7, hBox8, hBox9, hBox10};
        TextField[] gradeBoxes = {gBox1, gBox2, gBox3, gBox4, gBox5,
                                  gBox6, gBox7, gBox8, gBox9, gBox10};

        GpaCalculator calculator = new GpaCalculator();

        // Sets the font style, size, and centering for the grade and hour boxes
        Font boxFont = Font.font("Times New Roman", 30);
        for (int i = 0; i < hourBoxes.length; i++) {
            hourBoxes[i].setFont(boxFont);
            gradeBoxes[i].setFont(boxFont);

            hourBoxes[i].setAlignment(Pos.CENTER);
            gradeBoxes[i].setAlignment(Pos.CENTER);
        }

        // Sets the font style, size, and centering for the GPA box
        gpaBox.setFont(Font.font("Times New Roman", FontWeight.BOLD, 50));
        gpaBox.setAlignment(Pos.CENTER);

        // Sets the font style, size, and centering for the Calculate GPA button
        Button calcButton = new Button("Calculate GPA");
        calcButton.relocate(780, 337);
        calcButton.setPrefSize(165, 150);
        calcButton.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        // Responsible for finding the calculations when the button is pressed. 
        // It also checks for errors and then displays them in a pop-up message box.
        calcButton.setOnAction(e -> {
            calculator.reset(); 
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
                    showMessage(stage, Alert.AlertType.ERROR, "Error",
                            "Course " + (i + 1) + ": credit hours must be a whole number.");
                    return;
                } catch (IllegalArgumentException ex) {
                    showMessage(stage, Alert.AlertType.ERROR, "Error",
                            "Course " + (i + 1) + ": " + ex.getMessage());
                    return;
                }
            }

            if (coursesEntered == 0) {
                showMessage(stage, Alert.AlertType.ERROR, "Error",
                        "Enter at least one course.");
                return;
            }

            gpaBox.setText(String.format("%.2f", calculator.getGpa()));
        });

        // Adds the boxes and button in a layer over the background image
        background.getChildren().addAll(hourBoxes);
        background.getChildren().addAll(gradeBoxes);
        background.getChildren().addAll(gpaBox, calcButton);

        // Creates the scene and shows the window
        Scene scene = new Scene(background, WIDTH, HEIGHT);
        stage.setTitle("J&B College GPA Calculator");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
            
    }

    // Creates a text box at an exact position and a specific size
    private static TextField makeBox(double x, double y, double width, double height) {
        TextField box = new TextField();
        box.relocate(x, y);
        box.setPrefSize(width, height);
        return box;
    }

    // Shows a pop-up message when called upon in the program. It can be used for errors, warnings, or information.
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