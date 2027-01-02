package app;

import java.io.File;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.geometry.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Main extends Application{

    private final TextArea textArea = new TextArea();
    private final Label wordCountLabel = new Label("0 words");
    private final TextField fileNameField = new TextField();
    private final Label outputLabel = new Label("");
    private final TextField chapterTextField = new TextField("");
    private final FlowPane tagsContainer = new FlowPane();
    private final Label chapterLabel = new Label("");
    private final Label status = new Label("");
    private Document doc = new Document();
    private boolean isDirty = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Scene scene = new Scene(createContents(primaryStage), 800, 400);
        primaryStage.setOnCloseRequest(event -> {
            if (isDirty) confirmExit(event, primaryStage);
        });
        primaryStage.setTitle("Writing Interface");
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Region createContents(Stage stage) {
        VBox saveRow = createSaveRow();
        configureTextArea();
        VBox results = new VBox(8, saveRow);
        results.setAlignment(Pos.CENTER);

        MenuBar menuBar = createMenu(stage);
        Group menu = new Group(menuBar);
        VBox data = createDataRow();
        HBox openFileRow = createOpenFileRow(menu);
        HBox wordCountRow = createWordCountRow();
        VBox.setVgrow(textArea, Priority.ALWAYS);

        results.getChildren().add(outputLabel);
        results.getChildren().add(data);
        results.getChildren().add(openFileRow);
        results.getChildren().add(textArea);
        results.getChildren().add(wordCountRow);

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
        File directory = new File("documents");
        if (directory.isDirectory()) {
            fileChooserJson.setInitialDirectory(directory);
            fileChooserTxt.setInitialDirectory(directory);
        }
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
        if (confirmUnsavedChanges()) {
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
            isDirty = false;
        }
    }

    private VBox createSaveRow() {
        fileNameField.setPromptText("Enter file name (e.g., notes, demo, etc.)");   
        Button saveButton = new Button("Save");
        HBox saveRow = new HBox();
        Region spacer = new Region();
        spacer.setMinWidth(10);
        saveRow.getChildren().addAll(fileNameField, spacer, saveButton);
        HBox.setHgrow(fileNameField, Priority.ALWAYS);  
        status.visibleProperty().bind(status.textProperty().isNotEmpty());
        status.managedProperty().bind(status.visibleProperty());
        outputLabel.visibleProperty().bind(outputLabel.textProperty().isNotEmpty());
        outputLabel.managedProperty().bind(outputLabel.visibleProperty());
        VBox saveContent = new VBox();
        saveContent.setSpacing(6);
        saveContent.setPadding(new Insets(25, 25, 0, 25));
        saveContent.setAlignment(Pos.CENTER_LEFT);
        saveButton.setOnAction(e -> { 
            String fileName = fileNameField.getText().trim();
            while (fileName.toLowerCase().endsWith(".json")) {
                fileName = fileName.substring(0, fileName.length() - 5);
            }
            boolean success = FileService.saveFile(doc, fileName);
            if (success) {
                status.setText("File saved as " + fileName + ".json");
                isDirty = false;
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
        textArea.textProperty().addListener((observable, oldValue, newValue) -> {
            updateWordCount();
            isDirty = true;
        });
    }

    private VBox createDataRow() {
        chapterTextField.setPromptText("Chapter title");
        chapterTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            isDirty = true;
            updateChapter();
        });
        textArea.textProperty().addListener((observable, oldValue, newValue) -> updateContent());
        HBox dataRow = new HBox();
        dataRow.getChildren().add(chapterTextField);
        HBox tagsRow = new HBox();
        TextField tagsTextField = new TextField("");
        tagsTextField.setPromptText("Tag");
        Button saveButton = new Button("Add tag");
        saveButton.setOnAction(evt -> {
            String t = tagsTextField.getText().trim();
            if (!doc.getTags().contains(t) && !t.isBlank()) {
                isDirty = true;
                saveTag(t);
            }
        });
        tagsRow.getChildren().add(tagsTextField);
        tagsRow.getChildren().add(saveButton);
        tagsRow.setSpacing(6); 
        tagsRow.setPadding(new Insets(0, 25, 0, 25));
        tagsRow.setAlignment(Pos.CENTER_LEFT);
        tagsRow.getChildren().add(tagsContainer);

        VBox data = new VBox();
        Region spacer = new Region();
        spacer.setMinHeight(8);
        data.getChildren().addAll(dataRow, spacer, tagsRow);
        HBox.setHgrow(chapterTextField, Priority.ALWAYS);
        dataRow.setSpacing(6); 
        dataRow.setPadding(new Insets(0, 25, 0, 25));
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
            isDirty = true;
        });
    }

    private HBox createOpenFileRow(Group menu) {         
        HBox openFileRow = new HBox(menu);
        openFileRow.setSpacing(6);
        openFileRow.setPadding(new Insets(0, 25, 0, 25));
        openFileRow.setAlignment(Pos.CENTER);
        return openFileRow;
    }

    private HBox createWordCountRow() {
        HBox wordCountRow = new HBox();
        wordCountRow.setSpacing(6);
        wordCountRow.setPadding(new Insets(0, 25, 8, 25));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        chapterLabel.textProperty().bind(chapterTextField.textProperty());
        wordCountRow.getChildren().addAll(
            chapterLabel, spacer, wordCountLabel
        );
        return wordCountRow;
    }

    private void confirmExit(WindowEvent event, Stage stage) {
        event.consume();
        if (!isDirty) return;
        Image icon = new Image(getClass().getResourceAsStream("/img/confirm.gif"));
        ImageView iconView = new ImageView(icon);
        iconView.setFitWidth(40);
        iconView.setFitHeight(40);
        iconView.setPreserveRatio(true);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setText("Close");
        alert.setGraphic(iconView);
        alert.getDialogPane().getStylesheets().add(
            getClass().getResource("style.css").toExternalForm()
        );
        alert.setTitle("Exit");
        alert.setHeaderText("Only close if you've saved your work!");
        
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            stage.close();
        }
    }

    private boolean confirmUnsavedChanges() {
        if (!isDirty) return true;
        Image icon = new Image(getClass().getResourceAsStream("/img/confirm.gif"));
        ImageView iconView = new ImageView(icon);
        iconView.setFitWidth(40);
        iconView.setFitHeight(40);
        iconView.setPreserveRatio(true);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setText("Discard changes");
        alert.setGraphic(iconView);
        alert.getDialogPane().getStylesheets().add(
            getClass().getResource("style.css").toExternalForm()
        );
        alert.setTitle("Unsaved Changes");
        alert.setHeaderText("This will overwrite your unsaved changes!");
        return (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK);
    }

    private void updateWordCount() {
        outputLabel.setText("");
        status.setText("");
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

