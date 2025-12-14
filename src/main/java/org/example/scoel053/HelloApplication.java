package org.example.scoel053;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main application class for the Ticket Machine application.
 * This class extends {@link Application} and serves as the entry point
 * for the JavaFX application.
 * 
 * <p>The Ticket Machine allows users to purchase train or bus tickets
 * with various options including destination selection, ticket type,
 * passenger category, and quantity.</p>
 * 
 * <h2>Application Features:</h2>
 * <ul>
 *   <li>Train and Bus ticket purchasing</li>
 *   <li>Multiple destination options</li>
 *   <li>One-way and return ticket options</li>
 *   <li>Adult, Child, and Senior pricing</li>
 *   <li>Real-time price calculation</li>
 *   <li>Purchase receipt generation</li>
 * </ul>
 * 
 * @author SCOEL053 Lab
 * @version 1.0
 * @see javafx.application.Application
 */
public class HelloApplication extends Application {
    
    /**
     * The main entry point for the JavaFX application.
     * This method is called after the system is ready for the application to begin running.
     * 
     * <p>It loads the FXML file, creates the scene with specified dimensions,
     * and displays the primary stage.</p>
     * 
     * @param stage the primary stage for this application, onto which
     *              the application scene can be set
     * @throws IOException if the FXML file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 450, 800);
        stage.setTitle("🎫 Ticket Machine - Train & Bus Tickets");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /**
     * The main method which serves as the entry point for the application.
     * It calls {@link #launch()} to start the JavaFX application lifecycle.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        launch();
    }
}