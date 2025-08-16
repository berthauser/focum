package controller;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXPasswordField;
import com.jfoenix.controls.JFXTextField;

import javafx.fxml.FXML;
import javafx.stage.Stage;

public class Login {
	@FXML
	private JFXTextField txtUser;
	@FXML
	private JFXPasswordField txtPass;
	@FXML
	private JFXButton btnLogin;
	@FXML
	private JFXButton btnCancelar;
	
	private Stage stage;
	
	@FXML
	private void initialize() {
		
		



		btnCancelar.setOnAction(can -> {
			stage.close();
		});

	}
	
	/**
     * Sets the stage of this dialog.
     *
     * @param dialogStage
     */
    public void setDialogStage(Stage stage) {
        this.stage = stage;
    }
	
	
}
