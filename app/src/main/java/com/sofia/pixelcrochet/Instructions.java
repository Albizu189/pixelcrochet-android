package com.sofia.pixelcrochet;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

final class Instructions {
    private Instructions() {}

    static List<String> steps(Models.Project project, String language) throws JSONException {
        JSONObject localized = project.result().getJSONObject("instructions").getJSONObject(language);
        boolean c2c = "c2c".equals(project.draft.technique);
        String source = localized.getString(c2c ? "c2c" : "rows");
        List<String> steps = new ArrayList<>();
        if (c2c) {
            for (String line : source.split("\\r?\\n")) {
                String clean = line.trim();
                if (clean.toLowerCase().startsWith("diagonal")) steps.add(clean);
            }
        } else {
            for (String group : source.trim().split("\\n\\s*\\n")) {
                String clean = group.trim().replaceAll("\\s*\\n\\s*", " ");
                if (!clean.isEmpty()) steps.add(clean);
            }
        }
        return steps;
    }
}
