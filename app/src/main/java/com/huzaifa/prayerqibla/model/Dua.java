package com.huzaifa.prayerqibla.model;

public class Dua {
    private long id;
    private String title;
    private String arabicText;
    private String translation;
    private String category;
    private boolean isBookmarked;

    public Dua() {
    }

    public Dua(long id, String title, String arabicText, String translation, String category, boolean isBookmarked) {
        this.id = id;
        this.title = title;
        this.arabicText = arabicText;
        this.translation = translation;
        this.category = category;
        this.isBookmarked = isBookmarked;
    }

    public Dua(String title, String arabicText, String translation, String category, boolean isBookmarked) {
        this.title = title;
        this.arabicText = arabicText;
        this.translation = translation;
        this.category = category;
        this.isBookmarked = isBookmarked;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArabicText() {
        return arabicText;
    }

    public void setArabicText(String arabicText) {
        this.arabicText = arabicText;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isBookmarked() {
        return isBookmarked;
    }

    public void setBookmarked(boolean bookmarked) {
        isBookmarked = bookmarked;
    }
}