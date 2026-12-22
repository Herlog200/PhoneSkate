package com.phoneskate;

import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.WebView;

public class MainActivity extends Activity implements SensorEventListener {
    private WebView web;
    private SensorManager sm;
    private final float[] acc = new float[3];

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override protected void onResume() {
        super.onResume();
                android.widget.Toast.makeText(this, "v2 | giroscopio: "
            + (sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null ? "SI" : "NO"),
            android.widget.Toast.LENGTH_LONG).show();
        for (int type : new int[]{Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE}) {
            Sensor s = sm.getDefaultSensor(type);
            if (s != null) sm.registerListener(this, s, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override protected void onPause() {
        super.onPause();
        sm.unregisterListener(this);
    }

    @Override public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(e.values, 0, acc, 0, 3);
            return;
        }
        String js = "if(typeof on!=='undefined'&&on)mover({timeStamp:" + (e.timestamp / 1000000L)
            + ",rotationRate:{alpha:" + Math.toDegrees(e.values[0])
            + ",beta:" + Math.toDegrees(e.values[1])
            + ",gamma:" + Math.toDegrees(e.values[2])
            + "},accelerationIncludingGravity:{x:" + acc[0] + ",y:" + acc[1] + ",z:" + acc[2] + "}})";
        web.evaluateJavascript(js, null);
    }

    @Override public void onAccuracyChanged(Sensor s, int accuracy) {}
}
