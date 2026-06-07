package failureintelligence;

import java.io.BufferedReader;
import java.io.InputStreamReader;


public class GitService {

    public void createBranchCommitPushAndPR(
            String branchName,
            String commitMessage) {

        runCommand("git checkout -b " + branchName);

        runCommand("git add auto-fixes auto-patches");

        runCommand("git commit -m \"" + commitMessage + "\"");

        runCommand("git push origin " + branchName);

        createPullRequest(branchName);
    }

    private void createPullRequest(String branchName) {

        String command = """
                gh pr create ^
                  --title "AI Auto Fix Suggestion" ^
                  --body "Auto generated Selenium/Appium fix suggestion." ^
                  --base master ^
                  --head %s
                """.formatted(branchName);

        runCommand(command);
    }

    private void runCommand(String command) {

        try {

            ProcessBuilder builder;

            if (System.getProperty("os.name")
                    .toLowerCase()
                    .contains("win")) {

                builder = new ProcessBuilder(
                        "cmd.exe",
                        "/c",
                        command
                );

            } else {

                builder = new ProcessBuilder(
                        "bash",
                        "-c",
                        command
                );
            }

            builder.redirectErrorStream(true);

            Process process = builder.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            String line;

            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException(
                        "Git command failed: " + command
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
