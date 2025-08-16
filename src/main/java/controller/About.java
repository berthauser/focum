package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class About {
	@FXML
	private Button btnCerrar;
	@FXML
	private Label lblJava;
	@FXML
	private Label lblJavaFX;

	public About() {

	}
	
	@FXML
	private void initialize() {

		String javaVersion = System.getProperty("java.version");
		String javafxVersion = System.getProperty("javafx.version");
		lblJava.setText("Versión de Java: " + javaVersion + ".");
		lblJavaFX.setText("Versión de JavaFX: " + javafxVersion + ".");

		//	btnCerrar.setOnAction(event -> {
		//		((Node) event.getSource()).getScene().getWindow().hide();
		//	});	
	}
};
