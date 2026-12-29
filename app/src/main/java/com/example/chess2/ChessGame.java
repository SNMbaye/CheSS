package com.example.chess2;

import java.util.ArrayList;
import java.util.List;

/**
 * Spiellogik (Model): kennt das Brett, weiß, wer am Zug ist,
 * und prüft, ob ein Zug nach den Schachregeln erlaubt ist.
 * Fehlt: Schach/Schachmatt, Rochade, en passant, Bauernumwandlung.
 */
public class ChessGame {
    // Das Brett mit allen Figuren
    private final ChessBoard board = new ChessBoard();


    // Wer ist am Zug? Weiß beginnt.
    private PieceColor currentPlayer = PieceColor.WHITE;


    // Geschlagene Figuren: capturedByWhite enthält die schwarzen Figuren,
    // die Weiß geschlagen hat, capturedByBlack umgekehrt
    private final List<ChessPiece> capturedByWhite = new ArrayList<>();
    private final List<ChessPiece> capturedByBlack = new ArrayList<>();


    // Bedenkzeit pro Spieler: 5 Minuten in Millisekunden
    private static final long START_TIME = 5 * 60 * 1000;

    // Restzeit der beiden Uhren
    private long whiteTimeLeft = START_TIME;
    private long blackTimeLeft = START_TIME;

    public ChessBoard getBoard() {
        return board;
    }


    public PieceColor getCurrentPlayer() {
        return currentPlayer;
    }

    public List<ChessPiece> getCapturedByWhite() {
        return capturedByWhite;
    }

    public List<ChessPiece> getCapturedByBlack() {
        return capturedByBlack;
    }

    // Spielstand = Materialvorteil aus Sicht von Weiß:
    // Wert der von Weiß geschlagenen Figuren minus Wert der von Schwarz geschlagenen.
    // Positiv = Weiß führt, negativ = Schwarz führt, 0 = ausgeglichen
    public int getScore() {
        int score = 0;
        for (ChessPiece piece : capturedByWhite) {
            score = score + piece.getType().getValue();
        }
        for (ChessPiece piece : capturedByBlack) {
            score = score - piece.getType().getValue();
        }
        return score;

    }

    // Restzeit von Weiß bzw. Schwarz in Millisekunden
    public long getWhiteTimeLeft() {
        return whiteTimeLeft;
    }

    public long getBlackTimeLeft() {
        return blackTimeLeft;
    }

    // Zieht die vergangene Zeit von der Uhr des Spielers ab, der am Zug ist.
    // Wird von der GameActivity etwa jede Sekunde aufgerufen.
    public void tick(long elapsedMillis) {
        if (isTimeOver()) {
            return; // Spiel ist vorbei, Uhren stehen
        }
        if (currentPlayer == PieceColor.WHITE) {
            whiteTimeLeft = Math.max(0, whiteTimeLeft - elapsedMillis);
        } else {
            blackTimeLeft = Math.max(0, blackTimeLeft - elapsedMillis);
        }
    }

    // true, sobald eine der beiden Uhren bei 0 angekommen ist
    public boolean isTimeOver() {
        return whiteTimeLeft == 0 || blackTimeLeft == 0;
    }


    // Führt den Zug aus, wenn er erlaubt ist.
    // Rückgabe: true = gezogen, false = Zug nicht erlaubt
    public boolean makeMove(ChessMove move) {
        // Ist eine Uhr abgelaufen, ist das Spiel vorbei: keine Züge mehr
        if (isTimeOver()) {
            return false;
        }
        if (!isLegalMove(move)) {
            return false;
        }


        // Zug ausführen; movePiece liefert die geschlagene Figur (oder null)
        ChessPiece captured = board.movePiece(move);

        // Geschlagene Figur dem Spieler gutschreiben, der gerade gezogen hat
        if (captured != null) {
            if (currentPlayer == PieceColor.WHITE) {
                capturedByWhite.add(captured);
            } else {
                capturedByBlack.add(captured);
            }
        }
        switchPlayer();
        return true;
    }


    // Nach jedem Zug ist die andere Farbe dran
    private void switchPlayer() {
        if (currentPlayer == PieceColor.WHITE) {
            currentPlayer = PieceColor.BLACK;
        } else {
            currentPlayer = PieceColor.WHITE;
        }
    }


