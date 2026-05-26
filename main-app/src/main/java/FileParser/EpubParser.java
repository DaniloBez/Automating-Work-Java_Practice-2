package FileParser;


import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class EpubParser implements FileParser {
    @Override
    public Stream<String> parse(String filename) {
        try {
            ZipFile zipFile = new ZipFile(filename);
            return zipFile.stream()
                    .filter(entry -> entry.getName().endsWith(".html") || entry.getName().endsWith(".xhtml"))
                    .map(entry -> parseEntryToText(zipFile, entry))
                    .onClose(() -> {
                       try {
                           zipFile.close();
                       }
                       catch (IOException e) {
                           System.out.println("Error while closing zip file: " +  e.getMessage());
                       }
                    });
        }
        catch (IOException ex){
            System.err.println("Error opening zip file: " + ex.getMessage());
            return null;
        }
    }

    private String parseEntryToText(ZipFile zipFile, ZipEntry entry) {
        /*try (InputStream inputStream = zipFile.getInputStream(entry)) {
            Document document = Jsoup.parse(inputStream, "UTF-8", entry.getName());
            return document.body().text();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }*/
        return "";
    }
}
