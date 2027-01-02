package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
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
        final File directory = new File("documents");
        if (!fileName.isBlank()) {
            try {
                if (!directory.exists()) {
                    directory.mkdirs();
                }
                mapper.writeValue(new File(directory, fileName + ".json"), doc);
                return true;
            } catch (IOException e) { System.err.print(e); }
        }
        return false;
    }
    
}
