package app;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.geometry.*;
import java.nio.file.Path;
import java.io.IOException;
import java.io.File;
import java.nio.file.Files;
import java.util.Scanner;

public class Main extends Application{

    private final TextArea textArea = new TextArea();
    private final Label wordCountLabel = new Label("0 words");
    private final TextField fileNameField = new TextField();
    private final Label outputLabel = new Label("");

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Scene scene = new Scene(createContents(primaryStage), 600, 300);
        primaryStage.setOnCloseRequest(event -> confirmExit(event, primaryStage));
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Region createContents(Stage stage) {
        HBox saveRow = createSaveRow();
        configureTextArea();
        VBox results = new VBox(20, saveRow);
        results.setAlignment(Pos.CENTER);

        MenuBar menuBar = createMenu(stage);
        Group menu = new Group(menuBar);
        HBox dataRow = createDataRow();
        HBox openFileRow = createOpenFileRow(menu);
        VBox.setVgrow(textArea, Priority.ALWAYS);

        results.getChildren().add(outputLabel);
        results.getChildren().add(dataRow);
        results.getChildren().add(openFileRow);
        results.getChildren().add(textArea);
        results.getChildren().add(wordCountLabel);

        return results;
    }

    private MenuBar createMenu(Stage stage) {
        MenuItem item = new MenuItem("Open File");
        Menu fileMenu = new Menu("Open file");
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open File");
        fileChooser.getExtensionFilters().addAll(new ExtensionFilter("All Files", "*.txt"));
        fileMenu.getItems().add(item);
        MenuBar menuBar = new MenuBar(fileMenu);
        menuBar.setTranslateX(3);
        menuBar.setTranslateY(3);
        importFile(item, fileChooser, stage);
        return menuBar;
    }

    private HBox createSaveRow() {
        fileNameField.setPromptText("Enter file name (e.g., notes, demo, etc.)");   
        Button saveButton = new Button("Save");
        HBox saveRow = new HBox(fileNameField, saveButton);
        HBox.setHgrow(fileNameField, Priority.ALWAYS);
        saveRow.setSpacing(6); 
        saveRow.setPadding(new Insets(25, 50, 0, 50));
        saveRow.setAlignment(Pos.CENTER_LEFT);
        saveButton.setOnAction(e -> saveFile());
        return saveRow;
    }

    private void importFile(MenuItem item, FileChooser fileChooser, Stage stage) {
        item.setOnAction(new EventHandler<ActionEvent>() {
        public void handle(ActionEvent event) {
            File openFile = fileChooser.showOpenDialog(stage);
            String output = "";
            String filePath = openFile.getAbsolutePath();
            try {
                System.out.println(filePath);
                Scanner scnr = new Scanner(openFile);
                if (openFile != null) {
                    while (scnr.hasNextLine()) output += scnr.nextLine() + "\n";
                }
                scnr.close();
            } catch (IOException | NullPointerException e) { System.err.print(e); }
            if (openFile != null) {
                textArea.setText(output);
            }
        }});
    }

    private void saveFile() {
        final String fileName = fileNameField.getText().trim();
        if (!fileName.isEmpty()) {
            // Save the text to a file with specified name
            try {
                Path filePath = Path.of(fileName);
                Files.writeString(filePath, textArea.getText());
                outputLabel.setText("File saved successfully as " + fileName);
            } catch (IOException ex) {
                outputLabel.setText("There was an error saving the file: " + ex.getMessage());
            }
        }
    }

    private void configureTextArea() {
        textArea.setPrefRowCount(20);
        textArea.setPrefColumnCount(20);
        textArea.setWrapText(true);
        textArea.textProperty().addListener((observable, oldValue, newValue) -> updateWordCount());
    }

    private HBox createDataRow() {
        TextField inputTextField = new TextField("");
        inputTextField.setPromptText("Chapter title");
        HBox dataRow = new HBox(inputTextField);
        HBox.setHgrow(inputTextField, Priority.ALWAYS);
        dataRow.setSpacing(6); 
        dataRow.setPadding(new Insets(0, 50, 0, 50));
        dataRow.setAlignment(Pos.CENTER_LEFT);
        return dataRow;
    }

    private HBox createOpenFileRow(Group menu) {         
        HBox openFileRow = new HBox(menu);
        openFileRow.setSpacing(6);
        openFileRow.setPadding(new Insets(0, 50, 0, 50));
        openFileRow.setAlignment(Pos.CENTER);
        return openFileRow;
    }

    private void confirmExit(WindowEvent event, Stage stage) {
        event.consume();
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit");
        alert.setHeaderText("Only close if you've saved your work!");
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            stage.close();
        }
    }

    private void updateWordCount() {
        outputLabel.setText("");
        int wordCount = textArea.getText().trim().split("\\s+").length;
        if (wordCount == 1 && textArea.getText().trim().isEmpty()) {
            wordCount = 0;
        }
        if (wordCount == 1) {
            wordCountLabel.setText(wordCount + " word");
            return;
        }
        wordCountLabel.setText(wordCount + " words");
    }
    
}
