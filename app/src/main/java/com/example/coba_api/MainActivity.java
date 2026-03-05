package com.example.coba_api;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    EditText etSearchAsal, etSearchTujuan;
    Spinner spAsal, spTujuan, spBerat, spCourier;
    Button btnCek;
    TextView tvHasil;
    ProgressBar progressBar;
    MaterialCardView cardHasil;

    String API_KEY = "M8EdNcEN65uI90JI7icmalYmM6tUnN85i0P8U4G4aSNBW2Mow6";
    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi View
        etSearchAsal = findViewById(R.id.etSearchAsal);
        etSearchTujuan = findViewById(R.id.etSearchTujuan);
        spAsal = findViewById(R.id.spAsal);
        spTujuan = findViewById(R.id.spTujuan);
        spBerat = findViewById(R.id.spBerat);
        spCourier = findViewById(R.id.spCourier);
        btnCek = findViewById(R.id.btnCek);
        tvHasil = findViewById(R.id.tvHasil);
        progressBar = findViewById(R.id.progressBar);
        cardHasil = findViewById(R.id.cardHasil);

        // Setup Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://use.api.co.id/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        setupBeratSpinner();
        setupCourierSpinner();

        // Event Search Asal
        etSearchAsal.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || 
                actionId == EditorInfo.IME_ACTION_DONE || 
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                searchVillage(etSearchAsal.getText().toString(), spAsal);
                return true;
            }
            return false;
        });

        // Event Search Tujuan
        etSearchTujuan.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || 
                actionId == EditorInfo.IME_ACTION_DONE || 
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                searchVillage(etSearchTujuan.getText().toString(), spTujuan);
                return true;
            }
            return false;
        });

        btnCek.setOnClickListener(v -> cekOngkir());
    }

    private void setupBeratSpinner() {
        List<String> beratList = new ArrayList<>();
        for (int i = 1; i <= 10; i++) beratList.add(i + " kg");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, beratList);
        spBerat.setAdapter(adapter);
    }

    private void setupCourierSpinner() {
        String[] couriers = {"JNE", "SiCepat", "JT", "anteraja", "Ninja", "lion", "SAP", "iDexpress"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, couriers);
        spCourier.setAdapter(adapter);
    }

    private void searchVillage(String keyword, Spinner targetSpinner) {
        if (keyword.isEmpty()) return;

        progressBar.setVisibility(View.VISIBLE);
        cardHasil.setVisibility(View.GONE);

        apiService.searchVillage(API_KEY, keyword).enqueue(new Callback<VillageResponse>() {
            @Override
            public void onResponse(Call<VillageResponse> call, Response<VillageResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Village> list = response.body().getData();
                    if (list != null && !list.isEmpty()) {
                        ArrayAdapter<Village> adapter = new ArrayAdapter<>(MainActivity.this,
                                android.R.layout.simple_spinner_dropdown_item, list);
                        targetSpinner.setAdapter(adapter);
                        Toast.makeText(MainActivity.this, "Ditemukan " + list.size() + " daerah.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Daerah tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Error Server: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<VillageResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Koneksi Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cekOngkir() {
        Village asal = (Village) spAsal.getSelectedItem();
        Village tujuan = (Village) spTujuan.getSelectedItem();

        if (asal == null || tujuan == null) {
            Toast.makeText(this, "Pilih daerah asal & tujuan dulu bro!", Toast.LENGTH_SHORT).show();
            return;
        }

        String originCode = asal.getCode();
        String destinationCode = tujuan.getCode();
        int berat = spBerat.getSelectedItemPosition() + 1;
        String selectedCourier = spCourier.getSelectedItem().toString();

        progressBar.setVisibility(View.VISIBLE);
        cardHasil.setVisibility(View.GONE);

        apiService.getShippingCost(API_KEY, originCode, destinationCode, berat, selectedCourier)
                .enqueue(new Callback<ShippingResponse>() {
                    @Override
                    public void onResponse(Call<ShippingResponse> call, Response<ShippingResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            List<Courier> results = response.body().getData().getCouriers();
                            if (results != null && !results.isEmpty()) {
                                StringBuilder sb = new StringBuilder();
                                sb.append("HASIL ESTIMASI ONGKIR:\n\n");
                                
                                boolean found = false;
                                for (Courier c : results) {
                                    // Filter berdasarkan kurir yang dipilih
                                    if (c.getCourierName().toLowerCase().contains(selectedCourier.toLowerCase())) {
                                        sb.append("📦 ").append(c.getCourierName()).append("\n")
                                          .append("💰 Harga: Rp ").append(c.getPrice()).append("\n")
                                          .append("⏱ Estimasi: ").append(c.getEstimation()).append("\n\n");
                                        found = true;
                                    }
                                }

                                if (!found) {
                                    // Jika tidak ada yang cocok, tampilkan semua sebagai cadangan
                                    sb.append("(Kurir spesifik tidak ditemukan, menampilkan semua layanan):\n\n");
                                    for (Courier c : results) {
                                        sb.append("📦 ").append(c.getCourierName()).append("\n")
                                          .append("💰 Harga: Rp ").append(c.getPrice()).append("\n")
                                          .append("⏱ Estimasi: ").append(c.getEstimation()).append("\n\n");
                                    }
                                }

                                tvHasil.setText(sb.toString());
                                cardHasil.setVisibility(View.VISIBLE);
                            } else {
                                Toast.makeText(MainActivity.this, "Kurir tidak tersedia.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Gagal ambil data ongkir.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ShippingResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
