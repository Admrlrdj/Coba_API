package com.example.coba_api;

import java.util.List;

public class VillageResponse {
    private boolean is_success;
    private List<Village> data;

    public boolean isSuccess() { return is_success; }
    public List<Village> getData() { return data; }
}
