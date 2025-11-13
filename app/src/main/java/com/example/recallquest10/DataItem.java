package com.example.recallquest10;

public class DataItem {
    public String tableName;
    public int cardValue;
    public int clickCount;

    public DataItem(String tableName, int cardValue, int clickCount) {
        this.tableName = tableName;
        this.cardValue = cardValue;
        this.clickCount = clickCount;
    }
}
