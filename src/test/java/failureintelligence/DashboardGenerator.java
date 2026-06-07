package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardGenerator {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static void generateDashboard() {

        try {

            System.out.println("Dashboard generation started...");

            String currentRunFolderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir")
                            + "/target/FailureLogs"
            );

            System.out.println("Folder Path: " + currentRunFolderPath);

            File dashboardFile = new File(
                    currentRunFolderPath + "/failure-dashboard.html"
            );

            String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Failure Dashboard</title>
                </head>
                <body>

                    <h1>Failure Dashboard Working</h1>

                </body>
                </html>
                """;

            try (FileWriter writer = new FileWriter(dashboardFile)) {

                writer.write(html);

                writer.flush();

                System.out.println("Dashboard file written successfully");
            }

            System.out.println("Dashboard generated at: "
                    + dashboardFile.getAbsolutePath());

        } catch (Exception e) {

            System.out.println("Dashboard generation failed");

            e.printStackTrace();
        }
    }}