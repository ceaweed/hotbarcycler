package com.example.hotbarcycler;

final class Rotation {
    @FunctionalInterface
    interface Swap { void accept(int slot, int hotbarIndex); }

    // Player menu slots 9..35 are the three inventory rows. SWAP buttons 0..8 select the hotbar.
    static void apply(int column, boolean next, Swap swap) {
        if (column < 0 || column >= 9) return;
        for (int step = 0; step < 3; step++) {
            int row = next ? 3 - step : 1 + step;
            swap.accept(row * 9 + column, column);
        }
    }
}
