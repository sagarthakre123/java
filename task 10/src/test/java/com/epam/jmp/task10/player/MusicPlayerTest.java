package com.epam.jmp.task10.player;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MusicPlayerTest {
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private MusicPlayer player;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        player = new MusicPlayer(List.of("First", "Second", "Third"));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void playStartsAndPauseTogglesPlayback() {
        player.playOrPause();
        assertOutput("Playing: First");

        player.playOrPause();
        assertOutput("Paused: First");

        player.playOrPause();
        assertOutput("Playing: First");
    }

    @Test
    void stopOnlyStopsActivePlaybackAndResumeStartsCurrentTrack() {
        player.stop();
        assertOutput("Already stopped");

        player.playOrPause();
        assertOutput("Playing: First");
        player.stop();
        assertOutput("Stopping: First");

        player.playOrPause();
        assertOutput("Playing: First");
        player.playOrPause();
        assertOutput("Paused: First");
        player.stop();
        assertOutput("Stopping: First");
        player.playOrPause();
        assertOutput("Playing: First");
    }

    @Test
    void nextAndPreviousChangeTracksAndWarnAtPlaylistStart() {
        player.previous();
        assertOutput("Already on the first track");

        player.next();
        assertOutput("Playing next track: Second");

        player.previous();
        assertOutput("Playing previous track: First");
    }

    @Test
    void nextWrapsOnlyWhenRepeatIsEnabled() {
        player.next();
        assertOutput("Playing next track: Second");
        player.next();
        assertOutput("Playing next track: Third");
        player.next();
        assertOutput("Already on the last track");

        player.repeatOnOrOff();
        assertOutput("Repeat on");
        player.next();
        assertOutput("Replaying first track: First");

        player.repeatOnOrOff();
        assertOutput("Repeat off");
        player.next();
        assertOutput("Playing next track: Second");
    }

    @Test
    void rejectsMissingOrInvalidTracks() {
        assertThrows(IllegalArgumentException.class, () -> new MusicPlayer(null));
        assertThrows(IllegalArgumentException.class, () -> new MusicPlayer(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new MusicPlayer(java.util.Arrays.asList("First", null)));
        assertThrows(IllegalArgumentException.class, () -> new MusicPlayer(List.of(" ")));
    }

    private void assertOutput(String expected) {
        assertEquals(expected + System.lineSeparator(),
                output.toString(StandardCharsets.UTF_8));
        output.reset();
    }
}
