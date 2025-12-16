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
    static final double HEAL_RATIO = 0.2;

    // Dabartinė žaidimo būsena (State pattern)
    private GamePhase phase = new ToTreasurePhase();

    private final Scanner in = new Scanner(System.in);
    private final Random rng = new Random();

    private Board board;
    private Player player;
    private boolean running = true;
    private String lastMsg = "";

    public static void main(String[] args)
    {
        new Game().start();
    }

    private void start()
    {
        board = Board.firstStage(WIDTH, HEIGHT, TRAP_RATIO, HEAL_RATIO, rng);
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

        // Langelio efektas // Polimorfizmas
        board.cellAt(next).onEnter(this, next);

        // Fazės (state) logika po ėjimo // Polimorfizmas
        phase.afterMove(this, next);
    }

    void draw()
    {
        println("");
        println("HP: " + player.getLives() + "  Atsargos: " + player.getSupplies() + "  Tikslas: " + phase.targetSymbol());
        println(board.render(player.getPos(), phase.showTreasure()));
        if (!lastMsg.isEmpty())
        {
            println(lastMsg);
            lastMsg = "";
        }
    }

    void healPlayer(int points)
    {
        for (int i = 0; i < points; i++) player.incLife();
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


    // Bendra fazių sąsaja – State interfeisas
    private interface GamePhase {
        // Ką daryti po kiekvieno žaidėjo ėjimo į poziciją newPos
        void afterMove(Game game, Position newPos);

        // Koks simbolis rodomas kaip tikslas HUD'e ('T' arba 'S')
        char targetSymbol();

        // Ar šioje fazėje lentoje rodomas lobis T
        boolean showTreasure();
    }

    // Pirma fazė – link lobio (T)
    private static class ToTreasurePhase implements GamePhase
    {

        @Override
        public void afterMove(Game game, Position newPos)
        {
            // Jei pasiekėm lobį – perjungiame žaidimą į antrą fazę
            if (newPos.equals(game.board.getTreasure()))
            {
                game.message("Radai lobi! Lenta permaisoma – grizk i S");
                game.board.regenerateTraps(game.rng);
                game.phase = new BackToStartPhase();
            }
        }

        @Override
        public char targetSymbol()
        {
            return 'T';
        }

        @Override
        public boolean showTreasure()
        {
            return true;    // šitoje fazėje lobis matomas
        }
    }

    // Antra fazė – grįžimas į startą (S)
    private static class BackToStartPhase implements GamePhase
    {

        @Override
        public void afterMove(Game game, Position newPos)
        {
            // Jei grįžom į starto langelį – laimėjom
            if (newPos.equals(game.board.getStart()))
            {
                game.draw();
                game.println("Grizai su lobiu – LAIMEJAI!");
                game.running = false;
            }
        }

        @Override
        public char targetSymbol()
        {
            return 'S';
        }

        @Override
        public boolean showTreasure()
        {
            return false;   // antrame etape lobio neberodom
        }
    }

}
