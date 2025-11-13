package com.example.androidassignments;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.util.Xml;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;

public class WeatherForecast extends AppCompatActivity {

    private static final String TAG = "WeatherForecast";
    private ProgressBar weatherProgressBar;
    private Spinner cityList;
    private String selectedCity = "ottawa";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weather_forecast);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        weatherProgressBar = findViewById(R.id.weatherProgressBar);
        weatherProgressBar.setVisibility(View.VISIBLE);
        cityList = findViewById(R.id.cityList);
        String[] cities = {
                "ottawa", "toronto", "vancouver", "montreal", "london", "calgary", "edmonton",
                "winnipeg", "victoria", "halifax", "windsor", "quebec", "saskatoon"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, cities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cityList.setAdapter(adapter);

        cityList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCity = cities[position];
                new ForecastQuery().execute();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private class ForecastQuery extends AsyncTask<String, Integer, String> {
        private String minTemp;
        private String maxTemp;
        private String currTemp;
        private Bitmap wBitmap;

        @Override
        protected String doInBackground(String... args) {
            String url_weather = "http://api.openweathermap.org/data/2.5/weather?q=" + selectedCity + ",ca&APPID=79cecf493cb6e52d25bb7b7050ff723c&mode=xml&units=metric";
            InputStream inputStream = null;

            try {
                URL url = new URL(url_weather);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(10000);
                conn.setConnectTimeout(15000);
                conn.setRequestMethod("GET");
                conn.setDoInput(true);
                conn.connect();

                inputStream = conn.getInputStream();

                XmlPullParser parser = Xml.newPullParser();
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
                parser.setInput(inputStream, null);
                parser.nextTag();

                int eventType = parser.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG && parser.getName() != null) {
                        if (parser.getName().equals("temperature")) {
                            currTemp = parser.getAttributeValue(null, "value");
                            publishProgress(25);
                            minTemp = parser.getAttributeValue(null, "min");
                            publishProgress(50);
                            maxTemp = parser.getAttributeValue(null, "max");
                            publishProgress(75);
                        } else if (parser.getName().equals("weather")) {
                            String iconName = parser.getAttributeValue(null, "icon");

                            if (iconName != null) {
                                String iconFileName = iconName + ".png";
                                Log.i(TAG, "Looking for icon file: " + iconFileName);

                                if (fileExistance(iconFileName)) {
                                    Log.i(TAG, "Image found locally: " + iconFileName);
                                    FileInputStream fis = null;

                                    try {
                                        fis = openFileInput(iconFileName);
                                    } catch (FileNotFoundException e) {
                                        e.printStackTrace();
                                    }
                                    wBitmap = BitmapFactory.decodeStream(fis);
                                } else {
                                    Log.i(TAG, "Image not found, downloading: " + iconFileName);
                                    String iconUrl = "http://openweathermap.org/img/w/" + iconName + ".png";

                                    wBitmap = downloadImage(iconUrl);

                                    if (wBitmap != null) {
                                        try {
                                            FileOutputStream outputStream = openFileOutput(iconFileName, Context.MODE_PRIVATE);
                                            wBitmap.compress(Bitmap.CompressFormat.PNG, 80, outputStream);
                                            outputStream.flush();
                                            outputStream.close();
                                            Log.i(TAG, "Image saved to files: " + iconFileName);
                                        } catch (IOException e) {
                                            Log.e(TAG, "Error saving image to files");
                                            e.printStackTrace();
                                        }
                                    }
                                }
                                publishProgress(100);
                            }
                        }
                    }
                    eventType = parser.next();
                }
                return "Ok";
            } catch (IOException e) {
                e.printStackTrace();
                return "IOException" + e.getMessage();
            } catch (XmlPullParserException e) {
                e.printStackTrace();
                return "XmlPullParserException" + e.getMessage();
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            weatherProgressBar.setVisibility(View.VISIBLE);
            weatherProgressBar.setProgress(values[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            TextView currentTemperature = findViewById(R.id.currentTemperature);
            TextView minTemperature = findViewById(R.id.minTemperature);
            TextView maxTemperature = findViewById(R.id.maxTemperature);
            ImageView weatherView = findViewById(R.id.weatherView);

            currentTemperature.setText("Current: " + currTemp + "°C");
            minTemperature.setText("Min: " + minTemp + "°C");
            maxTemperature.setText("Max: " + maxTemp + "°C");
            weatherView.setImageBitmap(wBitmap);

            weatherProgressBar.setVisibility(View.INVISIBLE);
        }
    }

    private Bitmap downloadImage(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoInput(true);
            conn.connect();
            InputStream input = conn.getInputStream();
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            input.close();
            return bitmap;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean fileExistance(String fname) {
        File file = getFileStreamPath(fname);
        return file.exists();
    }
}