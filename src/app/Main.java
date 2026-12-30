package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.ObservableList; 
import javafx.scene.text.Font; 
import javafx.scene.text.Text; 
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.geometry.*;

public class Main extends Application{

    private TextArea textArea = new TextArea();
    private Label wordCountLabel = new Label("0 words");
    private int wordCount = 0;

    @Override
    public void start(Stage primaryStage) throws Exception {
        Scene scene = new Scene(createContents(), 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private Region createContents() {

        TextField inputTextField = new TextField("");
        inputTextField.setPromptText("Chapter title");
        HBox inputRow = new HBox(new Label(""), inputTextField);
        inputRow.setSpacing(6); // Space between nodes inside HBox
        inputRow.setPadding(new Insets(0, 0, 0, 50)); // Space around the edges of  HBox and its contents. Insets are used to define space inside or around the Node
        inputRow.setAlignment(Pos.CENTER_LEFT); // Defines how the Nodes contsained in the HBox will be oriented in relation to the HBox. In this case, the Nodes will be aligned left and centered vertically.
        Label outputLabel = new Label("");
        Button actionButton = new Button("Save");
        actionButton.setOnAction(evt -> outputLabel.setText("Saved " + inputTextField.getText()));
        VBox results = new VBox(20, inputRow, outputLabel, actionButton);
        results.setAlignment(Pos.CENTER); // Defines how the Nodes contained in the VBox will be oriented in relation to the VBox. In this case, the Nodes will be centered horizontally and vertically.

        textArea.setPrefRowCount(20);
        textArea.setPrefColumnCount(20);
        textArea.setWrapText(true);
        textArea.textProperty().addListener((observable, oldValue, newValue) -> updateWordCount());

        results.getChildren().add(textArea);
        results.getChildren().add(wordCountLabel);

        return results;
    }

    private void updateWordCount() {
        wordCount = textArea.getText().trim().split("\\s+").length;
        if (wordCount == 1 && textArea.getText().trim().isEmpty()) {
            wordCount = 0; // Handle the case where the text area is empty
        }
        if (wordCount == 1) {
            wordCountLabel.setText(wordCount + " word");
            return;
        }
        wordCountLabel.setText(wordCount + " words");
    }
    
}
