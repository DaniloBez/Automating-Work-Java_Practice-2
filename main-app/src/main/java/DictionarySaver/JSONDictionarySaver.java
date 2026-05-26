package DictionarySaver;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

public class JSONDictionarySaver implements DictionarySaver {
    private static final String FILE_EXTENSION = ".json";

    @Override
    public void save(Map<String, Integer> dictionary) {
        int wordCount = dictionary.values().stream().mapToInt(Integer::intValue).sum();
        int uniqueWordCount = dictionary.size();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH + FILE_EXTENSION))){
            writer.write("{\n");
            writer.write("\t\"word count\": " + wordCount + ",\n");
            writer.write("\t\"unique word count\": " + uniqueWordCount + ",\n");
            writer.write("\t\"dictionary\": [\n");

            var iterator = dictionary.entrySet().iterator();

            while (iterator.hasNext()) {
                var entry = iterator.next();

                writer.write("\t\t{\n");
                writer.write("\t\t\t\"word\": \"" + entry.getKey() + "\",\n");
                writer.write("\t\t\t\"count\": " + entry.getValue() + "\n");
                writer.write("\t\t}");

                if (iterator.hasNext()) writer.write(",");

                writer.write("\n");
            }

            writer.write("\t]\n");
            writer.write("}");
        }
        catch (IOException ex){
            System.err.println("Error writing to " + FILE_PATH + FILE_EXTENSION);
            System.err.println(ex.getMessage());
        }
    }
}
