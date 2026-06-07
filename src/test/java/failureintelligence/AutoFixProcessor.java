package failureintelligence;

public class AutoFixProcessor {

    public void process(FailureAnalysisModel failure) {

        AutoFixGenerator generator = new AutoFixGenerator();
        AutoFixResult result = generator.generateFix(failure);

        if (!result.isFixAvailable()) {
            System.out.println("Auto fix skipped: " + result.getFixContent());
            return;
        }

        AutoFixFileWriter fixWriter = new AutoFixFileWriter();
        String fixFilePath = fixWriter.writeFix(failure.getTestName(), result.getFixContent());

        GitPatchGenerator patchGenerator = new GitPatchGenerator();
        String patchPath = patchGenerator.generatePatchFile(failure, result);

        System.out.println("Auto fix file generated: " + fixFilePath);
        System.out.println("Patch file generated: " + patchPath);

        String branchName = "ai-fix/" + failure.getTestName().toLowerCase().replaceAll("[^a-z0-9]", "-");

        GitService gitService = new GitService();
        gitService.createBranchCommitPushAndPR(
                branchName,
                "AI Fix: Generated fix suggestion for " + failure.getTestName()
        );
    }
}
