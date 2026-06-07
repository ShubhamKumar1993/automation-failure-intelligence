
package failureintelligence;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FailureJsonWriter {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void writeFailure(FailureLog failureLog) {

        try {
            String date = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File folder = new File(folderPath);

            if (!folder.exists()) {
                folder.mkdirs();
            }

            String fileName = failureLog.getMethodName()
                    + "_"
                    + System.currentTimeMillis()
                    + ".json";

            File file = new File(folderPath + "/" + fileName);

            mapper.writeValue(file, failureLog);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
