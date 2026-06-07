package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;

public class AIResponseParser {

    private static final ObjectMapper mapper =
            new ObjectMapper();

    public static AIAnalysisResult parse() {

        try {

            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir")
                            + "/target/FailureLogs"
            );

            File outputFile =
                    new File(folderPath
                            + "/ai-analysis-output.json");

            AIAnalysisResult result =
                    mapper.readValue(
                            outputFile,
                            AIAnalysisResult.class
                    );

            return result;

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}