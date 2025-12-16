package com.simplegrid;

import lombok.Getter;

public class HealCell extends Cell
{
    @Getter
    private boolean sprung = false;
    @Override public char symbol() { return sprung ? '.' : '?'; }
    @Override public void onEnter(Game game, Position pos)
    {
        if (!sprung)
        {
            game.healPlayer(1);
            game.message("Tu pagijai! +1 gyvybe.");
            sprung = true; // po vieno suveikimo tampa saugus
        }
    }
}
