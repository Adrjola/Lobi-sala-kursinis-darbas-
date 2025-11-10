package com.simplegrid;

import lombok.Getter;

public class TrapCell extends Cell
{
    @Getter
    private boolean sprung = false;
    @Override public char symbol() { return sprung ? '.' : '?'; }
    @Override public void onEnter(Game game, Position pos)
    {
        if (!sprung)
        {
            game.damagePlayer(1);
            game.message("Patekai i spastus! -1 gyvybe.");
            sprung = true; // po vieno suveikimo tampa saugus
        }
    }
}
