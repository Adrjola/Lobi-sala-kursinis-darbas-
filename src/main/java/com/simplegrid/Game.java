package com.simplegrid;

import java.util.Random;
import java.util.Scanner;

public class Game
{

    // --- Konfiguracija  ---
    static final int WIDTH = 10;
    static final int HEIGHT = 10;
    static final double TRAP_RATIO = 0.18;
    static final int START_LIVES = 3;
    static final int START_SUPPLIES = 30;

    enum Phase { TO_TREASURE, BACK_TO_START }

    private final Scanner in = new Scanner(System.in);
    private final Random rng = new Random();

    private Board board;
    private Player player;
    private Phase phase = Phase.TO_TREASURE;
    private boolean running = true;
    private String lastMsg = "";

    public static void main(String[] args)
    {
        new Game().start();
    }

    private void start()
    {
        board = Board.firstStage(WIDTH, HEIGHT, TRAP_RATIO, rng);
        player = new Player(board.getStart(), START_LIVES, START_SUPPLIES);
        println("Tikslas: nueiti iki T, tada grizti i S nemires. WASD judejimas, Q – iseiti.");
        loop();
    }

    private void loop()
    {
        while (running && player.alive())
        {
            draw();
            String cmd = prompt("Komanda (W/A/S/D/Q): ").trim().toLowerCase();
            if (cmd.isEmpty()) continue;
            char c = cmd.charAt(0);
            if (c == 'q') { println("Iki!"); break; }
            handleMove(c);
        }
        if (!player.alive()) println("Netekai visu gyvybiu. Pralaimejai.");
    }

    private void handleMove(char c)
    {
        Position next = switch (c)
        {
            case 'w' -> player.getPos().move(0, -1);
            case 's' -> player.getPos().move(0, 1);
            case 'a' -> player.getPos().move(-1, 0);
            case 'd' -> player.getPos().move(1, 0);
            default -> { message("Nezinoma komanda."); yield player.getPos(); }
        };
        if (!board.inBounds(next))
        {
            message("Siena.");
            return;
        }

        player.setPos(next);

        // Atsargos / badas
        if (player.getSupplies() > 0) player.decSupply();
        else
        {
            player.decLife();
            message("Badauji! -1 gyvybe.");
        }

        // Langelio efektas
        board.cellAt(next).onEnter(this, next);

        // Pergalės sąlygos
        if (phase == Phase.TO_TREASURE && next.equals(board.getTreasure()))
        {
            message("Radai lobi! Lenta permaisoma – grizk i S.");
            board.regenerateTraps(rng);
            phase = Phase.BACK_TO_START;
        }
        else if (phase == Phase.BACK_TO_START && next.equals(board.getStart()))
        {
            draw();
            println("Grizai su lobiu – LAIMETA!");
            running = false;
        }
    }

    void draw()
    {
        println("");
        println("HP: " + player.getLives() + "  Atsargos: " + player.getSupplies() + "  Tikslas: " + (phase == Phase.TO_TREASURE ? "T" : "S"));
        println(board.render(player.getPos(), phase == Phase.TO_TREASURE));
        if (!lastMsg.isEmpty())
        {
            println(lastMsg);
            lastMsg = "";
        }
    }

    // API, kurį naudoja langeliai
    void damagePlayer(int points)
    {
        for (int i = 0; i < points; i++) player.decLife();
    }
    void message(String m)
    {
        lastMsg = m;
    }

    // IO utilitai
    private String prompt(String s)
    {
        System.out.print(s);
        return in.nextLine();
    }
    private void println(String s)
    {
        System.out.println(s);
    }
}
