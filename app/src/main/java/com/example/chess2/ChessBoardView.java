package com.example.chess2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;


public class ChessBoardView extends View {
    // Model: Spiellogik (wer ist am Zug, welche Züge sind erlaubt)
    private final ChessBoard game = new ChessGame();
    // Abkürzung zum Brett dieses Spiels (welche Figur wo steht), z. B. für onDraw
    private final ChessBoard board = game.getBoard();


    // Paints als Instanzvariablen, damit sie nicht bei jedem onDraw neu entstehen
    private final Paint lightPaint = new Paint();
    private final Paint darkPaint = new Paint();

    // Paints für die Figuren-Symbole: Füllung und schwarzer Rand
    private final Paint piecePaint = new Paint();
    private final Paint outlinePaint = new Paint();

    // Paint für die Markierung des ausgewählten Feldes
    private final Paint selectPaint = new Paint();

    // Ausgewähltes Feld; -1 bedeutet: nichts ausgewählt
    private int selectedRow = -1;
    private int selectedCol = -1;

    // Geschlagene Figuren: capturedByWhite enthält schwarze Figuren und umgekehrt
    private final List<ChessPiece> capturedByWhite = new ArrayList<>();
    private final List<ChessPiece> capturedByBlack = new ArrayList<>();

    public List<ChessPiece> getCapturedByWhite() { return capturedByWhite; }
    public List<ChessPiece> getCapturedByBlack() { return capturedByBlack; }

    // Wird benutzt, wenn die View im Code mit new ChessBoardView(this) erzeugt wird
    public ChessBoardView(Context context) {
        super(context);
        init();
    }

    // Wird benutzt, wenn die View im XML-Layout (activity_game.xml) steht
    public ChessBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    // Gemeinsame Einstellungen für beide Konstruktoren
    private void init() {
        lightPaint.setColor(Color.parseColor("#EEEED2"));
        darkPaint.setColor(Color.parseColor("#769656"));

        // Symbole mittig im Feld ausrichten
        piecePaint.setTextAlign(Paint.Align.CENTER);
        outlinePaint.setTextAlign(Paint.Align.CENTER);

        // Der Rand: nur Kontur, nicht gefüllt
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(3);
        outlinePaint.setColor(Color.BLACK);
        // Markierung: Gelb, halbtransparent (die ersten zwei Stellen "99" = Deckkraft)
        selectPaint.setColor(Color.parseColor("#99F6E05E"));
    }



    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Feldgröße: die kleinere Seite durch 8, damit die Felder quadratisch sind
        float cell = Math.min(getWidth(), getHeight()) / 8f;

        // Schriftgröße hängt von der Feldgröße ab
        piecePaint.setTextSize(cell * 0.8f);
        outlinePaint.setTextSize(cell * 0.8f);

        boolean white = true;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                // Farbe für dieses Feld wählen
                Paint paint;
                if (white) {
                    paint = lightPaint;
                } else {
                    paint = darkPaint;
                }

                // Position des Feldes berechnen
                float left = col * cell;
                float top = row * cell;
                float right = left + cell;
                float bottom = top + cell;

                canvas.drawRect(left, top, right, bottom, paint);

                // Ausgewähltes Feld halbtransparent markieren (vor der Figur,
                // damit die Figur darüber gezeichnet wird)
                if (row == selectedRow && col == selectedCol) {
                    canvas.drawRect(left, top, right, bottom, selectPaint);
                }

                // Figur auf diesem Feld zeichnen (falls eine da ist)
                ChessPiece piece = board.getPiece(row, col);
                if (piece != null) {
                    String symbol = piece.getType().getSymbol();

                    // Mittelpunkt des Feldes; y etwas tiefer, weil Text auf der Grundlinie steht
                    float x = left + cell / 2;
                    float y = top + cell * 0.8f;

                    if (piece.getColor() == PieceColor.WHITE) {
                        piecePaint.setColor(Color.WHITE);
                    } else {
                        piecePaint.setColor(Color.BLACK);
                    }

                    canvas.drawText(symbol, x, y, piecePaint);   // Füllung
                    canvas.drawText(symbol, x, y, outlinePaint); // Rand
                }

                white = !white; // nächstes Feld in der Reihe: andere Farbe
            }
            white = !white; // neue Reihe beginnt mit derselben Farbe wie das letzte Feld
        }
    }

    // Liefert das Schach-Symbol zum Figurentyp.
    // Für beide Farben wird das ausgefüllte Symbol benutzt und selbst eingefärbt.
    // \uFE0E sorgt dafür, dass es als Text und nicht als buntes Emoji angezeigt wird.
    private String symbolFor(PieceType type) {
        switch (type) {
            case KING:
                return "\u265A\uFE0E";
            case QUEEN:
                return "\u265B\uFE0E";
            case ROOK:
                return "\u265C\uFE0E";
            case BISHOP:
                return "\u265D\uFE0E";
            case KNIGHT:
                return "\u265E\uFE0E";
            default:
                return "\u265F\uFE0E"; // PAWN
        }
    }

    // Wird vom Touch-Listener in der GameActivity aufgerufen
    // Umrechnen der Touch-Position in ein Feld und auswählen
    public void tap(float x, float y) {
        // Welches Feld wurde getroffen? Gleiche Feldgröße wie in onDraw
        float cell = Math.min(getWidth(), getHeight()) / 8f;
        int col = (int) (x / cell);
        int row = (int) (y / cell);

        // Touch außerhalb des Bretts ignorieren
        if (!board.isOnBoard(row, col)) {
            return;
        }

        ChessPiece tapped = board.getPiece(row, col);

        if (selectedRow == -1) {
            // Fall 1: Noch nichts ausgewählt -> Figur auswählen (nur wer am Zug ist)
            if (tapped != null && tapped.getColor() == game.getCurrentPlayer()) {
                selectedRow = row;
                selectedCol = col;
            }
        } else if (row == selectedRow && col == selectedCol) {
            // Fall 2: Dasselbe Feld nochmal angetippt -> Auswahl aufheben
            selectedRow = -1;
            selectedCol = -1;
        } else if (tapped != null
                && tapped.getColor() == board.getPiece(selectedRow, selectedCol).getColor()) {
            // Fall 3: Andere Figur derselben Farbe -> Auswahl wechseln
            selectedRow = row;
            selectedCol = col;
        } else {
            // Fall 4: Leeres oder gegnerisches Feld -> ziehen (noch OHNE Regelprüfung)
            boolean moved = game.makeMove(new ChessMove(selectedRow, selectedCol, row, col));
            if (moved) {
            selectedRow = -1;
            selectedCol = -1;
            }
            // Bei einem unerlaubten Zug bleibt die Figur ausgewählt

            ChessPiece mover = board.getPiece(selectedRow, selectedCol);
            ChessPiece captured = board.movePiece(new ChessMove(selectedRow, selectedCol, row, col));
            if (captured != null) {
                if (mover.getColor() == PieceColor.WHITE) {
                    capturedByWhite.add(captured);
                } else {
                    capturedByBlack.add(captured);
                }
            }
        }

    }
}
