package com.example.chess2;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;
import android.widget.Button;

public class GameActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Brett aus dem Layout holen
        final ChessBoardView boardView = findViewById(R.id.chessBoardView);

        // Spielstand-Anzeige aus dem Layout holen und am Anfang einmal anzeigen ("0")
        final TextView scoreText = findViewById(R.id.scoreText);
        updateScore(scoreText, boardView.getGame());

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
                    return true;
                }
                return false;
            }
        });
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