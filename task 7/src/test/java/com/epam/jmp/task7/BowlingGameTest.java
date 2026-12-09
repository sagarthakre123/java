package com.epam.jmp.task7;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BowlingGameTest {
    @Test
    void scoresGutterGameAsZero() {
        BowlingGame game = new BowlingGame();
        rollMany(game, 20, 0);
        assertEquals(0, game.score());
    }

    @Test
    void scoresAllOpenFrames() {
        BowlingGame game = new BowlingGame();
        rollMany(game, 20, 1);
        assertEquals(20, game.score());
    }

    @Test
    void scoresSpareWithNextRoll() {
        BowlingGame game = new BowlingGame();
        game.roll(5);
        game.roll(5);
        game.roll(3);
        rollMany(game, 17, 0);
        assertEquals(16, game.score());
    }

    @Test
    void scoresStrikeWithNextTwoRolls() {
        BowlingGame game = new BowlingGame();
        game.roll(10);
        game.roll(3);
        game.roll(4);
        rollMany(game, 17, 0);
        assertEquals(24, game.score());
    }

    @Test
    void scoresPerfectGameAs300() {
        BowlingGame game = new BowlingGame();
        rollMany(game, 12, 10);
        assertEquals(300, game.score());
    }

    @Test
    void rejectsInvalidPinCountsAndIncompleteGames() {
        BowlingGame game = new BowlingGame();
        assertThrows(IllegalArgumentException.class, () -> game.roll(-1));
        assertThrows(IllegalArgumentException.class, () -> game.roll(11));
        assertThrows(IllegalStateException.class, game::score);
    }

    private static void rollMany(BowlingGame game, int count, int pins) {
        for (int roll = 0; roll < count; roll++) {
            game.roll(pins);
        }
    }
}
