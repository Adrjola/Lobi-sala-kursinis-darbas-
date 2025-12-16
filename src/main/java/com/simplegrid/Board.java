package com.simplegrid;

import lombok.Getter;
import java.util.Random;

public class Board
{
    private final int width, height;
    private final Cell[][] cells;
    private final double trapRatio;
    private final double healRatio;

    @Getter
    private Position start;

    @Getter
    private Position treasure;

    private Board(int width, int height, double trapRatio, double healRatio)
    {
        this.width = width;
        this.height = height;
        this.trapRatio = trapRatio;
        this.healRatio = healRatio;
        this.cells = new Cell[height][width];
    }

    // Pirmas etapas (matosi lobis)
    public static Board firstStage(int w, int h, double trapRatio, double healRatio, Random rng)
    {
        Board b = new Board(w, h, trapRatio, healRatio);
        b.fillEmpty();
        b.start = new Position(0, 0);
        b.set(b.start, new StartCell());
        // Lobis toliau nuo starto
        do
        {
            b.treasure = new Position(rng.nextInt(w), rng.nextInt(h));
        }
        while (b.treasure.equals(b.start)); // garantuoja, kad nebūtų 0,0 pozicijoje
        b.set(b.treasure, new TreasureCell());
        b.scatterTraps(rng);
        b.scatterHeals(rng);
        return b;
    }

    // Antram etapui – tik iš naujo išmėtom spąstus
    public void regenerateTraps(Random rng)
    {
        // nuvalom viską, išskyrus S (startą)
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
            {
                Position p = new Position(x, y);
                if (!p.equals(start)) cells[y][x] = new EmptyCell();
            }
        scatterTraps(rng);
        scatterHeals(rng);
    }

    private void fillEmpty()
    {
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++)
                cells[y][x] = new EmptyCell();
    }

    private void scatterTraps(Random rng)
    {
        int total = (int) Math.round(width * height * trapRatio);
        int placed = 0, tries = 0;
        while (placed < total && tries++ < width * height * 10)
        {
            int x = rng.nextInt(width), y = rng.nextInt(height);
            Position p = new Position(x, y);
            if (p.equals(start) || p.equals(treasure)) continue;
            if (!(cells[y][x] instanceof EmptyCell)) continue;
            cells[y][x] = new TrapCell();
            placed++;
        }
    }
    private void scatterHeals(Random rng)
    {
        int total = (int) Math.round(width * height * healRatio);
        int placed = 0, tries = 0;
        while (placed < total && tries++ < width * height * 10)
        {
            int x = rng.nextInt(width), y = rng.nextInt(height);
            Position p = new Position(x, y);
            if (p.equals(start) || p.equals(treasure)) continue;
            if (!(cells[y][x] instanceof EmptyCell)) continue;
            cells[y][x] = new HealCell();
            placed++;
        }
    }

    public boolean inBounds(Position p)
    {
        return p.x() >= 0 && p.x() < width && p.y() >= 0 && p.y() < height;
    }

    public Cell cellAt(Position p)
    {
        return cells[p.y()][p.x()];
    }
    public void set(Position p, Cell c)
    {
        cells[p.y()][p.x()] = c;
    }

    public String render(Position player, boolean showTreasure)
    {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < height; y++)
        {
            for (int x = 0; x < width; x++)
            {
                char ch = '.';
                Position p = new Position(x, y);
                if (p.equals(start)) ch = 'S';
                if (showTreasure && p.equals(treasure)) ch = 'T';
                if (p.equals(player)) ch = 'P';
                sb.append(ch).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