    // Prüft, ob ein Zug erlaubt ist
    public boolean isLegalMove(ChessMove move) {
        // 1. Start und Ziel müssen auf dem Brett liegen
        if (!board.isOnBoard(move.fromRow, move.fromCol)
                || !board.isOnBoard(move.toRow, move.toCol)) {
            return false;
        }


        // 2. Auf dem Startfeld muss eine Figur des Spielers stehen, der am Zug ist
        ChessPiece piece = board.getPiece(move.fromRow, move.fromCol);
        if (piece == null || piece.getColor() != currentPlayer) {
            return false;
        }


        // 3. Stehenbleiben ist kein Zug
        if (move.fromRow == move.toRow && move.fromCol == move.toCol) {
            return false;
        }


        // 4. Eigene Figuren darf man nicht schlagen
        ChessPiece target = board.getPiece(move.toRow, move.toCol);
        if (target != null && target.getColor() == piece.getColor()) {
            return false;
        }


        // 5. Wie weit geht der Zug? (positiv = nach unten / nach rechts)
        int dRow = move.toRow - move.fromRow;
        int dCol = move.toCol - move.fromCol;


        // 6. Jede Figur hat ihre eigene Bewegungsregel
        switch (piece.getType()) {
            case PAWN:
                return isLegalPawnMove(move, piece, target, dRow, dCol);
            case KNIGHT:
                return isLegalKnightMove(dRow, dCol);
            case BISHOP:
                return isLegalBishopMove(move, dRow, dCol);
            case ROOK:
                return isLegalRookMove(move, dRow, dCol);
            case QUEEN:
                // Die Dame zieht wie Läufer ODER Turm
                return isLegalBishopMove(move, dRow, dCol) || isLegalRookMove(move, dRow, dCol);
            default: // KING
                // Der König zieht genau ein Feld in jede Richtung
                return Math.abs(dRow) <= 1 && Math.abs(dCol) <= 1;
        }
    }


    // Bauer: geradeaus ziehen, schräg schlagen
    private boolean isLegalPawnMove(ChessMove move, ChessPiece piece, ChessPiece target,
                                    int dRow, int dCol) {
        // Weiß zieht nach oben (Zeile wird kleiner), Schwarz nach unten (Zeile wird größer)
        int direction;
        if (piece.getColor() == PieceColor.WHITE) {
            direction = -1;
        } else {
            direction = 1;
        }


        // Ein Feld geradeaus, Zielfeld muss leer sein
        if (dCol == 0 && dRow == direction && target == null) {
            return true;
        }


        // Zwei Felder geradeaus: nur beim ersten Zug, beide Felder müssen leer sein
        if (dCol == 0 && dRow == 2 * direction && !piece.hasMoved() && target == null) {
            ChessPiece between = board.getPiece(move.fromRow + direction, move.fromCol);
            return between == null;
        }


        // Ein Feld schräg nach vorne, nur wenn dort eine gegnerische Figur steht
        if (Math.abs(dCol) == 1 && dRow == direction && target != null) {
            return true;
        }


        return false;
    }


    // Springer: zwei Felder in eine Richtung und eins zur Seite ("L-Form"), darf springen
    private boolean isLegalKnightMove(int dRow, int dCol) {
        int r = Math.abs(dRow);
        int c = Math.abs(dCol);
        return (r == 2 && c == 1) || (r == 1 && c == 2);
    }


    // Läufer: schräg, beliebig weit, aber nicht über andere Figuren
    private boolean isLegalBishopMove(ChessMove move, int dRow, int dCol) {
        return Math.abs(dRow) == Math.abs(dCol) && isPathClear(move, dRow, dCol);
    }


    // Turm: gerade (waagerecht oder senkrecht), beliebig weit, aber nicht über andere Figuren
    private boolean isLegalRookMove(ChessMove move, int dRow, int dCol) {
        return (dRow == 0 || dCol == 0) && isPathClear(move, dRow, dCol);
    }


    // Prüft, ob alle Felder ZWISCHEN Start und Ziel leer sind
    private boolean isPathClear(ChessMove move, int dRow, int dCol) {
        // Schrittweite pro Feld: -1, 0 oder +1
        int stepRow = Integer.signum(dRow);
        int stepCol = Integer.signum(dCol);


        int row = move.fromRow + stepRow;
        int col = move.fromCol + stepCol;
        while (row != move.toRow || col != move.toCol) {
            if (board.getPiece(row, col) != null) {
                return false; // Hier steht etwas im Weg
            }
            row = row + stepRow;
            col = col + stepCol;
        }
        return true;
    }


}
