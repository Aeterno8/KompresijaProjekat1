package org.kompresija.models;

public class Symbol {
    int value;      // bajt (0–255)
    int count;      // broj pojavljivanja
    String code;

    public Symbol(int value, int count) {
        this.value = value;
        this.count = count;
        this.code = "";
    }

    public int getValue() {
        return value;
    }

    public int getCount() {
        return count;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setValue(int value) {
        this.value = value;
    }
}
