package com.simplegrid;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Player
{
    @Setter
    private Position pos;
    private int lives;
    private int supplies;

    public Player(Position start, int lives, int supplies)
    {
        this.pos = start;
        this.lives = lives;
        this.supplies = supplies;
    }

    public void incLife()   { lives++;}
    public void decLife()   { lives--; }
    public void decSupply() { supplies--; }
    public boolean alive()  { return lives > 0; }
}
