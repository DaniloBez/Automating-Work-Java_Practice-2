import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Mojo(name = "archive", defaultPhase = LifecyclePhase.COMPILE)
public class ArchiveMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project.build.sourceDirectory}", readonly = true, required = true)
    private File sourceDir;

    @Parameter(defaultValue = "${project.build.directory}", readonly = true, required = true)
    private File targetDir;

    @Override
    public void execute() {
        if(!sourceDir.exists() || !sourceDir.isDirectory()){
            getLog().warn(sourceDir.getAbsolutePath() + " does not exist or is not a directory!");
            return;
        }

        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        getLog().info("Creating archive for " + sourceDir.getAbsolutePath());

        File outputFile = new File(targetDir, "sourceCode.zip");
        getLog().info("Creating archive at: " + outputFile.getAbsolutePath());

        try(
                FileOutputStream fos = new FileOutputStream(outputFile);
                ZipOutputStream zipOut = new ZipOutputStream(fos)
        ) {
            archiveFile(sourceDir, sourceDir.getName(), zipOut);
            getLog().info("Source code successfully archived!");
        }
        catch (IOException e) {
            getLog().error("Failed archiving files: " +  e.getMessage());
        }
    }

    private void archiveFile(File fileToZip, String fileName, ZipOutputStream zipOut) throws IOException {
        if (fileToZip.isHidden())
            return;

        if (fileToZip.isDirectory()) {
            if (fileName.endsWith("/")) {
                zipOut.putNextEntry(new ZipEntry(fileName));
                zipOut.closeEntry();
            } else {
                zipOut.putNextEntry(new ZipEntry(fileName + "/"));
                zipOut.closeEntry();
            }

            File[] children = fileToZip.listFiles();
            if (children == null)
                return;

            for (File childFile : children)
                archiveFile(childFile, fileName + "/" + childFile.getName(), zipOut);
            return;
        }

        FileInputStream fis = new FileInputStream(fileToZip);
        ZipEntry zipEntry = new ZipEntry(fileName);
        zipOut.putNextEntry(zipEntry);

        byte[] bytes = new byte[1024];
        int length;
        while ((length = fis.read(bytes)) >= 0)
            zipOut.write(bytes, 0, length);

        fis.close();
    }
}
