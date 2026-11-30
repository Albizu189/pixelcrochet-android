package com.sofia.pixelcrochet;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

final class Store extends SQLiteOpenHelper {
    private final Context context;

    Store(Context context) {
        super(context, "pixelcrochet.db", null, 1);
        this.context = context.getApplicationContext();
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE drafts (id TEXT PRIMARY KEY, name TEXT, updated_at TEXT, data TEXT NOT NULL)");
        db.execSQL("CREATE TABLE projects (id TEXT PRIMARY KEY, name TEXT, updated_at TEXT, data TEXT NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    synchronized void saveDraft(Models.Draft draft) {
        try {
            draft.updatedAt = Models.now();
            ContentValues values = new ContentValues();
            values.put("id", draft.id); values.put("name", draft.name); values.put("updated_at", draft.updatedAt);
            values.put("data", draft.json().toString());
            getWritableDatabase().insertWithOnConflict("drafts", null, values, SQLiteDatabase.CONFLICT_REPLACE);
        } catch (JSONException error) { throw new IllegalStateException(error); }
    }

    synchronized void saveProject(Models.Project project) {
        try {
            project.draft.updatedAt = Models.now();
            ContentValues values = new ContentValues();
            values.put("id", project.draft.id); values.put("name", project.draft.name);
            values.put("updated_at", project.draft.updatedAt); values.put("data", project.json().toString());
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                db.insertWithOnConflict("projects", null, values, SQLiteDatabase.CONFLICT_REPLACE);
                db.delete("drafts", "id=?", new String[]{project.draft.id});
                db.setTransactionSuccessful();
            } finally { db.endTransaction(); }
        } catch (JSONException error) { throw new IllegalStateException(error); }
    }

    synchronized Models.Draft draft(String id) {
        String data = data("drafts", id);
        if (data == null) return null;
        try { return new Models.Draft(new org.json.JSONObject(data)); }
        catch (JSONException error) { throw new IllegalStateException(error); }
    }

    synchronized Models.Project project(String id) {
        String data = data("projects", id);
        if (data == null) return null;
        try { return new Models.Project(new org.json.JSONObject(data)); }
        catch (JSONException error) { throw new IllegalStateException(error); }
    }

    private String data(String table, String id) {
        try (Cursor cursor = getReadableDatabase().query(table, new String[]{"data"}, "id=?", new String[]{id}, null, null, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    synchronized List<Models.Draft> drafts() {
        List<Models.Draft> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query("drafts", new String[]{"data"}, null, null, null, null, "updated_at DESC")) {
            while (cursor.moveToNext()) result.add(new Models.Draft(new org.json.JSONObject(cursor.getString(0))));
        } catch (JSONException error) { throw new IllegalStateException(error); }
        return result;
    }

    synchronized List<Models.Project> projects() {
        List<Models.Project> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query("projects", new String[]{"data"}, null, null, null, null, "name COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) result.add(new Models.Project(new org.json.JSONObject(cursor.getString(0))));
        } catch (JSONException error) { throw new IllegalStateException(error); }
        return result;
    }

    synchronized void deleteDraft(String id) {
        getWritableDatabase().delete("drafts", "id=?", new String[]{id});
        if (project(id) == null) deleteOwnedFiles(id);
    }

    synchronized void deleteProject(String id) {
        getWritableDatabase().delete("projects", "id=?", new String[]{id});
        deleteOwnedFiles(id);
    }

    File imageDirectory(String id) {
        File directory = new File(context.getFilesDir(), "images/" + id);
        if (!directory.exists()) directory.mkdirs();
        return directory;
    }
    File workDirectory(String id) {
        File directory = new File(context.getFilesDir(), "work/" + id);
        if (!directory.exists()) directory.mkdirs();
        return directory;
    }

    Models.Draft editableCopy(Models.Project project) throws JSONException, IOException {
        Models.Draft copy = project.draft.copy();
        copy.id = Models.newId(); copy.name = project.draft.name + " · copia"; copy.createdAt = Models.now(); copy.updatedAt = copy.createdAt;
        copy.step = 3; copy.palette.clear(); copy.capacities.clear();
        copy.patternPath = copyFile(project.draft.patternPath, new File(imageDirectory(copy.id), "pattern.jpg"));
        copy.yarnPath = copyFile(project.draft.yarnPath, new File(imageDirectory(copy.id), "yarn.jpg"));
        saveDraft(copy);
        return copy;
    }

    private String copyFile(String source, File destination) throws IOException {
        if (source == null || source.isEmpty()) return "";
        try (InputStream input = new FileInputStream(source); OutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[8192]; int count;
            while ((count = input.read(buffer)) >= 0) output.write(buffer, 0, count);
        }
        return destination.getAbsolutePath();
    }

    private void deleteOwnedFiles(String id) {
        deleteRecursive(new File(context.getFilesDir(), "images/" + id));
        deleteRecursive(new File(context.getFilesDir(), "work/" + id));
    }
    private void deleteRecursive(File file) {
        if (!file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteRecursive(child);
        file.delete();
    }
}
