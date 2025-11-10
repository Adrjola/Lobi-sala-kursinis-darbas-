package com.simplegrid;

public abstract class Cell
{
    public abstract char symbol();
    public void onEnter(Game game, Position pos) { /* default – nieko */ }
}
