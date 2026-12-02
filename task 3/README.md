# Git Practical Task 3

A Java calculator and small static page used to practice the Git workflow exercise.

## Build and test

Requires JDK 17 or newer and Maven.

```shell
mvn clean test
```

## Git hooks

After initializing the repository, configure the tracked hooks and commit template:

```shell
git config core.hooksPath .githooks
git config commit.template .gitmessage.txt
```

The commit-message hook enforces a concise conventional format. The pre-commit hook
runs the Maven tests, and the pre-push hook blocks pushes while the worktree is dirty.
