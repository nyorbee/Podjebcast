package de.danoeh.antennapod.storage.importexport;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Podjebcast: stores all settings (SharedPreferences) inside the exported database file and restores them
 * when that file is imported. The extra table is ignored by AntennaPod itself.
 */
public class SettingsBackup {
    private static final String TAG = "SettingsBackup";
    static final String TABLE = "PodjebcastSettings";
    private static final String COL_FILE = "prefs_file";
    private static final String COL_KEY = "pref_key";
    private static final String COL_TYPE = "pref_type";
    private static final String COL_VALUE = "pref_value";

    /** Device specific or secret: not backed up (log in to the sync server again after restoring). */
    private static final List<String> EXCLUDED_FILES = Arrays.asList(
            "gpodder.net",              // sync login and password
            "synchronization",          // sync state of this device
            "PlayerWidgetPrefs",        // ids of the widgets on this home screen
            "_has_set_default_values");

    private SettingsBackup() {
    }

    /**
     * Writes all settings into the (temporary copy of the) database.
     */
    public static void writeTo(SQLiteDatabase db, Context context) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        db.execSQL("CREATE TABLE " + TABLE + " (" + COL_FILE + " TEXT NOT NULL, " + COL_KEY + " TEXT NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, " + COL_VALUE + " TEXT)");
        int count = 0;
        db.beginTransaction();
        try {
            for (String name : getPreferenceFileNames(context)) {
                SharedPreferences prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE);
                for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
                    Object value = entry.getValue();
                    String type;
                    String text;
                    if (value instanceof Boolean) {
                        type = "boolean";
                        text = value.toString();
                    } else if (value instanceof Integer) {
                        type = "int";
                        text = value.toString();
                    } else if (value instanceof Long) {
                        type = "long";
                        text = value.toString();
                    } else if (value instanceof Float) {
                        type = "float";
                        text = value.toString();
                    } else if (value instanceof String) {
                        type = "string";
                        text = (String) value;
                    } else if (value instanceof Set) {
                        type = "stringset";
                        JSONArray array = new JSONArray();
                        for (Object o : (Set<?>) value) {
                            array.put(String.valueOf(o));
                        }
                        text = array.toString();
                    } else {
                        continue;
                    }
                    ContentValues values = new ContentValues();
                    values.put(COL_FILE, name);
                    values.put(COL_KEY, entry.getKey());
                    values.put(COL_TYPE, type);
                    values.put(COL_VALUE, text);
                    db.insert(TABLE, null, values);
                    count++;
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        Log.d(TAG, "Backed up " + count + " settings");
    }

    /**
     * Restores the settings stored in the database (if there are any) and removes the table from it.
     *
     * @return number of restored settings, -1 if the backup has no settings (e.g. made by AntennaPod)
     */
    public static int restoreFrom(SQLiteDatabase db, Context context) {
        if (!hasTable(db)) {
            return -1;
        }
        Map<String, SharedPreferences.Editor> editors = new HashMap<>();
        int count = 0;
        try (Cursor cursor = db.query(TABLE, new String[]{COL_FILE, COL_KEY, COL_TYPE, COL_VALUE},
                null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                String file = cursor.getString(0);
                String key = cursor.getString(1);
                String type = cursor.getString(2);
                String value = cursor.getString(3);
                if (file == null || key == null || type == null || EXCLUDED_FILES.contains(file)) {
                    continue;
                }
                SharedPreferences.Editor editor = editors.get(file);
                if (editor == null) {
                    editor = context.getSharedPreferences(file, Context.MODE_PRIVATE).edit().clear();
                    editors.put(file, editor);
                }
                try {
                    switch (type) {
                        case "boolean":
                            editor.putBoolean(key, Boolean.parseBoolean(value));
                            break;
                        case "int":
                            editor.putInt(key, Integer.parseInt(value));
                            break;
                        case "long":
                            editor.putLong(key, Long.parseLong(value));
                            break;
                        case "float":
                            editor.putFloat(key, Float.parseFloat(value));
                            break;
                        case "string":
                            editor.putString(key, value);
                            break;
                        case "stringset":
                            Set<String> set = new HashSet<>();
                            JSONArray array = new JSONArray(value);
                            for (int i = 0; i < array.length(); i++) {
                                set.add(array.getString(i));
                            }
                            editor.putStringSet(key, set);
                            break;
                        default:
                            continue;
                    }
                    count++;
                } catch (NumberFormatException | JSONException e) {
                    Log.w(TAG, "Skipping setting " + file + "/" + key, e);
                }
            }
        }
        for (SharedPreferences.Editor editor : editors.values()) {
            editor.commit();
        }
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        Log.d(TAG, "Restored " + count + " settings");
        return count;
    }

    private static boolean hasTable(SQLiteDatabase db) {
        try (Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{TABLE})) {
            return cursor.moveToFirst();
        }
    }

    private static Set<String> getPreferenceFileNames(Context context) {
        Set<String> names = new HashSet<>();
        names.add(context.getPackageName() + "_preferences"); // main settings, even if not written yet
        File dir = new File(context.getApplicationInfo().dataDir, "shared_prefs");
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                String fileName = file.getName();
                if (!fileName.endsWith(".xml")) {
                    continue;
                }
                String name = fileName.substring(0, fileName.length() - 4);
                if (EXCLUDED_FILES.contains(name) || name.startsWith("androidx.") || name.startsWith("com.google.")
                        || name.startsWith("WorkManager") || name.startsWith("multidex")) {
                    continue;
                }
                names.add(name);
            }
        }
        return names;
    }
}
