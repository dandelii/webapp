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

    static Document importFile(File file) {
        if (file == null) {
            return null;
        }
        String fileName = file.getName().toLowerCase();
        try {
            if (fileName.endsWith(".json")) {
                return mapper.readValue(file, Document.class);

            } else if (fileName.endsWith(".txt")) {
                String output = "";
                Scanner scnr = new Scanner(file);
                while (scnr.hasNextLine()) {
                    output += scnr.nextLine() + ((scnr.hasNextLine()) ? "\n" : "");
                }
                scnr.close();
                Document doc = new Document();
                doc.setContent(output);
                return doc;
            }
        } catch (IOException e) {
            System.err.print(e);
        }
        return null;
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
