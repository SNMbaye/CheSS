package com.example.chess2;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;
import android.widget.Button;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

public class GameActivity extends AppCompatActivity {

    // Anzeigen, die auch außerhalb von onCreate gebraucht werden (Uhren)
    private TextView yourTimerText;   // Du = Weiß (unten)
    private TextView rivalTimerText;  // Gegner = Schwarz (oben)

    // Handler: führt Code zeitverzögert aus (hier: jede Sekunde die Uhr weiterzählen)
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Zeitpunkt der letzten Uhr-Aktualisierung, um die wirklich vergangene Zeit zu messen
    private long lastTickTime;

    // Wird jede Sekunde ausgeführt: Zeit abziehen, Anzeige aktualisieren, nächsten Takt planen
    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            ChessGame game = GameData.getInstance().getGame();

            long now = SystemClock.elapsedRealtime();
            game.tick(now - lastTickTime);
            lastTickTime = now;

            updateClocks();

            if (game.isTimeOver()) {
                showTimeOver(game);
            } else {
                handler.postDelayed(this, 1000); // in 1 Sekunde wieder ausführen
            }
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Brett aus dem Layout holen
        final ChessBoardView boardView = findViewById(R.id.chessBoardView);

        // Spielstand-Anzeige aus dem Layout holen und am Anfang einmal anzeigen ("0")
        final TextView scoreText = findViewById(R.id.scoreText);
        updateScore(scoreText, boardView.getGame());

        // Uhren aus dem Layout holen und anzeigen (auch nach dem Drehen den richtigen Stand)
        yourTimerText = findViewById(R.id.yourTimerText);
        rivalTimerText = findViewById(R.id.rivalTimerText);
        updateClocks();

        // Spiel beenden: neues Spiel vorbereiten und zurück zum vorherigen Screen
        Button endGameButton = findViewById(R.id.endGameButton);
        endGameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GameData.getInstance().newGame();
                finish();
            }
        });

        // Touch-Listener anmelden
        boardView.setOnTouchListener(new View.OnTouchListener() {

            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                // Nur reagieren, wenn der Finger aufsetzt
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    boardView.tap(motionEvent.getX(), motionEvent.getY());
                    boardView.invalidate(); // neu zeichnen -> onDraw wird aufgerufen
                    updateScore(scoreText, boardView.getGame()); // Spielstand aktualisieren
                    updateClocks(); // nach einem Zug sofort die andere Uhr hervorheben
                    return true;
                }
                return false;
            }
        });
    }

    // Lifecycle (Kipp 10.3.2): Screen ist sichtbar -> Uhr starten
    @Override
    protected void onResume() {
        super.onResume();
        if (!GameData.getInstance().getGame().isTimeOver()) {
            lastTickTime = SystemClock.elapsedRealtime();
            handler.postDelayed(clockTick, 1000);
        }
    }

    // Lifecycle (Kipp 10.3.2): Screen wird verlassen oder gedreht -> Uhr anhalten
    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockTick);
    }

    // Zeigt beide Uhren an und hebt die Uhr des Spielers hervor, der am Zug ist
    private void updateClocks() {
        ChessGame game = GameData.getInstance().getGame();

        yourTimerText.setText(formatTime(game.getWhiteTimeLeft()));
        rivalTimerText.setText(formatTime(game.getBlackTimeLeft()));

        if (game.getCurrentPlayer() == PieceColor.WHITE) {
            highlight(yourTimerText, true);
            highlight(rivalTimerText, false);
        } else {
            highlight(yourTimerText, false);
            highlight(rivalTimerText, true);
        }
    }


    // Aktive Uhr: lila Hintergrund, weiße Schrift. Inaktive Uhr: ohne Hintergrund, dunkle Schrift
    private void highlight(TextView timerText, boolean active) {
        if (active) {
            timerText.setBackgroundColor(Color.parseColor("#6750A4"));
            timerText.setTextColor(Color.WHITE);
        } else {
            timerText.setBackgroundColor(Color.TRANSPARENT);
            timerText.setTextColor(Color.parseColor("#262036"));
        }
    }

    // Macht aus Millisekunden einen Text wie "04:07"
    private String formatTime(long millis) {
        long totalSeconds = (millis + 999) / 1000; // aufrunden, damit 00:00 erst am Ende erscheint
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return twoDigits(minutes) + ":" + twoDigits(seconds);
    }

    // Einstellige Zahlen mit führender 0: 7 -> "07"
    private String twoDigits(long number) {
        if (number < 10) {
            return "0" + number;
        }
        return String.valueOf(number);
    }

    // Meldung, wenn eine Uhr abgelaufen ist. Wer am Zug ist, hat die Zeit überschritten.
    private void showTimeOver(ChessGame game) {
        String winner;
        if (game.getCurrentPlayer() == PieceColor.WHITE) {
            winner = "Schwarz";
        } else {
            winner = "Weiß";
        }
        Toast.makeText(this, "Zeit abgelaufen – " + winner + " gewinnt", Toast.LENGTH_LONG).show();
    }


    // Zeigt den Spielstand aus Sicht von Weiß an, z. B. "+3", "-1" oder "0"
    private void updateScore(TextView scoreText, ChessGame game) {
        int score = game.getScore();
        if (score > 0) {
            scoreText.setText("+" + score);
        } else {
            scoreText.setText(String.valueOf(score));
        }
    }
}