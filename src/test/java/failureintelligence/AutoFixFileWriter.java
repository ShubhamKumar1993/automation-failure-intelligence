package failureintelligence;

import java.io.File;
import java.io.FileWriter;

public class AutoFixFileWriter {

    public String writeFix(String testName, String fixContent) {

        try {
            File directory = new File("auto-fixes");

            if (!directory.exists()) {
                directory.mkdirs();
            }

            String fileName = testName + "_auto_fix.txt";
            File file = new File(directory, fileName);

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(fixContent);
            }

            return file.getAbsolutePath();

        } catch (Exception e) {
            throw new RuntimeException("Failed to write auto fix file", e);
        }
    }
}
