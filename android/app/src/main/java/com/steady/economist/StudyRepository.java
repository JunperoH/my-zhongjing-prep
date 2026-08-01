package com.steady.economist;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Stores every user-created value in the app's private SharedPreferences file. */
public final class StudyRepository {
    private static final String PREFS = "steady_study_local_data";
    private static final String KEY_CHECKS = "task_checks";
    private static final String KEY_LOGS = "study_logs";
    private static final String KEY_NOTES = "wrong_notes";
    private static final String KEY_EXAM_DATE = "exam_date";
    private static final String KEY_PLAN_START = "plan_start";

    private final SharedPreferences preferences;

    public StudyRepository(Context context) {
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isTaskChecked(String id) {
        return readObject(KEY_CHECKS).optBoolean(id, false);
    }

    public void setTaskChecked(String id, boolean checked) {
        JSONObject object = readObject(KEY_CHECKS);
        try {
            object.put(id, checked);
            preferences.edit().putString(KEY_CHECKS, object.toString()).apply();
        } catch (JSONException ignored) {
            // A single malformed task id must not affect other local records.
        }
    }

    public LocalDate getExamDate() {
        String value = preferences.getString(KEY_EXAM_DATE, "2026-11-15");
        try {
            return LocalDate.parse(value);
        } catch (Exception ignored) {
            return LocalDate.of(2026, 11, 15);
        }
    }

    public void setExamDate(LocalDate date) {
        preferences.edit().putString(KEY_EXAM_DATE, date.toString()).apply();
    }

    public LocalDate getPlanStart() {
        String value = preferences.getString(KEY_PLAN_START, null);
        if (value != null) {
            try {
                return LocalDate.parse(value);
            } catch (Exception ignored) {
            }
        }
        LocalDate today = LocalDate.now();
        LocalDate start = today.isBefore(StudyData.STUDY_START) ? StudyData.STUDY_START : today;
        preferences.edit().putString(KEY_PLAN_START, start.toString()).apply();
        return start;
    }

    public static final class LogEntry {
        public final long id;
        public final String date;
        public final String subject;
        public final int minutes;
        public final int questions;
        public final int accuracy;

        LogEntry(long id, String date, String subject, int minutes, int questions, int accuracy) {
            this.id = id;
            this.date = date;
            this.subject = subject;
            this.minutes = minutes;
            this.questions = questions;
            this.accuracy = accuracy;
        }
    }

    public List<LogEntry> getLogs() {
        List<LogEntry> result = new ArrayList<>();
        JSONArray array = readArray(KEY_LOGS);
        for (int index = 0; index < array.length(); index++) {
            JSONObject item = array.optJSONObject(index);
            if (item == null) continue;
            result.add(new LogEntry(
                item.optLong("id"),
                item.optString("date"),
                item.optString("subject", StudyData.BASIS),
                item.optInt("minutes"),
                item.optInt("questions"),
                item.optInt("accuracy")
            ));
        }
        return result;
    }

    public void addLog(String subject, int minutes, int questions, int accuracy) {
        JSONArray old = readArray(KEY_LOGS);
        JSONArray updated = new JSONArray();
        JSONObject item = new JSONObject();
        try {
            item.put("id", System.currentTimeMillis());
            item.put("date", LocalDate.now().toString());
            item.put("subject", subject);
            item.put("minutes", minutes);
            item.put("questions", questions);
            item.put("accuracy", accuracy);
            updated.put(item);
            for (int index = 0; index < old.length(); index++) updated.put(old.opt(index));
            preferences.edit().putString(KEY_LOGS, updated.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    public void deleteLog(long id) {
        JSONArray old = readArray(KEY_LOGS);
        JSONArray updated = new JSONArray();
        for (int index = 0; index < old.length(); index++) {
            JSONObject item = old.optJSONObject(index);
            if (item != null && item.optLong("id") != id) updated.put(item);
        }
        preferences.edit().putString(KEY_LOGS, updated.toString()).apply();
    }

    public int totalMinutes(String subject) {
        int total = 0;
        for (LogEntry entry : getLogs()) {
            if (subject == null || subject.equals(entry.subject)) total += entry.minutes;
        }
        return total;
    }

    public int totalQuestions() {
        int total = 0;
        for (LogEntry entry : getLogs()) total += entry.questions;
        return total;
    }

    public static final class WrongNote {
        public final long id;
        public final String subject;
        public final String text;
        public final boolean reviewed;

        WrongNote(long id, String subject, String text, boolean reviewed) {
            this.id = id;
            this.subject = subject;
            this.text = text;
            this.reviewed = reviewed;
        }
    }

    public List<WrongNote> getNotes() {
        List<WrongNote> result = new ArrayList<>();
        JSONArray array = readArray(KEY_NOTES);
        for (int index = 0; index < array.length(); index++) {
            JSONObject item = array.optJSONObject(index);
            if (item == null) continue;
            result.add(new WrongNote(
                item.optLong("id"),
                item.optString("subject", StudyData.BASIS),
                item.optString("text"),
                item.optBoolean("reviewed", false)
            ));
        }
        return result;
    }

    public void addNote(String subject, String text) {
        JSONArray old = readArray(KEY_NOTES);
        JSONArray updated = new JSONArray();
        JSONObject item = new JSONObject();
        try {
            item.put("id", System.currentTimeMillis());
            item.put("subject", subject);
            item.put("text", text);
            item.put("reviewed", false);
            updated.put(item);
            for (int index = 0; index < old.length(); index++) updated.put(old.opt(index));
            preferences.edit().putString(KEY_NOTES, updated.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    public void setNoteReviewed(long id, boolean reviewed) {
        JSONArray array = readArray(KEY_NOTES);
        for (int index = 0; index < array.length(); index++) {
            JSONObject item = array.optJSONObject(index);
            if (item != null && item.optLong("id") == id) {
                try {
                    item.put("reviewed", reviewed);
                } catch (JSONException ignored) {
                }
            }
        }
        preferences.edit().putString(KEY_NOTES, array.toString()).apply();
    }

    public void deleteNote(long id) {
        JSONArray old = readArray(KEY_NOTES);
        JSONArray updated = new JSONArray();
        for (int index = 0; index < old.length(); index++) {
            JSONObject item = old.optJSONObject(index);
            if (item != null && item.optLong("id") != id) updated.put(item);
        }
        preferences.edit().putString(KEY_NOTES, updated.toString()).apply();
    }

    private JSONObject readObject(String key) {
        try {
            return new JSONObject(preferences.getString(key, "{}"));
        } catch (Exception ignored) {
            return new JSONObject();
        }
    }

    private JSONArray readArray(String key) {
        try {
            return new JSONArray(preferences.getString(key, "[]"));
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }
}
