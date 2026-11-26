package com.example.tsundere;

import android.content.Context;
import android.content.SharedPreferences;

public enum CharacterStyle {
    TSUNDERE("tsundere", "Цундере", "#FF5C8D", "♡"),
    YANDERE("yandere", "Яндере", "#E5396B", "♡"),
    FEMBOY("femboy", "Миленький мальчик-фембой", "#C06CDF", "♡"),
    CATGIRL("catgirl", "Кошкодевочка", "#FF8A5B", "♡"),
    MOMMY("mommy", "Взрослая мамочка", "#9B5DE5", "♡");

    private static final String PREFS_NAME = "tsundere_prefs";
    private static final String KEY_STYLE = "selected_style";

    private final String id;
    private final String displayName;
    private final String accentHex;
    private final String badge;

    CharacterStyle(String id, String displayName, String accentHex, String badge) {
        this.id = id;
        this.displayName = displayName;
        this.accentHex = accentHex;
        this.badge = badge;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getAccentHex() {
        return accentHex;
    }

    public String getBadge() {
        return badge;
    }

    public static CharacterStyle fromId(String id) {
        if (id == null) return TSUNDERE;
        for (CharacterStyle style : values()) {
            if (style.id.equalsIgnoreCase(id)) {
                return style;
            }
        }
        return TSUNDERE;
    }

    public static CharacterStyle load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return fromId(prefs.getString(KEY_STYLE, TSUNDERE.id));
    }

    public static void save(Context context, CharacterStyle style) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_STYLE, style.id).apply();
    }
}
