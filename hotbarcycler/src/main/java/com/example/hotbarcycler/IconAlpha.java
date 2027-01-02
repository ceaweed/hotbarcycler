package com.example.hotbarcycler;

public interface IconAlpha {
    // Only set while extracting one of our HUD items on the client thread.
    ThreadLocal<Integer> CURRENT = new ThreadLocal<>();
    int hotbarcycler$tint();
}
