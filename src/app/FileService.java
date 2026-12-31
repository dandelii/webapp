package app;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import java.nio.file.Path;
import java.io.IOException;
import java.io.File;
import java.nio.file.Files;
import java.util.Scanner;

class FileService {

private FileService() {}

    static void importFile(MenuItem item, FileChooser fileChooser, Stage stage, TextArea textArea) {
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

    static void saveFile(TextField fileNameField, TextArea textArea, Label outputLabel) {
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
    
}
