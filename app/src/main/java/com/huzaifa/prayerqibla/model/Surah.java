package com.huzaifa.prayerqibla.model;

public class Surah {
    private long id;
    private int number;
    private String nameEnglish;
    private String nameArabic;
    private int totalVerses;
    private String type;
    private boolean isCompleted;

    public Surah() {
    }

    public Surah(long id, int number, String nameEnglish, String nameArabic, int totalVerses, String type, boolean isCompleted) {
        this.id = id;
        this.number = number;
        this.nameEnglish = nameEnglish;
        this.nameArabic = nameArabic;
        this.totalVerses = totalVerses;
        this.type = type;
        this.isCompleted = isCompleted;
    }

    public Surah(int number, String nameEnglish, String nameArabic, int totalVerses, String type, boolean isCompleted) {
        this.number = number;
        this.nameEnglish = nameEnglish;
        this.nameArabic = nameArabic;
        this.totalVerses = totalVerses;
        this.type = type;
        this.isCompleted = isCompleted;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getNameEnglish() {
        return nameEnglish;
    }

    public void setNameEnglish(String nameEnglish) {
        this.nameEnglish = nameEnglish;
    }

    public String getNameArabic() {
        return nameArabic;
    }

    public void setNameArabic(String nameArabic) {
        this.nameArabic = nameArabic;
    }

    public int getTotalVerses() {
        return totalVerses;
    }

    public void setTotalVerses(int totalVerses) {
        this.totalVerses = totalVerses;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}