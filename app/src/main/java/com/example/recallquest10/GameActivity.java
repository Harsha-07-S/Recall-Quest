// GameActivity.java
package com.example.recallquest10;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        TextView gameStatus = findViewById(R.id.gameStatus);
        gameStatus.setText("Game Started!");
    }
}
