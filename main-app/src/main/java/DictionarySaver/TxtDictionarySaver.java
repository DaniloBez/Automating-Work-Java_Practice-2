package DictionarySaver;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

public class TxtDictionarySaver implements DictionarySaver {
    private static final String FILE_EXTENSION = ".txt";
    @Override
    public void save(Map<String, Integer> dictionary) {
        int wordCount = dictionary.values().stream().mapToInt(Integer::intValue).sum();
        int uniqueWordCount = dictionary.size();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH + FILE_EXTENSION))){
            writer.write("Word Count: " + wordCount + "\n");
            writer.write("Unique Word Count: " + uniqueWordCount + "\n");
            dictionary.forEach((word, count) -> {
                try {
                    writer.write(word + " - " + count + "\n");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        catch (IOException | RuntimeException ex){
            System.err.println("Error writing to " + FILE_PATH + FILE_EXTENSION);
            System.err.println(ex.getMessage());
        }
    }
}
