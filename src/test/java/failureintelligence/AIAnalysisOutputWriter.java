package failureintelligence;

import java.io.FileWriter;

public class AIAnalysisOutputWriter {

    public static void writeOutput(String aiResponse) {

        try {
            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            String outputPath = folderPath + "/ai-analysis-output.json";

            try (FileWriter writer = new FileWriter(outputPath)) {
                writer.write(aiResponse);
            }

            System.out.println("AI analysis output generated: " + outputPath);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}