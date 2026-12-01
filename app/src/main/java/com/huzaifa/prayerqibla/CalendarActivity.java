package com.huzaifa.prayerqibla;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private static final String[] HIJRI_MONTHS_ENG = {
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qa'dah", "Dhu al-Hijjah"
    };

    private static final String[] HIJRI_MONTHS_ARA = {
            "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        Toolbar toolbar = findViewById(R.id.toolbar_calendar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvHijriDateEng = findViewById(R.id.tv_hijri_date_eng);
        TextView tvHijriDateAra = findViewById(R.id.tv_hijri_date_ara);
        TextView tvGregorianDate = findViewById(R.id.tv_gregorian_date);

        updateRealtimeDates(tvHijriDateEng, tvHijriDateAra, tvGregorianDate);
    }

    private void updateRealtimeDates(TextView tvHijriEng, TextView tvHijriAra, TextView tvGregorian) {
        Calendar cal = Calendar.getInstance();

        // Real-time Gregorian Date
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.ENGLISH);
        String gregorianText = sdf.format(cal.getTime());
        tvGregorian.setText(gregorianText);

        // Convert Gregorian to Hijri
        int gYear = cal.get(Calendar.YEAR);
        int gMonth = cal.get(Calendar.MONTH) + 1;
        int gDay = cal.get(Calendar.DAY_OF_MONTH);

        int[] hijri = convertGregorianToHijri(gYear, gMonth, gDay);
        int hDay = hijri[0];
        int hMonthIndex = hijri[1] - 1;
        int hYear = hijri[2];

        if (hMonthIndex < 0) hMonthIndex = 0;
        if (hMonthIndex >= 12) hMonthIndex = 11;

        String monthEng = HIJRI_MONTHS_ENG[hMonthIndex];
        String monthAra = HIJRI_MONTHS_ARA[hMonthIndex];

        String hijriEng = hDay + " " + monthEng + " " + hYear + " AH";
        String hijriAra = convertToArabicDigits(hDay) + " " + monthAra + " " + convertToArabicDigits(hYear) + " هـ";

        tvHijriEng.setText(hijriEng);
        tvHijriAra.setText(hijriAra);
    }

    private int[] convertGregorianToHijri(int year, int month, int day) {
        int m = month;
        int y = year;
        if (m < 3) {
            y -= 1;
            m += 12;
        }
        int a = y / 100;
        int b = 2 - a + (a / 4);
        int jd = (int) (Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5);

        int l = jd - 1948440 + 10632;
        int n = (l - 1) / 10631;
        l = l - 10631 * n + 354;
        int j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238);
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29;
        int hMonth = (24 * l) / 709;
        int hDay = l - (709 * hMonth) / 24;
        int hYear = 30 * n + j - 30;

        return new int[]{hDay, hMonth, hYear};
    }

    private String convertToArabicDigits(int number) {
        char[] arabicChars = {'٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'};
        String numStr = String.valueOf(number);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < numStr.length(); i++) {
            char c = numStr.charAt(i);
            if (Character.isDigit(c)) {
                builder.append(arabicChars[c - '0']);
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }
}