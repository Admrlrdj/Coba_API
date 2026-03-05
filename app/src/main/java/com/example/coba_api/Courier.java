package com.example.coba_api;

public class Courier {
    private String courier_code;
    private String courier_name;
    private int price;
    private int weight;
    private String estimation;

    public String getCourierCode() { return courier_code; }
    public String getCourierName() { return courier_name; }
    public int getPrice() { return price; }
    public int getWeight() { return weight; }
    public String getEstimation() { return estimation; }

    @Override
    public String toString() {
        return courier_name + " - Rp " + price + " (" + (estimation != null ? estimation : "N/A") + ")";
    }
}
