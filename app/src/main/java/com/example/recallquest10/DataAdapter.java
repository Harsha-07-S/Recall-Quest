package com.example.recallquest10;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DataAdapter extends RecyclerView.Adapter<DataAdapter.ViewHolder> {

    private final List<DataItem> dataList;

    public DataAdapter(List<DataItem> dataList) {
        this.dataList = dataList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tableNameView, cardValueView, clickCountView;

        public ViewHolder(View view) {
            super(view);
            tableNameView = view.findViewById(R.id.tableName);
            cardValueView = view.findViewById(R.id.cardValue);
            clickCountView = view.findViewById(R.id.clickCount);
        }
    }

    @NonNull
    @Override
    public DataAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_data_row, parent, false);
        return new ViewHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DataItem item = dataList.get(position);
        holder.tableNameView.setText("Table: " + item.tableName);
        holder.cardValueView.setText("Card Value: " + item.cardValue);
        holder.clickCountView.setText("Click Count: " + item.clickCount);
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }
}
