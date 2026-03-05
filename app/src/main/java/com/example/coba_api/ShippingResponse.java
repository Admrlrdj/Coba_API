package com.example.coba_api;

import java.util.List;

public class ShippingResponse {
    private boolean is_success;
    private String message;
    private Data data;

    public boolean isSuccess() { return is_success; }
    public Data getData() { return data; }

    public static class Data {
        private List<Courier> couriers;
        public List<Courier> getCouriers() { return couriers; }
    }
}
