package com.simplegrid;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {

    @Test
    void inBoundsReturnsTrueForCellsInsideBoard() {
        Board b = Board.firstStage(10, 8, 0.2, 0.3 ,new Random(0));

        assertTrue(b.inBounds(new Position(0, 0)));
        assertTrue(b.inBounds(new Position(9, 7)));
        assertTrue(b.inBounds(new Position(5, 3)));
    }

    @Test
    void inBoundsReturnsFalseOutsideBoard() {
        Board b = Board.firstStage(10, 8, 0.2, 0.2, new Random(0));

        assertFalse(b.inBounds(new Position(-1, 0)));
        assertFalse(b.inBounds(new Position(0, -1)));
        assertFalse(b.inBounds(new Position(10, 0)));
        assertFalse(b.inBounds(new Position(0, 8)));
    }

    @Test
    void startCellIsSAndTreasureCellIsTInRender() {
        int w = 5, h = 5;
        double trapRatio = 0.0;
        double healRatio = 0.2;
        Board b = Board.firstStage(w, h, trapRatio, healRatio, new Random(0)); // be spastu paprasciau

        // Pasirenkam zaidejo pozicija, kuri NERA nei startas, nei lobis
        Position candidate = new Position(0, 1);              // bet kuris langelis lentoje, ne (0,0)
        if (candidate.equals(b.getTreasure())) {
            candidate = new Position(1, 0);                   // jei sutapo su lobiu, imam kita
        }
        Position playerPos = candidate;

        String rendered = b.render(playerPos, true);          // rodom lobi

        // Patikrinam, kad bent kazkur yra 'T'
        assertTrue(rendered.contains("T"),
                "Pirmoje fazeje render turetu rodyti lobio 'T' simboli");

        // Patikrinam, kad yra 'S' (starto) simbolis
        assertTrue(rendered.contains("S"),
                "Render turetu rodyti starto 'S' simboli");
    }
}
