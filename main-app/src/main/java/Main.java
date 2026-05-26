import Dictionary.HashMapDictionary;
import DictionarySaver.*;
import FileParser.CacmParser;
import FileParser.EpubParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
    private static final String DATA_DIR = "./data/";

    public static void main(String[] args)  {
        List<String> files = new ArrayList<>(List.of("file1.epub",  "file2.epub", "file3.epub", "file4.epub",
                "file5.epub",  "file6.epub", "file7.epub", "file8.epub", "file9.epub",  "file10.epub"));

        long totalInputSize = 0;
        for (String filename : files) {
            File file = new File(DATA_DIR + filename);
            totalInputSize += file.length();
        }
        System.out.printf("Total collection size: %.2f MB\n",  totalInputSize / ( 1024.0 * 1024.0 ));
        System.out.println();

        HashMapDictionary dictionary = new HashMapDictionary(new CacmParser());

        long start = System.currentTimeMillis();
        dictionary.createDictionary(files);
        long end = System.currentTimeMillis();

        System.out.println("Dictionary created in " + (end - start) + " ms");
        System.out.println();

        System.out.println("Saving dictionary in binary...");
        testSaver(dictionary, new BinaryDictionarySaver());

        System.out.println("Saving dictionary in txt...");
        testSaver(dictionary, new TxtDictionarySaver());

        System.out.println("Saving dictionary in json...");
        testSaver(dictionary, new JSONDictionarySaver());

        System.out.println("Saving dictionary in json using Jackson...");
        testSaver(dictionary, new JSONAutoDictionarySaver());

        System.out.println("Verifying binary saver...");
        verifyBinarySaver();
    }

    private static void testSaver(HashMapDictionary dictionary, DictionarySaver saver) {
        long start = System.currentTimeMillis();
        dictionary.saveDictionary(saver);
        long end = System.currentTimeMillis();

        String extension = (saver instanceof TxtDictionarySaver) ? ".txt" :
                (saver instanceof JSONDictionarySaver || saver instanceof JSONAutoDictionarySaver) ? ".json" :
                        (saver instanceof BinaryDictionarySaver) ? ".ser" : null;

        if (extension == null) {
            System.err.println("Bad instance of saver!");
            return;
        }

        File outputFile = new File(DictionarySaver.FILE_PATH + extension);
        long size = outputFile.length();

        System.out.println("Time: " +  (end - start) + " ms");
        System.out.printf("Size: %.2f MB\n", size / (1024.0 * 1024.0));
        System.out.println();
    }

    @SuppressWarnings("unchecked")
    private static void verifyBinarySaver() {
        String path = "./output/dictionary.ser";

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            int words = in.readInt();
            int unique = in.readInt();
            Map<String, Integer> map = (Map<String, Integer>) in.readObject();

            System.out.println("Successfully loaded!");
            System.out.println("Metadata from file: " + words + " words, " + unique + " unique.");
            if (map.size() == unique)
                System.out.println("Map size check: OK");
            else
                System.err.println("Map size check: FAILED");
        } catch (Exception e) {
            System.err.println("Failed to load: " + e.getMessage());
        }
    }
}
