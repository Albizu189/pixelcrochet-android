package com.sofia.pixelcrochet;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;

final class Models {
    private Models() {}

    static String now() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date());
    }

    static String newId() {
        return UUID.randomUUID().toString();
    }

    static final class YarnColor {
        int[] rgb = new int[3];
        String hex = "#000000";

        YarnColor() {}
        YarnColor(JSONObject json) throws JSONException {
            JSONArray values = json.getJSONArray("rgb");
            for (int i = 0; i < 3; i++) rgb[i] = values.getInt(i);
            hex = json.getString("hex");
        }
        JSONObject json() throws JSONException {
            return new JSONObject().put("rgb", new JSONArray(rgb)).put("hex", hex);
        }
    }

    static final class Roi {
        int x = 20, y = 15, w = 360, h = 270;
        Roi() {}
        Roi(JSONObject json) {
            x = json.optInt("x", 20); y = json.optInt("y", 15);
            w = json.optInt("w", 360); h = json.optInt("h", 270);
        }
        JSONObject json() throws JSONException {
            return new JSONObject().put("x", x).put("y", y).put("w", w).put("h", h);
        }
        void clamp() {
            w = Math.max(20, Math.min(400 - x, w));
            h = Math.max(20, Math.min(300 - y, h));
            x = Math.max(0, Math.min(400 - w, x));
            y = Math.max(0, Math.min(300 - h, y));
        }
    }

    static final class Draft {
        String id = newId();
        String name = "";
        String createdAt = now();
        String updatedAt = now();
        int step = 1;
        String patternPath = "";
        String yarnPath = "";
        Roi roi = new Roi();
        int colorCount = 3;
        List<YarnColor> palette = new ArrayList<>();
        List<Integer> capacities = new ArrayList<>();
        int width = 32, height = 32;
        String technique = "tapestry";
        int hookIndex = 3;

        Draft() {}

        Draft(JSONObject json) throws JSONException {
            id = json.getString("id"); name = json.optString("name");
            createdAt = json.optString("createdAt", now()); updatedAt = json.optString("updatedAt", createdAt);
            step = json.optInt("step", 1); patternPath = json.optString("patternPath"); yarnPath = json.optString("yarnPath");
            roi = new Roi(json.optJSONObject("roi") == null ? new JSONObject() : json.optJSONObject("roi"));
            colorCount = json.optInt("colorCount", 3); width = json.optInt("width", 32); height = json.optInt("height", 32);
            technique = json.optString("technique", "tapestry"); hookIndex = json.optInt("hookIndex", 3);
            JSONArray colors = json.optJSONArray("palette");
            if (colors != null) for (int i = 0; i < colors.length(); i++) palette.add(new YarnColor(colors.getJSONObject(i)));
            JSONArray limits = json.optJSONArray("capacities");
            if (limits != null) for (int i = 0; i < limits.length(); i++) capacities.add(limits.isNull(i) ? null : limits.getInt(i));
        }

        JSONObject json() throws JSONException {
            JSONObject json = new JSONObject();
            json.put("id", id).put("name", name).put("createdAt", createdAt).put("updatedAt", updatedAt);
            json.put("step", step).put("patternPath", patternPath).put("yarnPath", yarnPath).put("roi", roi.json());
            json.put("colorCount", colorCount).put("width", width).put("height", height);
            json.put("technique", technique).put("hookIndex", hookIndex);
            JSONArray colors = new JSONArray();
            for (YarnColor color : palette) colors.put(color.json());
            json.put("palette", colors);
            JSONArray limits = new JSONArray();
            for (Integer capacity : capacities) limits.put(capacity == null ? JSONObject.NULL : capacity);
            json.put("capacities", limits);
            return json;
        }

        Draft copy() throws JSONException { return new Draft(json()); }

        JSONObject engineParams(String workDir) throws JSONException {
            JSONObject params = json();
            params.put("workDir", workDir);
            return params;
        }
    }

    static final class Project {
        Draft draft;
        String resultJson;
        int currentStep = 0;
        int completedThrough = -1;
        String lastCompletedAt = "";
        String notes = "";

        Project(Draft draft, String resultJson) {
            this.draft = draft;
            this.resultJson = resultJson;
        }

        Project(JSONObject json) throws JSONException {
            draft = new Draft(json.getJSONObject("draft"));
            resultJson = json.getString("result");
            currentStep = json.optInt("currentStep", 0);
            completedThrough = json.optInt("completedThrough", -1);
            lastCompletedAt = json.optString("lastCompletedAt");
            notes = json.optString("notes");
        }

        JSONObject json() throws JSONException {
            return new JSONObject().put("draft", draft.json()).put("result", resultJson)
                    .put("currentStep", currentStep).put("completedThrough", completedThrough)
                    .put("lastCompletedAt", lastCompletedAt).put("notes", notes);
        }

        JSONObject result() throws JSONException { return new JSONObject(resultJson); }
    }
}
