package com.example.hotbarcycler;

/** A separate clock for each column keeps rapid independent swaps from interrupting each other. */
public final class Slide {
    private final long[] at = new long[9];
    private final int[] direction = new int[9];
    private long rowAt;
    private int distance;

    public void reset() {
        java.util.Arrays.fill(direction,0);
        distance = 0;
    }

    public static boolean affected(int column, int locked, int slot) {
        return column < 0 ? (locked & (1 << slot)) == 0 : column == slot;
    }

    public void start(int column, int locked, int turns, long now) {
        for (int i=0;i<9;i++) if (affected(column,locked,i)) {
            at[i]=now;
            direction[i]=Integer.signum(turns);
        }
        if (column<0) {
            rowAt=now;
            distance=turns;
        }
    }

    public int incoming(int slot, long now, int duration) {
        if (slot<0 || slot>=9 || direction[slot]==0) return 0;
        return direction[slot]*Math.round(20*Visuals.remaining(now-at[slot],duration));
    }

    public float page(int target, long now, int duration) {
        return target-distance*Visuals.remaining(now-rowAt,duration);
    }

    // Split the highlight across both ends of the meter during wraparound.
    public static int offset(float page, boolean horizontal, int pitch) {
        return Math.floorMod(Math.round((horizontal ? page : 3-page)*pitch),4*pitch);
    }
}
