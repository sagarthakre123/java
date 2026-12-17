# Task 10: Singleton access control and music player

Java 17 implementation of the session-access and music-player exercises.

## Task 1: Session access

`AccessChecker` and `ServerConfig` use initialization-on-demand holders, which
provide thread-safe lazy singletons. Access rules are loaded and validated from
`src/main/resources/server-access.properties`. For each user and path, the
configured access levels are compared; the most specific matching path rule is
used. Unknown users, unknown paths, and malformed paths are denied.

The sample configuration includes `alice` (USER), `admin` (ADMIN), and `guest`
(GUEST), with rules for `/public`, `/profile`, and `/admin`.

`SessionManagerTest` covers successful and rejected session creation, nested
path authorization, exception details, separate sessions, and singleton access.

## Task 2: Music player

`MusicPlayer` implements `Player`. It validates and defensively copies a
non-empty playlist, and synchronizes button actions. It prints the requested
messages. Pressing play/pause while playing prints `Paused: [track]`; pressing
play/pause while paused or stopped prints `Playing: [track]`. Repeat applies to
the next-track action and wraps from the final track to the first.

## Build and tests

From this directory, run:

```powershell
mvn test
```
