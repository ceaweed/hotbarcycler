package com.example.hotbarcycler;

import java.util.Arrays;
import java.util.stream.IntStream;

public class RotationTest {
    private static void cycle(int[] slots, int col, boolean next) {
        Rotation.apply(col, next, (slot, button) -> {
            assert slot >= 9 && slot < 36 && button == col && slot % 9 == col;
            int tmp = slots[slot];
            slots[slot] = slots[button];
            slots[button] = tmp;
        });
    }

    public static void main(String[] args) {
        int[] initial = IntStream.range(0, 36).toArray();
        for (boolean next : new boolean[]{true, false}) {
            for (int column = 0; column < 9; column++) {
                int[] items = initial.clone();
                cycle(items, column, next);
                for (int i = 0; i < 36; i++)
                    assert items[i] == (i % 9 == column ? (i + (next ? 9 : 27)) % 36 : i);
                cycle(items, column, !next);
                assert Arrays.equals(initial, items);
            }
            int[] items = initial.clone();
            for (int n = 1; n <= 4; n++) {
                for (int col = 0; col < 9; col++) cycle(items, col, next);
                for (int i = 0; i < 36; i++) assert items[i] == (i + n * (next ? 9 : 27)) % 36;
            }
            cycle(items, -1, next);
            cycle(items, 9, next);
            assert Arrays.equals(initial, items);
        }
        System.out.println("Column, inverse, row, wraparound and invalid slot checks passed");
    }
}
