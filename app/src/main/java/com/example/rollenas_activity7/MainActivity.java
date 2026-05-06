package com.example.rollenas_activity7;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    private static final String API_KEY = "bf1e5be4b8104b2990525502260605";

    private static final String BASE_URL = "https://api.weatherapi.com/v1/current.json";

    private EditText editTextCity;
    private Button buttonSearch;
    private TextView textViewCity, textViewDate, textViewTemp, textViewFeelsLike;
    private TextView textViewCondition, textViewHumidity, textViewWind, textViewUV;
    private ProgressBar progressBar;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        requestQueue = Volley.newRequestQueue(this);

        buttonSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = editTextCity.getText().toString().trim();
                if (city.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
                } else {
                    fetchWeather(city);
                }
            }
        });
    }

    private void initViews() {
        editTextCity = findViewById(R.id.editTextCity);
        buttonSearch = findViewById(R.id.buttonSearch);
        textViewCity = findViewById(R.id.textViewCity);
        textViewDate = findViewById(R.id.textViewDate);
        textViewTemp = findViewById(R.id.textViewTemp);
        textViewFeelsLike = findViewById(R.id.textViewFeelsLike);
        textViewCondition = findViewById(R.id.textViewCondition);
        textViewHumidity = findViewById(R.id.textViewHumidity);
        textViewWind = findViewById(R.id.textViewWind);
        textViewUV = findViewById(R.id.textViewUV);
        progressBar = findViewById(R.id.progressBar);
    }

    private void fetchWeather(String city) {
        progressBar.setVisibility(View.VISIBLE);

        String url = BASE_URL + "?key=" + API_KEY + "&q=" + city + "&aqi=no";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        progressBar.setVisibility(View.GONE);
                        parseWeatherData(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        progressBar.setVisibility(View.GONE);
                        // Provide more descriptive error feedback
                        String errorMessage = "Error fetching weather data.";
                        if (error.networkResponse != null && error.networkResponse.statusCode == 400) {
                            errorMessage = "City not found. Please try again.";
                        }
                        Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                }
        );
        requestQueue.add(request);
    }

    private void parseWeatherData(JSONObject response) {
        try {
            // Location data
            JSONObject location = response.getJSONObject("location");
            String cityName = location.getString("name");
            String country = location.getString("country");
            String localTime = location.getString("localtime");

            JSONObject current = response.getJSONObject("current");
            double tempC = current.getDouble("temp_c");
            double feelsLikeC = current.getDouble("feelslike_c");
            int humidity = current.getInt("humidity");
            double windKph = current.getDouble("wind_kph");
            double uv = current.getDouble("uv");

            JSONObject condition = current.getJSONObject("condition");
            String conditionText = condition.getString("text");

            textViewCity.setText(cityName + ", " + country);
            textViewDate.setText(localTime);
            textViewTemp.setText(String.format("%.0f°C", tempC));
            textViewFeelsLike.setText(String.format("Feels like: %.0f°C", feelsLikeC));
            textViewCondition.setText(conditionText);
            textViewHumidity.setText(humidity + "%");
            textViewWind.setText(String.format("%.0f km/h", windKph));
            textViewUV.setText(String.valueOf(uv));

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing weather data", Toast.LENGTH_SHORT).show();
        }
    }
}