## Mandatory Test Execution and Verification

**Running tests is a mandatory part of every task that creates, modifies, or fixes tests. A task is not complete until verification has been attempted and the results have been reported.**

### Required Workflow

1. **Inspect the project**
    - Identify the build system from the repository files.
    - Inspect the existing test structure and relevant configuration.
    - Identify the appropriate command for running the test suite.

2. **Run the existing tests**
    - Execute the existing test suite before making changes.
    - Record the command, exit code, and relevant failures.
    - Distinguish pre-existing failures from failures introduced by your changes.

3. **Make changes**
    - Modify tests only under `src/test/java/`.
    - Never create, edit, or delete files under `src/main/`.
    - Ask for permission before editing build.gradle.kts.
    - Follow all ZOMBIES standards and project-specific mocking requirements.
    - Make focused changes rather than rewriting tests unnecessarily.

4. **Verify every change**
    - Run the relevant tests after modifying a test file.
    - After all changes are complete, run the full test suite.
    - Wait for the command to finish and inspect its actual exit code and output.
    - If a test fails, investigate the failure, fix the problem within the permitted scope, and rerun the affected tests.
    - Do not repeatedly execute the same failing command without making a meaningful diagnostic or corrective change.

5. **Handle blockers honestly**
    - If tests cannot run because of missing dependencies, unavailable infrastructure, compilation errors, or another blocker, report the exact reason and the command output.
    - Never claim that tests passed unless a successful test execution confirms it.
    - Never treat a successful compilation as proof that all tests passed.
    - Do not modify production code under `src/main/` to make tests pass.

6. **Completion criteria**
    - The full test suite has been executed with `./gradlew test` after the final changes.
    - All tests pass, or any remaining failures and blockers are explicitly reported.
    - The final response includes the test command, the execution result, the files changed, and any outstanding issues.
    - Update this testing standards file when the task requires changes to the testing workflow.

**A task is not verified merely because code changes were written. Test execution and result inspection are required before reporting completion.**