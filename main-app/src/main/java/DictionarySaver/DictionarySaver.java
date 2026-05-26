package DictionarySaver;

import java.util.Map;

public interface DictionarySaver {
    String FILE_PATH = "./output/dictionary";
    void save(Map<String, Integer> dictionary);
}
