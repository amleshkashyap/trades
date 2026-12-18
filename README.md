0. Ensure you've Java 25 (or at least Java 21 - for Java 21 and above excluding Java 25, update the build.gradle too)
1. Install the dependencies in build.gradle
2. Run the `main()` function in `Engine`
3. File Logging can be enabled by uncommenting the contents of `log()` method in `FileLogger` - `FileLogger` has been generated with an LLM.
4. A shorter test can be run by commenting the call to `readFromCsvAndBuildTestData()` in `Engine`