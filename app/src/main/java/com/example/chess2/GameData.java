package com.example.chess2;

/**
 * Singleton 6.2: hält das laufende Spiel,
 * damit es beim Drehen und beim Wechsel zwischen Screens erhalten bleibt.
 */
public class GameData {

    // 6.2.2: die einzige Instanz, wird beim Laden der Klasse erzeugt
    private static final GameData instance = new GameData();

    // Das laufende Spiel (nicht static, es gehört zu dem einen Objekt)
    private ChessGame game;

    // privater Konstruktor, von außen ist kein new GameData() möglich
    private GameData() {
        game = new ChessGame();
    }

    // Zugriff auf die einzige Instanz
    public static GameData getInstance() {
        return instance;
    }

    // Getter für die Daten
    public ChessGame getGame() {
        return game;
    }

    // Neues Spiel starten: das alte wird durch ein frisches ersetzt
    public void newGame() {
        game = new ChessGame();
    }
}
