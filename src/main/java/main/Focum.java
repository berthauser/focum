package main;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


public class Focum extends Application {

	public void start(Stage stage) throws IOException {
    	String fxmlFile = "/resources/fxml/splash.fxml";
		FXMLLoader loader = new FXMLLoader();
		Parent root = (Parent) loader.load(getClass().getResourceAsStream(fxmlFile));
    	
    	Scene scene = new Scene(root,630,270);
        scene.getStylesheets().add("/resources/styles/style.css");
		
        stage.setResizable(false);
		stage.setAlwaysOnTop(true);
		final Rectangle2D bounds = Screen.getPrimary().getBounds();
		stage.setX(bounds.getMinX() + bounds.getWidth() / 2 - 630 / 2);
		stage.setY(bounds.getMinY() + bounds.getHeight() / 2 - 270 / 2);
		stage.setScene(scene);
		stage.initStyle(StageStyle.UNDECORATED);
		stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}