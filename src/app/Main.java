package app;

import java.io.File;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.geometry.*;

public class Main extends Application{

    private final TextArea textArea = new TextArea();
    private final Label wordCountLabel = new Label("0 words");
    private final TextField fileNameField = new TextField();
    private final Label outputLabel = new Label("");
    private final TextField chapterTextField = new TextField("");
    private final FlowPane tagsContainer = new FlowPane();
    private Document doc = new Document();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Scene scene = new Scene(createContents(primaryStage), 800, 400);
        primaryStage.setOnCloseRequest(event -> confirmExit(event, primaryStage));
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Region createContents(Stage stage) {
        VBox saveRow = createSaveRow();
        configureTextArea();
        VBox results = new VBox(20, saveRow);
        results.setAlignment(Pos.CENTER);

        MenuBar menuBar = createMenu(stage);
        Group menu = new Group(menuBar);
        VBox data = createDataRow();
        HBox openFileRow = createOpenFileRow(menu);
        VBox.setVgrow(textArea, Priority.ALWAYS);

        results.getChildren().add(outputLabel);
        results.getChildren().add(data);
        results.getChildren().add(openFileRow);
        results.getChildren().add(textArea);
        results.getChildren().add(wordCountLabel);

        return results;
    }

    private MenuBar createMenu(Stage stage) {
        MenuItem jsonItem = new MenuItem("Open json");
        MenuItem txtItem = new MenuItem("Open txt");
        Menu fileMenu = new Menu("Open file");
        FileChooser fileChooserJson = new FileChooser();
        FileChooser fileChooserTxt = new FileChooser();
        fileChooserTxt.setTitle("Open File");
        fileChooserTxt.getExtensionFilters().addAll(new ExtensionFilter("Text files", "*.txt"));
        fileChooserJson.setTitle("Open File");
        fileChooserJson.getExtensionFilters().addAll(new ExtensionFilter("JSON files", "*.json"));
        fileMenu.getItems().add(jsonItem);
        fileMenu.getItems().add(txtItem);
        MenuBar menuBar = new MenuBar(fileMenu);
        menuBar.setTranslateX(3);
        menuBar.setTranslateY(3);
        txtItem.setOnAction(evt -> openDocument(fileChooserTxt, stage));
        jsonItem.setOnAction(evt -> openDocument(fileChooserJson, stage));
        return menuBar;
    }

    private void openDocument(FileChooser fileChooser, Stage stage) {
        File file = fileChooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        Document loadedDoc = FileService.importFile(file);
        if (loadedDoc == null) {
            outputLabel.setText("File could not be opened.");
            return;
        }
        doc = loadedDoc;
        textArea.setText(doc.getContent());
        chapterTextField.setText(doc.getChapterTitle());
        tagsContainer.getChildren().clear();
        for (String tag : doc.getTags()) {
            createTagButton(tag);
        }
        String fileName = file.getName();
        while (fileName.endsWith(".json")) {
            fileName = fileName.substring(0, fileName.length() - 5);
        }
        while (fileName.endsWith(".txt")) {
            fileName = fileName.substring(0, fileName.length() - 4);
        }
        fileNameField.setText(fileName);
    }

    private VBox createSaveRow() {
        fileNameField.setPromptText("Enter file name (e.g., notes, demo, etc.)");   
        Button saveButton = new Button("Save");
        HBox saveRow = new HBox(fileNameField, saveButton);
        HBox.setHgrow(fileNameField, Priority.ALWAYS);  
        Label status = new Label("");
        VBox saveContent = new VBox();
        saveContent.setSpacing(6); 
        saveContent.setPadding(new Insets(25, 50, 0, 50));
        saveContent.setAlignment(Pos.CENTER_LEFT);
        saveButton.setOnAction(e -> { 
            String fileName = fileNameField.getText().trim();
            while (fileName.toLowerCase().endsWith(".json")) {
                fileName = fileName.substring(0, fileName.length() - 5);
            }
            boolean success = FileService.saveFile(doc, fileName);
            if (success) {
                status.setText("File saved as " + fileName + ".json");
            } else {
                status.setText("File could not be saved.");
            }
        });
        saveContent.getChildren().add(saveRow);
        saveContent.getChildren().add(status);
        return saveContent;
    }

    private void configureTextArea() {
        textArea.setPrefRowCount(20);
        textArea.setPrefColumnCount(20);
        textArea.setWrapText(true);
        textArea.textProperty().addListener((observable, oldValue, newValue) -> updateWordCount());
    }

    private VBox createDataRow() {
        chapterTextField.setPromptText("Chapter title");
        chapterTextField.textProperty().addListener((observable, oldValue, newValue) -> updateChapter());
        textArea.textProperty().addListener((observable, oldValue, newValue) -> updateContent());
        HBox dataRow = new HBox(chapterTextField);

        HBox tagsRow = new HBox();
        TextField tagsTextField = new TextField("");
        tagsTextField.setPromptText("Tag");
        Button saveButton = new Button("Add tag");
        saveButton.setOnAction(evt -> saveTag(tagsTextField.getText()));
        tagsRow.getChildren().add(tagsTextField);
        tagsRow.getChildren().add(saveButton);
        tagsRow.setSpacing(6); 
        tagsRow.setPadding(new Insets(0, 50, 0, 50));
        tagsRow.setAlignment(Pos.CENTER_LEFT);
        tagsRow.getChildren().add(tagsContainer);

        VBox data = new VBox(dataRow);
        data.getChildren().add(tagsRow);
        HBox.setHgrow(chapterTextField, Priority.ALWAYS);
        dataRow.setSpacing(6); 
        dataRow.setPadding(new Insets(0, 50, 0, 50));
        dataRow.setAlignment(Pos.CENTER_LEFT);
        return data;
    }

    private void updateChapter() {
        doc.setChapterTitle(chapterTextField.getText());
    }

    private void updateContent() {
        doc.setContent(textArea.getText());
    }

    private void saveTag(String tag) {
        String t = tag.trim();
        if (!doc.getTags().contains(t) && !t.isBlank()) {
            doc.addTag(t);
            createTagButton(t);
        }
    }

    private void createTagButton(String tag) {
        Button tagButton = new Button(tag);
        tagsContainer.getChildren().add(tagButton);
        tagButton.setOnAction(evt -> {
            tagsContainer.getChildren().remove(tagButton);
            doc.removeTag(tag);
        });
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
        alert.getDialogPane().getStylesheets().add(
            getClass().getResource("style.css").toExternalForm()
        );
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
