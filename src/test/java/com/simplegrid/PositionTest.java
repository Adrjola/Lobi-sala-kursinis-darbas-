package com.simplegrid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PositionTest {

    @Test
    void moveChangesCoordinatesCorrectly() {
        Position p = new Position(2, 3);
        Position moved = p.move(1, -2);  // tavo move(dx, dy)

        assertEquals(new Position(3, 1), moved,
                "Position.move(1, -2) is (2,3) turetu duoti (3,1)");
    }

    @Test
    void equalsWorksForSameCoordinates() {
        Position a = new Position(4, 5);
        Position b = new Position(4, 5);

        assertEquals(a, b, "Dvi pozicijos su tais paciais x,y turi buti lygios");
    }
}
