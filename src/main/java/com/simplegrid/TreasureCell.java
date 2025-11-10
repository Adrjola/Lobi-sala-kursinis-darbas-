package com.simplegrid;

public class TreasureCell extends Cell
{
    @Override
    public char symbol()
    {
        return 'T';
    }
    @Override
    public void onEnter(Game game, Position pos)
    {
        // Reali logika vykdoma Game po judesio; čia tyčia palikta tuščia.
    }
}
