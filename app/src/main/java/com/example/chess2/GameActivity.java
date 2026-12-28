package com.example.chess2;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Brett aus dem Layout holen
        final ChessBoardView boardView = findViewById(R.id.chessBoardView);

        // Touch-Listener anmelden
        boardView.setOnTouchListener(new View.OnTouchListener() {

            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                // Nur reagieren, wenn der Finger aufsetzt
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    boardView.tap(motionEvent.getX(), motionEvent.getY());
                    boardView.invalidate(); // neu zeichnen -> onDraw wird aufgerufen
                    return true;
                }
                return false;
            }
        });
    }
}