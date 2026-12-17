package com.epam.jmp.task10.player;

import java.util.List;

public final class MusicPlayer implements Player {
    private final List<String> tracks;
    private int currentTrackIndex;
    private PlaybackState playbackState = PlaybackState.STOPPED;
    private boolean repeatEnabled;

    public MusicPlayer(List<String> tracks) {
        if (tracks == null || tracks.isEmpty()) {
            throw new IllegalArgumentException("At least one track is required");
        }
        if (tracks.stream().anyMatch(track -> track == null || track.isBlank())) {
            throw new IllegalArgumentException("Track names must not be blank");
        }
        this.tracks = List.copyOf(tracks);
    }

    @Override
    public synchronized void playOrPause() {
        String currentTrack = tracks.get(currentTrackIndex);
        if (playbackState == PlaybackState.PLAYING) {
            playbackState = PlaybackState.PAUSED;
            System.out.println("Paused: " + currentTrack);
        } else {
            playbackState = PlaybackState.PLAYING;
            System.out.println("Playing: " + currentTrack);
        }
    }

    @Override
    public synchronized void stop() {
        if (playbackState == PlaybackState.STOPPED) {
            System.out.println("Already stopped");
            return;
        }
        playbackState = PlaybackState.STOPPED;
        System.out.println("Stopping: " + tracks.get(currentTrackIndex));
    }

    @Override
    public synchronized void next() {
        if (currentTrackIndex == tracks.size() - 1) {
            if (!repeatEnabled) {
                System.out.println("Already on the last track");
                return;
            }
            currentTrackIndex = 0;
            playbackState = PlaybackState.PLAYING;
            System.out.println("Replaying first track: " + tracks.get(currentTrackIndex));
            return;
        }

        currentTrackIndex++;
        playbackState = PlaybackState.PLAYING;
        System.out.println("Playing next track: " + tracks.get(currentTrackIndex));
    }

    @Override
    public synchronized void previous() {
        if (currentTrackIndex == 0) {
            System.out.println("Already on the first track");
            return;
        }
        currentTrackIndex--;
        playbackState = PlaybackState.PLAYING;
        System.out.println("Playing previous track: " + tracks.get(currentTrackIndex));
    }

    @Override
    public synchronized void repeatOnOrOff() {
        repeatEnabled = !repeatEnabled;
        System.out.println("Repeat " + (repeatEnabled ? "on" : "off"));
    }

    private enum PlaybackState {
        STOPPED,
        PLAYING,
        PAUSED
    }
}
