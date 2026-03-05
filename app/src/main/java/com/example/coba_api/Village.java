package com.example.coba_api;

import androidx.annotation.NonNull;

public class Village {
    private String code;
    private String name;
    private String district;
    private String regency;

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDistrict() { return district; }
    public String getRegency() { return regency; }

    @NonNull
    @Override
    public String toString() {
        return name + ", " + district + " (" + regency + ")";
    }
}
