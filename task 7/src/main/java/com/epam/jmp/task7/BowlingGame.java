package com.epam.jmp.task7;

public final class BowlingGame {
    private final int[] rolls = new int[21];
    private int rollCount;

    public void roll(int pins) {
        if (pins < 0 || pins > 10) {
            throw new IllegalArgumentException("Pins must be from 0 to 10.");
        }
        if (rollCount >= rolls.length) {
            throw new IllegalStateException("The game already contains all allowed rolls.");
        }
        rolls[rollCount++] = pins;
    }

    public int score() {
        int score = 0;
        int rollIndex = 0;
        for (int frame = 0; frame < 10; frame++) {
            if (isStrike(rollIndex)) {
                requireRolls(rollIndex + 2);
                score += 10 + rolls[rollIndex + 1] + rolls[rollIndex + 2];
                rollIndex++;
            } else {
                requireRolls(rollIndex + 1);
                int framePins = rolls[rollIndex] + rolls[rollIndex + 1];
                if (framePins > 10) {
                    throw new IllegalArgumentException("A frame cannot contain more than 10 pins.");
                }
                if (isSpare(rollIndex)) {
                    requireRolls(rollIndex + 2);
                    score += 10 + rolls[rollIndex + 2];
                } else {
                    score += framePins;
                }
                rollIndex += 2;
            }
        }
        return score;
    }

    private boolean isStrike(int rollIndex) {
        return rollIndex < rollCount && rolls[rollIndex] == 10;
    }

    private boolean isSpare(int rollIndex) {
        return rollIndex + 1 < rollCount
                && rolls[rollIndex] + rolls[rollIndex + 1] == 10;
    }

    private void requireRolls(int lastIndex) {
        if (lastIndex >= rollCount) {
            throw new IllegalStateException("The game is incomplete.");
        }
    }
}
