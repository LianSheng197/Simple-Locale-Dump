package com.example.localedump;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.view.View;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.widget.Toast;

import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 先產生要顯示的文字
        String dumpText = buildLocaleDump();

        // 根 layout：垂直 LinearLayout
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        // 文字區域
        TextView tv = new TextView(this);
        tv.setTextSize(12f);
        tv.setTypeface(android.graphics.Typeface.MONOSPACE);
        tv.setMovementMethod(new ScrollingMovementMethod());
        tv.setTextIsSelectable(true);   // 允許長按選取
        tv.setText(dumpText);

        LinearLayout.LayoutParams tvParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f);  // 讓 TextView 吃掉大部分空間
        root.addView(tv, tvParams);

        // 「複製全部」按鈕
        Button copyBtn = new Button(this);
        copyBtn.setText("複製全部");
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClipboardManager cm =
                        (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("LocaleDump", tv.getText());
                    cm.setPrimaryClip(clip);
                    Toast.makeText(MainActivity.this,
                            "已複製到剪貼簿",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        LinearLayout.LayoutParams btnParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        root.addView(copyBtn, btnParams);

        setContentView(root);
    }

    private String buildLocaleDump() {
        StringBuilder sb = new StringBuilder();

        sb.append("Android Locale Dump\n");
        sb.append("====================================\n");

        // 系統版本資訊
        sb.append("\n[System]\n");
        sb.append("SDK: ").append(Build.VERSION.SDK_INT).append("\n");
        sb.append("RELEASE: ").append(Build.VERSION.RELEASE).append("\n");
        sb.append("DEVICE: ").append(Build.DEVICE).append("\n");
        sb.append("MODEL: ").append(Build.MODEL).append("\n");
        sb.append("MANUFACTURER: ").append(Build.MANUFACTURER).append("\n");

        // Java Locale
        Locale defaultLocale = Locale.getDefault();
        sb.append("\n[Java Locale.getDefault()]\n");
        sb.append("Locale: ").append(defaultLocale).append("\n");
        sb.append("LanguageTag: ").append(defaultLocale.toLanguageTag()).append("\n");
        sb.append("DisplayName: ").append(defaultLocale.getDisplayName(defaultLocale)).append("\n");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            android.os.LocaleList localeList = android.os.LocaleList.getDefault();
            sb.append("\n[LocaleList.getDefault()]\n");
            for (int i = 0; i < localeList.size(); i++) {
                Locale loc = localeList.get(i);
                sb.append("[").append(i).append("] ")
                        .append(loc).append(" (").append(loc.toLanguageTag()).append(")\n");
            }
        }

        // Java DateFormat
        Date now = new Date();
        sb.append("\n[Java DateFormat with Locale.getDefault()]\n");
        sb.append("Now (Date.toString): ").append(now).append("\n");
        sb.append("SHORT:  ")
                .append(DateFormat.getDateInstance(DateFormat.SHORT, defaultLocale).format(now))
                .append("\n");
        sb.append("MEDIUM: ")
                .append(DateFormat.getDateInstance(DateFormat.MEDIUM, defaultLocale).format(now))
                .append("\n");
        sb.append("LONG:   ")
                .append(DateFormat.getDateInstance(DateFormat.LONG, defaultLocale).format(now))
                .append("\n");
        sb.append("FULL:   ")
                .append(DateFormat.getDateInstance(DateFormat.FULL, defaultLocale).format(now))
                .append("\n");

        // Java NumberFormat
        double sampleNumber = 12345.67;
        double samplePercent = 0.56;
        double sampleCurrency = 1234.56;

        NumberFormat numberFmt = NumberFormat.getNumberInstance(defaultLocale);
        NumberFormat percentFmt = NumberFormat.getPercentInstance(defaultLocale);
        NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(defaultLocale);

        sb.append("\n[Java NumberFormat with Locale.getDefault()]\n");
        sb.append("Number sample: ").append(sampleNumber)
                .append(" -> ").append(numberFmt.format(sampleNumber)).append("\n");
        sb.append("Percent sample: ").append(samplePercent)
                .append(" -> ").append(percentFmt.format(samplePercent)).append("\n");
        sb.append("Currency sample: ").append(sampleCurrency)
                .append(" -> ").append(currencyFmt.format(sampleCurrency)).append("\n");

        sb.append("\n[Note]\n");
        sb.append("上述 DateFormat 和 NumberFormat 的輸出值，為目前系統 locale 在 Java 層實際使用的日期與數字格式。");

        return sb.toString();
    }
}
