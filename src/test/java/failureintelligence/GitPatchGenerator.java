package failureintelligence;

import java.io.File;
import java.io.FileWriter;

public class GitPatchGenerator {

    public String generatePatchFile(FailureAnalysisModel failure, AutoFixResult result) {

        try {
            File directory = new File("auto-patches");

            if (!directory.exists()) {
                directory.mkdirs();
            }

            String patchFileName = failure.getTestName() + "_patch.txt";
            File patchFile = new File(directory, patchFileName);

            String patchContent = """
                    Auto Generated Patch Suggestion

                    Test Name:
                    %s

                    Class Name:
                    %s

                    File Path:
                    %s

                    Method Name:
                    %s

                    Exception:
                    %s

                    Suggested Fix:
                    %s

                    Note:
                    This is safe-mode patch generation.
                    Review manually before applying to source code.
                    """.formatted(
                    failure.getTestName(),
                    failure.getClassName(),
                    failure.getFilePath(),
                    failure.getMethodName(),
                    failure.getExceptionType(),
                    result.getFixContent()
            );

            try (FileWriter writer = new FileWriter(patchFile)) {
                writer.write(patchContent);
            }

            return patchFile.getAbsolutePath();

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate patch file", e);
        }
    }
}
