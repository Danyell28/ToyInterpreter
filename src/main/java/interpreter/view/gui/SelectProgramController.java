package interpreter.view.gui;

import interpreter.view.Examples;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import interpreter.model.stmt.IStmt; // adjust to your actual package name

public class SelectProgramController {
    @FXML private ListView<IStmt> programs;
    @FXML private Button runButton;

    @FXML
    private void initialize() {

        programs.getItems().setAll(Examples.all());

        runButton.disableProperty().bind(
                programs.getSelectionModel().selectedItemProperty().isNull());

        programs.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && !programs.getSelectionModel().isEmpty()) {
                handleRun();
            }
        });
    }

    @FXML
    private void handleRun() {
        IStmt program = programs.getSelectionModel().getSelectedItem();
        // We'll hook up typecheck() and opening the main window in Steps 4-5!
        new Alert(Alert.AlertType.INFORMATION, "Selected:\n" + program).showAndWait();
    }
}