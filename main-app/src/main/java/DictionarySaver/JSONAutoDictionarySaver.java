package DictionarySaver;


import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class JSONAutoDictionarySaver implements DictionarySaver {
    private static final String FILE_EXTENSION = ".json";
    //private final ObjectMapper objectMapper;

    public JSONAutoDictionarySaver() {
        //this.objectMapper = new ObjectMapper();
        //this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void save(Map<String, Integer> dictionary) {
        int wordCount = dictionary.values().stream().mapToInt(Integer::intValue).sum();
        int uniqueWordCount = dictionary.size();

        /*DictionaryEntity json = new DictionaryEntity(wordCount, uniqueWordCount,
                dictionary.entrySet().stream()
                        .map(entry -> new WordEntity(entry.getKey(), entry.getValue()))
                        .toList());

        try {
            objectMapper.writeValue(new File(FILE_PATH + FILE_EXTENSION), json);
        } catch (IOException e) {
            System.err.println("Error writing JSON: " + e.getMessage());
        }*/
    }

    /*@AllArgsConstructor
    @Getter
    private static class WordEntity {
        @JsonProperty("word")
        private String word;

        @JsonProperty("count")
        private int count;
    }

    @AllArgsConstructor
    @Getter
    private static class DictionaryEntity {
        @JsonProperty("word count")
        private int count;

        @JsonProperty("unique word count")
        private int uniqueCount;

        @JsonProperty("dictionary")
        private List<WordEntity> dictionary;
    }*/
}
