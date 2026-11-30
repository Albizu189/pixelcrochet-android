package com.sofia.pixelcrochet;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_GALLERY = 20, REQUEST_CAMERA = 21, REQUEST_PERMISSION = 22;
    private final ArrayDeque<NavEntry> history = new ArrayDeque<>();
    private final List<EditText> capacityInputs = new ArrayList<>();
    private Store store;
    private Models.Draft draft;
    private Models.Project project;
    private String language = "es", route = "home", routeId = "";
    private String pendingImageKind = "", cameraPath = "";
    private Uri cameraUri;
    private LinearLayout content;
    private EditText colorInput, nameInput, widthInput, heightInput;
    private Spinner techniqueInput, hookInput;
    private int projectTab = 0;
    private boolean computing;
    private int engineToken = 0;
    private AlertDialog loadingDialog;

    private static final class NavEntry {
        final String route, id;
        NavEntry(String route, String id) { this.route = route; this.id = id; }
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        language = preferences.getString("language", "es");
        AppCompatDelegate.setDefaultNightMode(preferences.getBoolean("dark", false) ?
                AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        store = new Store(this);
        if (savedInstanceState != null) {
            route = savedInstanceState.getString("route", "home"); routeId = savedInstanceState.getString("routeId", "");
            pendingImageKind = savedInstanceState.getString("pendingImageKind", ""); cameraPath = savedInstanceState.getString("cameraPath", "");
            if (!cameraPath.isEmpty()) cameraUri = FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID + ".fileprovider", new File(cameraPath));
        }
        openRoute(route, routeId);
    }

    private String t(String key) { return Texts.t(language, key); }
    private boolean isMainRoute() { return route.equals("home") || route.equals("projects") || route.equals("drafts") || route.equals("more"); }

    private void openRoute(String next, String id) {
        route = next; routeId = id == null ? "" : id; draft = null; project = null;
        if (route.equals("wizard")) {
            draft = store.draft(routeId);
            if (draft == null) { draft = new Models.Draft(); store.saveDraft(draft); routeId = draft.id; }
        } else if (route.equals("project")) {
            project = store.project(routeId);
            if (project == null) { route = "home"; routeId = ""; }
        }
        render();
    }

    private void navigate(String next, String id, boolean preserve) {
        if (computing) return;
        if (preserve) saveCurrent();
        history.push(new NavEntry(route, routeId)); projectTab = 0; openRoute(next, id);
    }

    private void saveCurrent() {
        captureInputs();
        if (route.equals("wizard") && draft != null) store.saveDraft(draft);
        if (route.equals("project") && project != null) store.saveProject(project);
    }

    @Override public void onBackPressed() {
        if (computing) { cancelEngine(); return; }
        saveCurrent();
        if (route.equals("wizard") && draft != null && draft.step > 1) {
            draft.step--; store.saveDraft(draft); render(); return;
        }
        if (!history.isEmpty()) { NavEntry previous = history.pop(); projectTab = 0; openRoute(previous.route, previous.id); }
        else if (!route.equals("home")) { projectTab = 0; openRoute("home", ""); }
        else super.onBackPressed();
    }

    @Override protected void onStop() { saveCurrent(); super.onStop(); }
    @Override protected void onSaveInstanceState(Bundle outState) {
        saveCurrent(); outState.putString("route", route); outState.putString("routeId", routeId);
        outState.putString("pendingImageKind", pendingImageKind); outState.putString("cameraPath", cameraPath);
        super.onSaveInstanceState(outState);
    }

    private void render() {
        capacityInputs.clear(); colorInput = nameInput = widthInput = heightInput = null; techniqueInput = hookInput = null;
        getWindow().setStatusBarColor(Ui.background(this)); getWindow().setNavigationBarColor(Ui.background(this));
        LinearLayout root = Ui.column(this); root.setBackgroundColor(Ui.background(this));
        LinearLayout header = Ui.row(this); int pad = Ui.dp(this, 16); header.setPadding(pad, Ui.dp(this, 8), pad, Ui.dp(this, 8));
        TextView back = Ui.text(this, "‹", 38, Ui.ink(this)); back.setGravity(Gravity.CENTER);
        back.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 52)));
        back.setOnClickListener(v -> onBackPressed()); header.addView(back);
        TextView brand = Ui.text(this, "PixelCrochet", 22, Ui.ink(this)); brand.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(brand, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView saved = Ui.body(this, route.equals("wizard") || route.equals("project") ? t("saved") : t("installed")); saved.setTextSize(11); header.addView(saved);
        root.addView(header);
        content = Ui.column(this); content.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), Ui.dp(this, 28));
        switch (route) {
            case "wizard": renderWizard(); break;
            case "project": renderProject(); break;
            case "projects": renderProjects(); break;
            case "drafts": renderDrafts(); break;
            case "more": renderMore(); break;
            case "help": renderHelp(); break;
            case "about": renderAbout(); break;
            default: renderHome();
        }
        root.addView(Ui.scroll(this, content), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        if (isMainRoute()) root.addView(bottomNavigation());
        setContentView(root);
    }

    private View bottomNavigation() {
        LinearLayout navigation = Ui.row(this); navigation.setBackgroundColor(Ui.surface(this)); navigation.setPadding(Ui.dp(this, 5), Ui.dp(this, 5), Ui.dp(this, 5), Ui.dp(this, 5));
        String[] routes = {"home", "projects", "drafts", "more"}; String[] keys = {"home", "projects", "drafts", "more"}; String[] icons = {"⌂", "▦", "◷", "⋯"};
        for (int i = 0; i < routes.length; i++) {
            final String target = routes[i]; LinearLayout item = Ui.column(this); item.setGravity(Gravity.CENTER); item.setPadding(4, 5, 4, 5);
            TextView icon = Ui.text(this, icons[i], 23, route.equals(target) ? Ui.CORAL : Ui.muted(this)); icon.setGravity(Gravity.CENTER); item.addView(icon);
            TextView label = Ui.text(this, t(keys[i]), 11, route.equals(target) ? Ui.CORAL : Ui.muted(this)); label.setGravity(Gravity.CENTER); item.addView(label);
            item.setOnClickListener(v -> { if (!route.equals(target)) navigate(target, "", true); });
            navigation.addView(item, new LinearLayout.LayoutParams(0, Ui.dp(this, 60), 1));
        }
        return navigation;
    }

    private void renderHome() {
        LinearLayout hero = Ui.card(this);
        ImageView icon = new ImageView(this); icon.setImageResource(R.drawable.ic_launcher);
        icon.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 88), Ui.dp(this, 88))); hero.addView(icon);
        hero.addView(Ui.title(this, t("heroTitle"))); hero.addView(Ui.body(this, t("heroText")));
        android.widget.Button start = Ui.button(this, t("start"), true);
        start.setOnClickListener(v -> { Models.Draft fresh = new Models.Draft(); store.saveDraft(fresh); navigate("wizard", fresh.id, true); }); hero.addView(start); content.addView(hero);
        LinearLayout privacy = Ui.card(this); privacy.addView(Ui.heading(this, t("offline"))); privacy.addView(Ui.body(this, t("offlineText"))); content.addView(privacy);
        content.addView(Ui.heading(this, t("recentDrafts"))); List<Models.Draft> drafts = store.drafts();
        if (drafts.isEmpty()) content.addView(Ui.body(this, t("emptyDrafts")));
        for (int i = 0; i < Math.min(2, drafts.size()); i++) content.addView(draftCard(drafts.get(i)));
        content.addView(Ui.heading(this, t("recentProjects"))); List<Models.Project> projects = store.projects();
        if (projects.isEmpty()) content.addView(Ui.body(this, t("emptyProjects")));
        for (int i = 0; i < Math.min(2, projects.size()); i++) content.addView(projectCard(projects.get(i)));
    }

    private void renderProjects() {
        content.addView(Ui.title(this, t("projects"))); content.addView(Ui.body(this, "A → Z"));
        List<Models.Project> projects = store.projects(); if (projects.isEmpty()) content.addView(Ui.body(this, t("emptyProjects")));
        for (Models.Project item : projects) content.addView(projectCard(item));
    }
    private void renderDrafts() {
        content.addView(Ui.title(this, t("drafts"))); content.addView(Ui.body(this, t("updated") + " ↓"));
        List<Models.Draft> drafts = store.drafts(); if (drafts.isEmpty()) content.addView(Ui.body(this, t("emptyDrafts")));
        for (Models.Draft item : drafts) content.addView(draftCard(item));
    }
    private View draftCard(Models.Draft item) {
        LinearLayout card = Ui.card(this); String name = item.name == null || item.name.trim().isEmpty() ? t("newProject") : item.name;
        card.addView(Ui.heading(this, name)); card.addView(Ui.body(this, t("updated") + ": " + Ui.date(item.updatedAt) + " · " + item.step + "/3"));
        android.widget.Button open = Ui.button(this, t("resume"), true); open.setOnClickListener(v -> navigate("wizard", item.id, true)); card.addView(open);
        android.widget.Button delete = Ui.button(this, t("delete"), false); delete.setOnClickListener(v -> confirmDelete(item.id, false)); card.addView(delete); return card;
    }
    private View projectCard(Models.Project item) {
        LinearLayout card = Ui.card(this); card.addView(Ui.heading(this, item.draft.name));
        card.addView(Ui.body(this, techniqueName(item.draft.technique) + " · " + item.draft.width + " × " + item.draft.height + " px"));
        android.widget.Button open = Ui.button(this, t("view"), true); open.setOnClickListener(v -> navigate("project", item.draft.id, true)); card.addView(open);
        LinearLayout actions = Ui.row(this); android.widget.Button rename = Ui.button(this, t("rename"), false); rename.setOnClickListener(v -> renameProject(item)); actions.addView(rename, Ui.weighted(1));
        android.widget.Button delete = Ui.button(this, t("delete"), false); delete.setOnClickListener(v -> confirmDelete(item.draft.id, true)); actions.addView(delete, Ui.weighted(1)); card.addView(actions); return card;
    }
    private void renderWizard() {
        content.addView(Ui.title(this, t("newProject"))); content.addView(Ui.body(this, t("step") + " " + draft.step + " " + t("of") + " 3"));
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); progress.setMax(3); progress.setProgress(draft.step); content.addView(progress);
        if (draft.step == 1) renderPhotosStep(); else if (draft.step == 2) renderPaletteStep(); else renderSettingsStep();
        android.widget.Button exit = Ui.button(this, t("saveExit"), false); exit.setOnClickListener(v -> navigate("home", "", true)); content.addView(exit);
    }
    private void renderPhotosStep() {
        content.addView(Ui.heading(this, t("photosTitle"))); content.addView(Ui.body(this, t("photosText")));
        content.addView(photoCard("pattern", t("patternPhoto"), draft.patternPath)); content.addView(photoCard("yarn", t("yarnPhoto"), draft.yarnPath));
        android.widget.Button next = Ui.button(this, t("next"), true); next.setOnClickListener(v -> {
            if (draft.patternPath.isEmpty() || draft.yarnPath.isEmpty()) { toast(t("requiredImages")); return; }
            draft.step = 2; store.saveDraft(draft); render();
        }); content.addView(next);
    }
    private View photoCard(String kind, String title, String path) {
        LinearLayout card = Ui.card(this); card.addView(Ui.heading(this, title)); Bitmap bitmap = ImageStore.load(path, 1000); if (bitmap != null) card.addView(Ui.image(this, bitmap));
        LinearLayout buttons = Ui.row(this); android.widget.Button camera = Ui.button(this, t("camera"), false); camera.setOnClickListener(v -> openCamera(kind)); buttons.addView(camera, Ui.weighted(1));
        android.widget.Button gallery = Ui.button(this, t("gallery"), false); gallery.setOnClickListener(v -> openGallery(kind)); buttons.addView(gallery, Ui.weighted(1)); card.addView(buttons); return card;
    }

    private void renderPaletteStep() {
        content.addView(Ui.heading(this, t("paletteTitle"))); content.addView(Ui.body(this, t("paletteText")));
        Bitmap yarn = ImageStore.load(draft.yarnPath, 1000);
        RoiView roiView = new RoiView(this, yarn, draft.roi, roi -> {
            if (!draft.palette.isEmpty()) { draft.palette.clear(); draft.capacities.clear(); }
        });
        content.addView(roiView);
        content.addView(Ui.label(this, t("colors"))); colorInput = Ui.input(this, "2–8", String.valueOf(draft.colorCount), true); content.addView(colorInput);
        android.widget.Button extract = Ui.button(this, t("extract"), false); extract.setOnClickListener(v -> startEngine("run_palette")); content.addView(extract);
        if (!draft.palette.isEmpty()) {
            content.addView(Ui.body(this, t("paletteReady")));
            while (draft.capacities.size() < draft.palette.size()) draft.capacities.add(null);
            for (int i = 0; i < draft.palette.size(); i++) {
                Models.YarnColor color = draft.palette.get(i); LinearLayout row = Ui.row(this);
                View swatch = new View(this); swatch.setBackgroundColor(Ui.color(color.hex));
                LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(Ui.dp(this, 42), Ui.dp(this, 42)); swatchParams.setMargins(0, 0, Ui.dp(this, 10), 0);
                row.addView(swatch, swatchParams);
                TextView label = Ui.text(this, (i + 1) + " · " + color.hex, 14, Ui.ink(this)); row.addView(label, Ui.weighted(1));
                Integer capacity = i < draft.capacities.size() ? draft.capacities.get(i) : null;
                EditText input = Ui.input(this, t("unlimited"), capacity == null ? "" : String.valueOf(capacity), true);
                capacityInputs.add(input); row.addView(input, new LinearLayout.LayoutParams(Ui.dp(this, 125), ViewGroup.LayoutParams.WRAP_CONTENT));
                content.addView(row);
            }
        }
        android.widget.Button next = Ui.button(this, t("next"), true); next.setOnClickListener(v -> {
            captureInputs();
            if (draft.palette.isEmpty()) { toast(t("requiredPalette")); return; }
            if (!validCapacities()) { toast(t("capacityError")); return; }
            draft.step = 3; store.saveDraft(draft); render();
        }); content.addView(next);
    }

    private void renderSettingsStep() {
        content.addView(Ui.heading(this, t("settingsTitle")));
        content.addView(Ui.label(this, t("projectName"))); nameInput = Ui.input(this, t("projectName"), draft.name, false); content.addView(nameInput);
        content.addView(Ui.label(this, t("technique"))); techniqueInput = new Spinner(this);
        String[] techniques = {"Tapestry", "Intarsia", "C2C (corner to corner)"};
        techniqueInput.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, techniques));
        techniqueInput.setSelection("intarsia".equals(draft.technique) ? 1 : "c2c".equals(draft.technique) ? 2 : 0); content.addView(techniqueInput);
        content.addView(Ui.label(this, t("dimensions")));
        widthInput = Ui.input(this, t("width"), String.valueOf(draft.width), true); content.addView(widthInput);
        heightInput = Ui.input(this, t("height"), String.valueOf(draft.height), true); content.addView(heightInput);
        content.addView(Ui.label(this, t("hook"))); hookInput = new Spinner(this);
        String[] hooks = {"1 mm", "1,75 mm", "2 mm", "2,5 mm", "3 mm", "3,5 mm", "4 mm"};
        hookInput.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, hooks)); hookInput.setSelection(draft.hookIndex); content.addView(hookInput);
        android.widget.Button generate = Ui.button(this, t("generate"), true); generate.setOnClickListener(v -> startEngine("run_generation")); content.addView(generate);
    }

    private void captureInputs() {
        if (draft == null || !route.equals("wizard")) return;
        try {
            if (draft.step == 2) {
                if (colorInput != null) {
                    int newCount = boundedInt(colorInput.getText().toString(), 2, 8, draft.colorCount);
                    if (newCount != draft.colorCount) { draft.colorCount = newCount; draft.palette.clear(); draft.capacities.clear(); }
                }
                if (!capacityInputs.isEmpty() && capacityInputs.size() == draft.palette.size()) {
                    draft.capacities.clear();
                    for (EditText input : capacityInputs) {
                        String value = input.getText().toString().trim(); draft.capacities.add(value.isEmpty() ? null : Math.max(0, Integer.parseInt(value)));
                    }
                }
            } else if (draft.step == 3) {
                if (nameInput != null) draft.name = nameInput.getText().toString().trim();
                if (widthInput != null) draft.width = boundedInt(widthInput.getText().toString(), 2, 100, draft.width);
                if (heightInput != null) draft.height = boundedInt(heightInput.getText().toString(), 2, 100, draft.height);
                if (techniqueInput != null) draft.technique = new String[]{"tapestry", "intarsia", "c2c"}[techniqueInput.getSelectedItemPosition()];
                if (hookInput != null) draft.hookIndex = hookInput.getSelectedItemPosition();
            }
        } catch (NumberFormatException ignored) {}
    }

    private int boundedInt(String value, int minimum, int maximum, int fallback) {
        try { return Math.max(minimum, Math.min(maximum, Integer.parseInt(value.trim()))); }
        catch (Exception ignored) { return fallback; }
    }

    private boolean validCapacities() {
        if (draft.capacities.size() != draft.palette.size()) return false;
        long total = 0, pixels = (long) draft.width * draft.height;
        for (Integer capacity : draft.capacities) total += capacity == null ? pixels : capacity;
        return total >= pixels;
    }

    private void renderProject() {
        content.addView(Ui.title(this, project.draft.name));
        content.addView(Ui.body(this, techniqueName(project.draft.technique) + " · " + project.draft.width + " × " + project.draft.height + " px"));
        LinearLayout tabs = Ui.row(this); String[] keys = {"pattern", "instructions", "materials"};
        for (int i = 0; i < 3; i++) {
            final int tab = i; android.widget.Button button = Ui.button(this, t(keys[i]), projectTab == i);
            button.setOnClickListener(v -> { projectTab = tab; saveCurrent(); render(); }); tabs.addView(button, Ui.weighted(1));
        }
        content.addView(tabs);
        try {
            if (projectTab == 0) renderPatternTab(); else if (projectTab == 1) renderInstructionsTab(); else renderMaterialsTab();
        } catch (Exception error) { content.addView(Ui.body(this, t("error") + ": " + error.getMessage())); }
        LinearLayout actions = Ui.row(this);
        android.widget.Button rename = Ui.button(this, t("rename"), false); rename.setOnClickListener(v -> renameProject(project)); actions.addView(rename, Ui.weighted(1));
        android.widget.Button copy = Ui.button(this, t("editableCopy"), false); copy.setOnClickListener(v -> {
            try { Models.Draft editable = store.editableCopy(project); toast(t("copyReady")); navigate("wizard", editable.id, true); }
            catch (Exception error) { toast(error.getMessage()); }
        }); actions.addView(copy, Ui.weighted(1));
        content.addView(actions);
        android.widget.Button delete = Ui.button(this, t("delete"), false); delete.setOnClickListener(v -> confirmDelete(project.draft.id, true)); content.addView(delete);
    }

    private void renderPatternTab() throws Exception {
        PatternView pattern = new PatternView(this, project.result()); content.addView(pattern);
        JSONObject result = project.result(); JSONArray palette = result.getJSONArray("palette"); JSONArray counts = result.getJSONArray("pixelCounts");
        LinearLayout legend = Ui.card(this);
        for (int i = 0; i < palette.length(); i++) {
            LinearLayout row = Ui.row(this); View swatch = new View(this); swatch.setBackgroundColor(Ui.color(palette.getJSONObject(i).getString("hex")));
            row.addView(swatch, new LinearLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 28)));
            row.addView(Ui.body(this, "  " + (i + 1) + " · " + palette.getJSONObject(i).getString("hex") + " · " + counts.getInt(i) + " px"));
            legend.addView(row);
        }
        content.addView(legend); content.addView(Ui.body(this, t("originalCode") + "\nSHA-256: " + result.getString("sourceHash")));
    }

    private void renderInstructionsTab() throws Exception {
        List<String> steps = Instructions.steps(project, language);
        if (steps.isEmpty()) { content.addView(Ui.body(this, t("noResults"))); return; }
        project.currentStep = Math.max(0, Math.min(steps.size() - 1, project.currentStep));
        int completed = Math.min(steps.size(), project.completedThrough + 1);
        LinearLayout card = Ui.card(this); card.addView(Ui.heading(this, t("progress") + ": " + completed + "/" + steps.size()));
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); progress.setMax(steps.size()); progress.setProgress(completed); card.addView(progress);
        card.addView(Ui.body(this, project.lastCompletedAt.isEmpty() ? t("noProgress") : t("lastSaved") + ": " + Ui.date(project.lastCompletedAt)));
        content.addView(card);
        LinearLayout stepCard = Ui.card(this); stepCard.addView(Ui.heading(this, t("step") + " " + (project.currentStep + 1) + " " + t("of") + " " + steps.size()));
        TextView instruction = Ui.text(this, steps.get(project.currentStep), 18, Ui.ink(this)); instruction.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12)); stepCard.addView(instruction);
        LinearLayout navigation = Ui.row(this); android.widget.Button previous = Ui.button(this, t("previous"), false); previous.setEnabled(project.currentStep > 0);
        previous.setOnClickListener(v -> { project.currentStep--; store.saveProject(project); render(); }); navigation.addView(previous, Ui.weighted(1));
        android.widget.Button complete = Ui.button(this, t("completeNext"), true);
        complete.setOnClickListener(v -> {
            if (project.currentStep > project.completedThrough) { project.completedThrough = project.currentStep; project.lastCompletedAt = Models.now(); toast(t("stepSaved")); }
            if (project.currentStep < steps.size() - 1) project.currentStep++;
            store.saveProject(project); render();
        }); navigation.addView(complete, Ui.weighted(1)); stepCard.addView(navigation);
        if (completed == steps.size()) stepCard.addView(Ui.heading(this, "✓ " + t("completed")));
        content.addView(stepCard);
        content.addView(Ui.label(this, t("notes"))); EditText notes = Ui.input(this, t("notesPlaceholder"), project.notes, false); notes.setSingleLine(false); notes.setMinLines(3);
        notes.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { project.notes = s.toString(); store.saveProject(project); }
        }); content.addView(notes);
    }

    private void renderMaterialsTab() throws Exception {
        JSONObject result = project.result(); JSONArray meters = result.getJSONObject("meters").getJSONArray(project.draft.technique);
        JSONArray palette = result.getJSONArray("palette"); LinearLayout card = Ui.card(this); card.addView(Ui.heading(this, t("meters")));
        for (int i = 0; i < meters.length(); i++) {
            LinearLayout row = Ui.row(this); View swatch = new View(this); swatch.setBackgroundColor(Ui.color(palette.getJSONObject(i).getString("hex")));
            row.addView(swatch, new LinearLayout.LayoutParams(Ui.dp(this, 32), Ui.dp(this, 32)));
            row.addView(Ui.text(this, "  " + (i + 1) + " · " + palette.getJSONObject(i).getString("hex"), 16, Ui.ink(this)), Ui.weighted(1));
            row.addView(Ui.heading(this, meters.getDouble(i) + " m")); card.addView(row);
        }
        content.addView(card);
        JSONArray dimensions = result.getJSONObject("dimensions").getJSONArray("c2c".equals(project.draft.technique) ? "c2c" : "rows");
        content.addView(Ui.heading(this, t("estimatedSize")));
        content.addView(Ui.body(this, dimensions.getDouble(0) + " cm × " + dimensions.getDouble(1) + " cm"));
    }

    private void renderMore() {
        content.addView(Ui.title(this, t("settings")));
        LinearLayout languageCard = Ui.card(this); languageCard.addView(Ui.heading(this, t("language"))); LinearLayout languages = Ui.row(this);
        android.widget.Button spanish = Ui.button(this, "Español", language.equals("es")); spanish.setOnClickListener(v -> setLanguage("es")); languages.addView(spanish, Ui.weighted(1));
        android.widget.Button english = Ui.button(this, "English", language.equals("en")); english.setOnClickListener(v -> setLanguage("en")); languages.addView(english, Ui.weighted(1)); languageCard.addView(languages); content.addView(languageCard);
        LinearLayout themeCard = Ui.card(this); themeCard.addView(Ui.heading(this, t("theme"))); LinearLayout themes = Ui.row(this);
        android.widget.Button light = Ui.button(this, t("light"), !Ui.dark(this)); light.setOnClickListener(v -> setTheme(false)); themes.addView(light, Ui.weighted(1));
        android.widget.Button dark = Ui.button(this, t("dark"), Ui.dark(this)); dark.setOnClickListener(v -> setTheme(true)); themes.addView(dark, Ui.weighted(1)); themeCard.addView(themes); content.addView(themeCard);
        android.widget.Button help = Ui.button(this, t("help"), false); help.setOnClickListener(v -> navigate("help", "", true)); content.addView(help);
        android.widget.Button about = Ui.button(this, t("about"), false); about.setOnClickListener(v -> navigate("about", "", true)); content.addView(about);
        LinearLayout local = Ui.card(this); local.addView(Ui.heading(this, t("localData"))); local.addView(Ui.body(this, t("localDataText"))); content.addView(local);
    }

    private void setLanguage(String value) {
        language = value; getPreferences(MODE_PRIVATE).edit().putString("language", value).apply(); render();
    }
    private void setTheme(boolean dark) {
        getPreferences(MODE_PRIVATE).edit().putBoolean("dark", dark).apply();
        AppCompatDelegate.setDefaultNightMode(dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO); recreate();
    }

    private void renderHelp() {
        content.addView(Ui.title(this, t("helpTitle"))); content.addView(Ui.body(this, t("helpIntro")));
        int index = 1; for (String step : Texts.help(language)) {
            LinearLayout card = Ui.card(this); card.addView(Ui.heading(this, index++ + ".")); card.addView(Ui.text(this, step, 16, Ui.ink(this))); content.addView(card);
        }
        LinearLayout tips = Ui.card(this); tips.addView(Ui.heading(this, t("helpTips"))); tips.addView(Ui.body(this, t("helpTipText"))); content.addView(tips);
    }

    private void renderAbout() {
        content.addView(Ui.title(this, t("aboutTitle"))); content.addView(Ui.heading(this, t("aboutAuthor")));
        content.addView(Ui.body(this, t("aboutBody"))); content.addView(Ui.body(this, t("originalCode")));
        content.addView(Ui.body(this, t("collaboration")));
        android.widget.Button repository = Ui.button(this, t("repo"), true);
        repository.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.REPOSITORY_URL)))); content.addView(repository);
    }

    private void renameProject(Models.Project item) {
        final EditText input = Ui.input(this, t("projectName"), item.draft.name, false);
        new AlertDialog.Builder(this).setTitle(t("rename")).setView(input).setNegativeButton(t("cancel"), null)
                .setPositiveButton(t("save"), (dialog, which) -> {
                    String name = input.getText().toString().trim(); if (name.isEmpty()) { toast(t("requiredName")); return; }
                    item.draft.name = name; store.saveProject(item); if (project != null && project.draft.id.equals(item.draft.id)) project = item;
                    toast(t("nameSaved")); render();
                }).show();
    }

    private void confirmDelete(String id, boolean isProject) {
        new AlertDialog.Builder(this).setTitle(t("delete")).setMessage(t(isProject ? "deleteProjectQuestion" : "deleteDraftQuestion"))
                .setNegativeButton(t("cancel"), null).setPositiveButton(t("delete"), (dialog, which) -> {
                    if (isProject) store.deleteProject(id); else store.deleteDraft(id);
                    if (routeId.equals(id)) { history.clear(); openRoute("home", ""); } else render();
                }).show();
    }

    private void openGallery(String kind) {
        pendingImageKind = kind; saveCurrent();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT); intent.addCategory(Intent.CATEGORY_OPENABLE); intent.setType("image/*");
        startActivityForResult(intent, REQUEST_GALLERY);
    }

    private void openCamera(String kind) {
        pendingImageKind = kind; saveCurrent();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSION); return;
        }
        launchCamera();
    }

    private void launchCamera() {
        try {
            File directory = new File(getCacheDir(), "capture"); if (!directory.exists()) directory.mkdirs();
            File file = new File(directory, System.currentTimeMillis() + ".jpg"); cameraPath = file.getAbsolutePath();
            cameraUri = FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID + ".fileprovider", file);
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE); intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            startActivityForResult(intent, REQUEST_CAMERA);
        } catch (Exception error) { toast(t("cameraError")); }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) launchCamera(); else toast(t("cameraError"));
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || (requestCode != REQUEST_GALLERY && requestCode != REQUEST_CAMERA) || draft == null) return;
        Uri uri = requestCode == REQUEST_CAMERA ? cameraUri : data == null ? null : data.getData();
        if (uri == null) return;
        try {
            String path = ImageStore.importImage(this, uri, draft.id, pendingImageKind);
            if (pendingImageKind.equals("yarn")) { draft.yarnPath = path; draft.palette.clear(); draft.capacities.clear(); }
            else draft.patternPath = path;
            store.saveDraft(draft); if (!cameraPath.isEmpty()) new File(cameraPath).delete(); cameraPath = ""; render();
        } catch (Exception error) { toast(t("error") + ": " + error.getMessage()); }
    }

    private void startEngine(String operation) {
        if (computing || draft == null) return;
        captureInputs();
        if (draft.patternPath.isEmpty() || draft.yarnPath.isEmpty()) { toast(t("requiredImages")); return; }
        if (operation.equals("run_generation")) {
            if (draft.name == null || draft.name.trim().isEmpty()) { toast(t("requiredName")); return; }
            if (draft.palette.isEmpty()) { toast(t("requiredPalette")); return; }
            if (!validCapacities()) { toast(t("capacityError")); return; }
        } else { draft.palette.clear(); draft.capacities.clear(); }
        store.saveDraft(draft); computing = true; final int token = ++engineToken; showLoading(operation);
        ResultReceiver receiver = new ResultReceiver(new Handler(Looper.getMainLooper())) {
            @Override protected void onReceiveResult(int resultCode, Bundle resultData) {
                if (token != engineToken) return;
                computing = false; dismissLoading();
                if (resultCode == EngineService.RESULT_OK) {
                    try { handleEngineResult(operation, new JSONObject(resultData.getString("result", "{}"))); }
                    catch (Exception error) { showError(error.getMessage()); }
                } else if (resultCode == EngineService.RESULT_ERROR) showError(resultData.getString("error", t("error")));
                else { saveCurrent(); render(); toast(t("cancelled")); }
            }
        };
        try {
            Intent intent = new Intent(this, EngineService.class); intent.setAction(EngineService.ACTION_RUN);
            intent.putExtra("operation", operation); intent.putExtra("params", draft.engineParams(store.workDirectory(draft.id).getAbsolutePath()).toString());
            intent.putExtra("receiver", receiver); startService(intent);
        } catch (Exception error) { computing = false; dismissLoading(); showError(error.getMessage()); }
    }

    private void handleEngineResult(String operation, JSONObject result) throws Exception {
        if (operation.equals("run_palette")) {
            draft.palette.clear(); JSONArray colors = result.getJSONArray("palette");
            for (int i = 0; i < colors.length(); i++) draft.palette.add(new Models.YarnColor(colors.getJSONObject(i)));
            draft.capacities.clear(); for (int i = 0; i < draft.palette.size(); i++) draft.capacities.add(null);
            store.saveDraft(draft); render(); return;
        }
        Models.Project created = new Models.Project(draft.copy(), result.toString()); store.saveProject(created);
        routeId = created.draft.id; projectTab = 0; draft = null; openRoute("project", routeId);
    }

    private void showLoading(String operation) {
        LinearLayout view = Ui.column(this); int padding = Ui.dp(this, 24); view.setPadding(padding, padding, padding, padding);
        view.addView(new StitchView(this)); view.addView(Ui.title(this, t("loadingTitle")));
        view.addView(Ui.body(this, t(operation.equals("run_palette") ? "loadingPalette" : "loadingGeneration")));
        view.addView(Ui.body(this, t("loadingText")));
        android.widget.Button cancel = Ui.button(this, t("cancelOperation"), false); cancel.setOnClickListener(v -> cancelEngine()); view.addView(cancel);
        loadingDialog = new AlertDialog.Builder(this).setView(view).setCancelable(false).create(); loadingDialog.show();
    }
    private void dismissLoading() { if (loadingDialog != null) { loadingDialog.dismiss(); loadingDialog = null; } }
    private void cancelEngine() {
        if (!computing) return;
        engineToken++; computing = false; dismissLoading();
        try { Intent intent = new Intent(this, EngineService.class); intent.setAction(EngineService.ACTION_CANCEL); startService(intent); }
        catch (Exception ignored) {}
        saveCurrent(); render(); toast(t("cancelled"));
    }
    private void showError(String message) {
        saveCurrent(); render(); new AlertDialog.Builder(this).setTitle(t("error")).setMessage(message == null ? t("error") : message)
                .setPositiveButton(android.R.string.ok, null).show();
    }

    private String techniqueName(String technique) { return "c2c".equals(technique) ? "C2C" : "intarsia".equals(technique) ? "Intarsia" : "Tapestry"; }
    private void toast(String message) { Toast.makeText(this, message == null ? t("error") : message, Toast.LENGTH_LONG).show(); }
}
