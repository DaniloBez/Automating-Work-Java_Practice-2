import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.*;

@Mojo(name = "report", defaultPhase = LifecyclePhase.COMPILE)
public class ReportMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project.build.sourceDirectory}", readonly = true, required = true)
    private File sourceDir;

    @Parameter(defaultValue = "${project.build.directory}", readonly = true, required = true)
    private File targetDir;

    @Override
    public void execute() {
        StaticJavaParser.getParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25);

        if(!sourceDir.exists() || !sourceDir.isDirectory()){
            getLog().warn(sourceDir.getAbsolutePath() + " does not exist or is not a directory!");
            return;
        }

        if (!targetDir.exists())
            targetDir.mkdirs();

        getLog().info("Creating report for " + sourceDir.getAbsolutePath());

        File outputFile = new File(targetDir, "report.txt");
        getLog().info("Creating report at: " + outputFile.getAbsolutePath());

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            checkFIle(sourceDir, writer);
        }
        catch (IOException e) {
            getLog().error("Failed archiving files: " + e.getMessage());
        }
    }

    private void checkFIle(File file, BufferedWriter writer) throws IOException {
        if (file.isHidden())
            return;

        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children == null)
                return;

            for (File child : children)
                checkFIle(child, writer);

            return;
        }

        if (!file.getName().contains(".java"))
            return;

        CompilationUnit cu = StaticJavaParser.parse(file);

        getLog().info("Parsing " + file.getName());
        writer.write("Parsing " + file.getName());
        writer.newLine();

        cu.findAll(ClassOrInterfaceDeclaration.class)
                .forEach(c -> {
                    getLog().info("\tFound class: " + c.getNameAsString());
                    try {
                        writer.write("\tFound class: " + c.getNameAsString());
                        writer.newLine();
                    } catch (IOException e) {
                        getLog().error("Failed parsing: " + e.getMessage());
                    }

                    c.getMethods()
                        .forEach(m -> {
                            getLog().info("\t\tFound method: " + m.getTypeAsString() + " " + m.getNameAsString() + " " + m.getParameters().toString());
                            try {
                                writer.write("\t\tFound method: " + m.getTypeAsString() + " " + m.getNameAsString() + " " + m.getParameters().toString());
                                writer.newLine();
                            }
                            catch (IOException e) {
                                getLog().error("Failed parsing: " + e.getMessage());
                            }
            });

            getLog().info("\n");

            try {
                writer.newLine();
            }
            catch (IOException e) {
                getLog().error("Failed parsing: " + e.getMessage());
            }
        });
    }
}
