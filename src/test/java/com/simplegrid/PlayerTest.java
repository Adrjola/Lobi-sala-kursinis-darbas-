package com.simplegrid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {

    @Test
    void decLifeReducesLivesByOne() {
        Player p = new Player(new Position(0, 0), 3, 10);
        p.decLife();
        assertEquals(2, p.getLives(),
                "Po vieno decLife() is 3 gyvybiu turetu likti 2");
    }

    @Test
    void aliveIsFalseWhenNoLivesLeft() {
        Player p = new Player(new Position(0, 0), 1, 10);
        assertTrue(p.alive(), "Pries mirties smugi alive() turetu buti true");
        p.decLife();
        assertFalse(p.alive(), "Po gyvybiu praradimo alive() turetu buti false");
    }

    @Test
    void decSupplyReducesSupplies() {
        Player p = new Player(new Position(0, 0), 3, 5);
        p.decSupply();
        assertEquals(4, p.getSupplies(),
                "Po decSupply() is 5 atsargu turetu likti 4");
    }
}
