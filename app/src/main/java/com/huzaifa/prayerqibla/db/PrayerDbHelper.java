package com.huzaifa.prayerqibla.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.huzaifa.prayerqibla.model.Dua;
import com.huzaifa.prayerqibla.model.Surah;

import java.util.ArrayList;
import java.util.List;

public class PrayerDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "prayer_qibla.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_DUAS = "duas";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_ARABIC = "arabic_text";
    public static final String COLUMN_TRANSLATION = "translation";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_BOOKMARKED = "is_bookmarked";

    public static final String TABLE_SURAHS = "quran_surahs";
    public static final String COLUMN_SURAH_NUM = "surah_number";
    public static final String COLUMN_NAME_ENG = "name_english";
    public static final String COLUMN_NAME_ARA = "name_arabic";
    public static final String COLUMN_VERSES = "total_verses";
    public static final String COLUMN_TYPE = "revelation_type";
    public static final String COLUMN_COMPLETED = "is_completed";

    private static PrayerDbHelper instance;

    public static synchronized PrayerDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new PrayerDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private PrayerDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_DUAS_TABLE = "CREATE TABLE " + TABLE_DUAS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT NOT NULL, " +
                COLUMN_ARABIC + " TEXT NOT NULL, " +
                COLUMN_TRANSLATION + " TEXT NOT NULL, " +
                COLUMN_CATEGORY + " TEXT NOT NULL, " +
                COLUMN_BOOKMARKED + " INTEGER DEFAULT 0);";

        String CREATE_SURAHS_TABLE = "CREATE TABLE " + TABLE_SURAHS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_SURAH_NUM + " INTEGER NOT NULL, " +
                COLUMN_NAME_ENG + " TEXT NOT NULL, " +
                COLUMN_NAME_ARA + " TEXT NOT NULL, " +
                COLUMN_VERSES + " INTEGER NOT NULL, " +
                COLUMN_TYPE + " TEXT NOT NULL, " +
                COLUMN_COMPLETED + " INTEGER DEFAULT 0);";

        db.execSQL(CREATE_DUAS_TABLE);
        db.execSQL(CREATE_SURAHS_TABLE);
        seedInitialData(db);
        seedSurahData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            String CREATE_SURAHS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SURAHS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_SURAH_NUM + " INTEGER NOT NULL, " +
                    COLUMN_NAME_ENG + " TEXT NOT NULL, " +
                    COLUMN_NAME_ARA + " TEXT NOT NULL, " +
                    COLUMN_VERSES + " INTEGER NOT NULL, " +
                    COLUMN_TYPE + " TEXT NOT NULL, " +
                    COLUMN_COMPLETED + " INTEGER DEFAULT 0);";
            db.execSQL(CREATE_SURAHS_TABLE);
            seedSurahData(db);
        }
    }

    private void seedInitialData(SQLiteDatabase db) {
        insertSeedDua(db, "Dua Before Sleeping", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", "In Your name O Allah, I die and I live.", "Morning & Evening", 1);
        insertSeedDua(db, "Dua Upon Waking Up", "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ", "Praise be to Allah who brought us to life after causing us to die.", "Morning & Evening", 1);
        insertSeedDua(db, "Dua Before Eating", "بِسْمِ اللهِ وَعَلَى بَرَكَةِ اللهِ", "In the name of Allah and with the blessings of Allah.", "General", 0);
        insertSeedDua(db, "Dua After Eating", "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ", "Praise be to Allah who fed us and gave us drink and made us Muslims.", "General", 0);
        insertSeedDua(db, "Dua Entering Masjid", "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ", "O Allah, open for me the doors of Your mercy.", "Prayer & Worship", 1);
        insertSeedDua(db, "Dua Leaving Masjid", "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ", "O Allah, I ask You from Your bounty.", "Prayer & Worship", 0);
        insertSeedDua(db, "Dua For Seeking Knowledge", "رَبِّ زِدْنِي عِلْمًا", "My Lord, increase me in knowledge.", "General", 1);
    }

    private void seedSurahData(SQLiteDatabase db) {
        insertSeedSurah(db, 1, "Al-Fatiha", "الفاتحة", 7, "Meccan", 1);
        insertSeedSurah(db, 2, "Al-Baqarah", "البقرة", 286, "Medinan", 0);
        insertSeedSurah(db, 3, "Ali 'Imran", "آل عمران", 200, "Medinan", 0);
        insertSeedSurah(db, 18, "Al-Kahf", "الكهف", 110, "Meccan", 1);
        insertSeedSurah(db, 36, "Ya-Sin", "يس", 83, "Meccan", 1);
        insertSeedSurah(db, 55, "Ar-Rahman", "الرحمن", 78, "Medinan", 1);
        insertSeedSurah(db, 56, "Al-Waqi'ah", "الواقعة", 96, "Meccan", 1);
        insertSeedSurah(db, 67, "Al-Mulk", "الملك", 30, "Meccan", 1);
        insertSeedSurah(db, 112, "Al-Ikhlas", "الإخلاص", 4, "Meccan", 1);
        insertSeedSurah(db, 113, "Al-Falaq", "الفلق", 5, "Meccan", 1);
        insertSeedSurah(db, 114, "An-Nas", "الناس", 6, "Meccan", 1);
    }

    private void insertSeedDua(SQLiteDatabase db, String title, String arabic, String translation, String category, int bookmarked) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_ARABIC, arabic);
        values.put(COLUMN_TRANSLATION, translation);
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_BOOKMARKED, bookmarked);
        db.insert(TABLE_DUAS, null, values);
    }

    private void insertSeedSurah(SQLiteDatabase db, int num, String nameEng, String nameAra, int verses, String type, int completed) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SURAH_NUM, num);
        values.put(COLUMN_NAME_ENG, nameEng);
        values.put(COLUMN_NAME_ARA, nameAra);
        values.put(COLUMN_VERSES, verses);
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_COMPLETED, completed);
        db.insert(TABLE_SURAHS, null, values);
    }

    public List<Dua> getAllDuas() {
        return getDuasFromQuery("SELECT * FROM " + TABLE_DUAS + " ORDER BY " + COLUMN_ID + " ASC");
    }

    public List<Dua> getDuasByCategory(String category) {
        if ("All".equalsIgnoreCase(category)) {
            return getAllDuas();
        } else if ("Favorites".equalsIgnoreCase(category) || "Bookmarks".equalsIgnoreCase(category)) {
            return getBookmarkedDuas();
        }
        return getDuasFromQuery("SELECT * FROM " + TABLE_DUAS + " WHERE " + COLUMN_CATEGORY + "=? ORDER BY " + COLUMN_ID + " ASC", category);
    }

    public List<Dua> getBookmarkedDuas() {
        return getDuasFromQuery("SELECT * FROM " + TABLE_DUAS + " WHERE " + COLUMN_BOOKMARKED + "=1 ORDER BY " + COLUMN_ID + " ASC");
    }

    private List<Dua> getDuasFromQuery(String query, String... selectionArgs) {
        List<Dua> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                String arabic = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ARABIC));
                String translation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSLATION));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                boolean isBookmarked = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_BOOKMARKED)) == 1;

                list.add(new Dua(id, title, arabic, translation, category, isBookmarked));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Surah> getAllSurahs() {
        List<Surah> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_SURAHS + " ORDER BY " + COLUMN_SURAH_NUM + " ASC", null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                int num = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SURAH_NUM));
                String nameEng = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME_ENG));
                String nameAra = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME_ARA));
                int verses = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VERSES));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;

                list.add(new Surah(id, num, nameEng, nameAra, verses, type, isCompleted));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public long insertDua(Dua dua) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, dua.getTitle());
        values.put(COLUMN_ARABIC, dua.getArabicText());
        values.put(COLUMN_TRANSLATION, dua.getTranslation());
        values.put(COLUMN_CATEGORY, dua.getCategory());
        values.put(COLUMN_BOOKMARKED, dua.isBookmarked() ? 1 : 0);
        return db.insert(TABLE_DUAS, null, values);
    }

    public boolean updateBookmarkStatus(long id, boolean isBookmarked) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKMARKED, isBookmarked ? 1 : 0);
        int rows = db.update(TABLE_DUAS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean updateSurahCompletion(long id, boolean isCompleted) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMPLETED, isCompleted ? 1 : 0);
        int rows = db.update(TABLE_SURAHS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteDua(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_DUAS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }
}