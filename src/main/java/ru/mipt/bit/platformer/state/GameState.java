package ru.mipt.bit.platformer.state;

public class GameState {
    private boolean showHealthBars = false;

    public boolean isShowHealthBars() {
        return showHealthBars;
    }

    public void toggleHealthBars() {
        this.showHealthBars = !this.showHealthBars;
    }
}