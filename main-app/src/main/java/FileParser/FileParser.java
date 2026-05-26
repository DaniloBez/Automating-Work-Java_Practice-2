package FileParser;


import java.util.stream.Stream;

public interface FileParser {
    Stream<String> parse(String filename);
}
