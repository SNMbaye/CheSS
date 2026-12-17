package com.example.chess2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;


public class ChessBoardView extends View {
    // Model: gibt an welche Figur wo steht (später zum Zeichnen der Figuren)
    private final ChessBoard board = new ChessBoard();


    // Paints als Instanzvariablen, damit sie nicht bei jedem onDraw neu entstehen
    private final Paint lightPaint = new Paint();
    private final Paint darkPaint = new Paint();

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
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Feldgröße: die kleinere Seite durch 8, damit die Felder quadratisch sind
        float cell = Math.min(getWidth(), getHeight()) / 8f;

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

                white = !white; // nächstes Feld in der Reihe: andere Farbe
            }
            white = !white; // neue Reihe beginnt mit derselben Farbe wie das letzte Feld
        }
    }
}
