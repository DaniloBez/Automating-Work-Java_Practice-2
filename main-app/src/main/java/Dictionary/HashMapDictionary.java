package Dictionary;

import DictionarySaver.DictionarySaver;
import FileParser.*;
import model.CacmDocument;

import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

public class HashMapDictionary {
    private static final String FILE_LOCATION = "./data/";
    CacmParser parser;
    HashMap<String, Integer> dictionary;

    public HashMapDictionary(CacmParser parser) {
        this.parser = parser;
        dictionary = new HashMap<>();
    }

    public void createDictionary(String filename){
        try {
            List<CacmDocument> documents = parser.parse(FILE_LOCATION + filename);
            for (CacmDocument document : documents) {

            }
        }
        catch (IOException e)
        {
            System.err.println("Error processing file " + filename + ": " + e.getMessage());
        }

        /*try(Stream<String> stream = parser.parse()){
            stream.forEach(text -> {
                for (String word : text.split("\\W+")){
                    if (!word.isBlank())
                        dictionary.merge(word.toLowerCase(Locale.ROOT), 1, Integer::sum);
                }
            });
        }*/
    }

    public void createDictionary(List<String> filenames){
        Map<String, Integer> globalDictionary = filenames.parallelStream()
                .map(filename -> {
                    Map<String, Integer> localDictionary = new HashMap<>();

                    /*try(Stream<String> stream = parser.parse(FILE_LOCATION + filename)){
                        stream.forEach(text -> {
                            for (String word : text.split("\\W+")){
                                if (!word.isBlank())
                                    localDictionary.merge(word.toLowerCase(Locale.ROOT), 1, Integer::sum);
                            }
                        });
                    }
                    catch (Exception e){
                        System.err.println("Error processing file " + filename + ": " + e.getMessage());
                    }*/

                    return localDictionary;
                })
                .collect(
                        HashMap::new,
                        (mainMap, localMap) ->
                                localMap.forEach((word, count) -> mainMap.merge(word, count, Integer::sum)),
                        (map1, map2) ->
                                map2.forEach((word, count) -> map1.merge(word, count, Integer::sum))
                );
        this.dictionary = new HashMap<>(globalDictionary);
    }

    public void saveDictionary(DictionarySaver saver){
        TreeMap<String, Integer> dictionary = new TreeMap<>(this.dictionary);
        saver.save(dictionary);
    }
}
