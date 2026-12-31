package app;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Scanner;

class FileService {

    private FileService() {}

    private static final ObjectMapper mapper = new ObjectMapper();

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

    static boolean saveFile(Document doc, String fileName) {
        if (!fileName.isBlank()) {
            try {
                mapper.writeValue(new File(fileName + ".json"), doc);
                return true;
            } catch (IOException e) { System.err.print(e); }
        }
        return false;
    }
    
}
