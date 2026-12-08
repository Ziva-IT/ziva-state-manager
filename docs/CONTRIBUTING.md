# Contributing

Thanks for your interest in ZSM. Issues and pull requests are welcome.

## Before you start

- For anything beyond a small fix, open an issue first so we can agree on the approach.
- ZSM stays small on purpose: `zsm-core` depends on SLF4J only, and has no annotations or classpath scanning. Changes that add dependencies to `zsm-core` are unlikely to be accepted.

## Building

Java 17 is required. The Gradle wrapper is included.

```bash
./gradlew build                 # compile, test and run Checkstyle on all modules
./gradlew :zsm-core:test        # tests for one module
```

A pull request must pass `./gradlew build` locally; CI runs the same command.

## Pull requests

- Keep a pull request focused on one change and add or update tests for it.
- Follow the existing code style (`config/checkstyle/checkstyle.xml`, `.editorconfig`).
- Write comments only for the reason behind a decision, not to restate the code.
- Write commit messages in English, short and in the imperative ("Fix transition check for multiple sources").
- Add one line under `Unreleased` in `CHANGELOG.md` for any user-visible change.

## License

By contributing you agree that your contribution is licensed under the [Apache License 2.0](../LICENSE).
