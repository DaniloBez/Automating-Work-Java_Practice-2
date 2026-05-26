package FileParser;

import model.CacmDocument;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CacmParser {
    private enum Zone{
        INDEX,
        TITLE,
        AUTHOR,
        BODY,
        IGNORE
    }

    public List<CacmDocument> parse(String filepath) throws IOException {
        List<CacmDocument> documents = new ArrayList<>();

        int currentId = -1;
        StringBuilder titleBuilder = new StringBuilder();
        StringBuilder authorBuilder = new StringBuilder();
        StringBuilder bodyBuilder = new StringBuilder();

        Zone currentZone = Zone.INDEX;

        List<String> lines = Files.readAllLines(Paths.get(filepath));

        for (String line : lines) {
            if (line.startsWith(".I")) {
                if (currentId != -1) {
                    documents.add(new CacmDocument(
                            currentId,
                            titleBuilder.toString().trim(),
                            authorBuilder.toString().trim(),
                            bodyBuilder.toString().trim()
                    ));
                }
                currentId = Integer.parseInt(line.substring(3).trim());
                titleBuilder.setLength(0);
                authorBuilder.setLength(0);
                bodyBuilder.setLength(0);
                currentZone = Zone.INDEX;
            }
            else if (line.startsWith(".T"))
                currentZone = Zone.TITLE;
            else if (line.startsWith(".A"))
                currentZone = Zone.AUTHOR;
            else if (line.startsWith(".W"))
                currentZone = Zone.BODY;
            else if (line.startsWith(".B") || line.startsWith(".N") || line.startsWith(".X"))
                currentZone = Zone.IGNORE;
            else {
                switch (currentZone) {
                    case Zone.TITLE -> titleBuilder.append(line).append(" ");
                    case Zone.AUTHOR -> authorBuilder.append(line).append(" ");
                    case Zone.BODY -> bodyBuilder.append(line).append(" ");
                }
            }
        }

        if (currentId != -1) {
            documents.add(new CacmDocument(
                    currentId,
                    titleBuilder.toString().trim(),
                    authorBuilder.toString().trim(),
                    bodyBuilder.toString().trim()
            ));
        }

        return documents;
    }
}
