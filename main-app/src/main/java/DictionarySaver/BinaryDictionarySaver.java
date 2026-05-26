package DictionarySaver;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.Map;

public class BinaryDictionarySaver implements DictionarySaver {
    private static final String FILE_EXTENSION = ".ser";

    @Override
    public void save(Map<String, Integer> dictionary) {
        int wordCount = dictionary.values().stream().mapToInt(Integer::intValue).sum();
        int uniqueWordCount = dictionary.size();

        try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_PATH + FILE_EXTENSION))) {
            out.writeInt(wordCount);
            out.writeInt(uniqueWordCount);
            out.writeObject(dictionary);
        }
        catch (IOException ex){
            System.err.println("Error writing file: " + FILE_PATH + FILE_EXTENSION);
            System.err.println(ex.getMessage());
        }
    }
}
