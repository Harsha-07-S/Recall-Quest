package com.example.recallquest10;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ViewDataActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_data);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        GameDatabaseEasy dbEasy = new GameDatabaseEasy(this);
        GameDatabaseMedium dbMedium = new GameDatabaseMedium(this);

        String mode = getIntent().getStringExtra("mode");
        if (mode == null) {
            Toast.makeText(this, "Mode not specified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        SQLiteDatabase db = mode.equals("Easy") ? dbEasy.getReadableDatabase() : dbMedium.getReadableDatabase();
        List<DataItem> data = getAllData(db);

        DataAdapter adapter = new DataAdapter(data);
        recyclerView.setAdapter(adapter);
    }

    private ArrayList<DataItem> getAllData(SQLiteDatabase db) {
        ArrayList<DataItem> dataItems = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);

        while (cursor.moveToNext()) {
            String tableName = cursor.getString(0);
            if (!tableName.equals("android_metadata") && !tableName.equals("sqlite_sequence")) {
                Cursor tableCursor = db.rawQuery("SELECT * FROM " + tableName, null);

                int cardValueIndex = tableCursor.getColumnIndex("card_value");
                int clickCountIndex = tableCursor.getColumnIndex("click_count");

                if (cardValueIndex != -1 && clickCountIndex != -1) {
                    while (tableCursor.moveToNext()) {
                        int cardValue = tableCursor.getInt(cardValueIndex);
                        int clickCount = tableCursor.getInt(clickCountIndex);
                        dataItems.add(new DataItem(tableName, cardValue, clickCount));
                    }
                }
                tableCursor.close();
            }
        }
        cursor.close();
        return dataItems;
    }
}
