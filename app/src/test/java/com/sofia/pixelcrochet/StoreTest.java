package com.sofia.pixelcrochet;

import static org.junit.Assert.*;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class StoreTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test public void mainActivityLaunchesOfflineHome() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        assertNotNull(activity); assertFalse(activity.isFinishing());
    }

    @Test public void draftRoundTripKeepsPhotosRoiPaletteAndCapabilities() throws Exception {
        Store store = new Store(context);
        Models.Draft draft = new Models.Draft(); draft.name = "Manta"; draft.step = 2; draft.patternPath = "/a.jpg"; draft.yarnPath = "/b.jpg";
        draft.roi.x = 44; draft.roi.w = 200; draft.colorCount = 2; draft.capacities.add(8); draft.capacities.add(null);
        Models.YarnColor color = new Models.YarnColor(); color.rgb = new int[]{10, 20, 30}; color.hex = "#0A141E"; draft.palette.add(color);
        store.saveDraft(draft);
        Models.Draft restored = store.draft(draft.id);
        assertEquals("Manta", restored.name); assertEquals(44, restored.roi.x); assertEquals(200, restored.roi.w);
        assertEquals(1, restored.palette.size()); assertEquals(Integer.valueOf(8), restored.capacities.get(0)); assertNull(restored.capacities.get(1));
        assertEquals("/work", restored.engineParams("/work").getString("workDir"));
        assertEquals("/a.jpg", restored.patternPath); assertEquals("/b.jpg", restored.yarnPath);
    }

    @Test public void projectConversionProgressNotesSortingAndDeletionPersist() throws Exception {
        Store store = new Store(context);
        Models.Project zeta = project(store, "Zeta"); Models.Project alfa = project(store, "Alfa");
        assertEquals(0, store.drafts().size());
        List<Models.Project> sorted = store.projects(); assertEquals("Alfa", sorted.get(0).draft.name); assertEquals("Zeta", sorted.get(1).draft.name);
        alfa.currentStep = 3; alfa.completedThrough = 2; alfa.lastCompletedAt = Models.now(); alfa.notes = "Usar aguja suelta"; store.saveProject(alfa);
        Models.Project restored = store.project(alfa.draft.id);
        assertEquals(3, restored.currentStep); assertEquals(2, restored.completedThrough); assertEquals("Usar aguja suelta", restored.notes);
        assertFalse(restored.lastCompletedAt.isEmpty());
        store.deleteProject(alfa.draft.id); assertNull(store.project(alfa.draft.id)); assertEquals(1, store.projects().size());
    }

    @Test public void editableCopyOwnsIndependentImages() throws Exception {
        Store store = new Store(context); Models.Project original = project(store, "Original");
        write(original.draft.patternPath, "pattern"); write(original.draft.yarnPath, "yarn");
        Models.Draft copy = store.editableCopy(original);
        assertNotEquals(original.draft.id, copy.id); assertNotEquals(original.draft.patternPath, copy.patternPath);
        store.deleteProject(original.draft.id);
        assertTrue(new File(copy.patternPath).exists()); assertTrue(new File(copy.yarnPath).exists());
        assertNotNull(store.draft(copy.id));
    }

    @Test public void instructionParserSeparatesRowsAndDiagonalsInBothLanguages() throws Exception {
        Store store = new Store(context); Models.Project project = project(store, "Instrucciones");
        JSONObject result = project.result();
        result.getJSONObject("instructions").getJSONObject("es").put("rows", "Hacer una cadeneta de 2 cadenas.\n\nVuelta 1: dos puntos.\n\nVuelta 2: tres puntos.");
        result.getJSONObject("instructions").getJSONObject("en").put("c2c", "Note: test\nDiagonal 1: Make 6 chains.\nDiagonal 2: Make 4 slip stitches.");
        project.resultJson = result.toString();
        assertEquals(3, Instructions.steps(project, "es").size()); project.draft.technique = "c2c";
        assertEquals(2, Instructions.steps(project, "en").size());
    }

    private Models.Project project(Store store, String name) throws Exception {
        Models.Draft draft = new Models.Draft(); draft.name = name;
        draft.patternPath = new File(store.imageDirectory(draft.id), "pattern.jpg").getAbsolutePath();
        draft.yarnPath = new File(store.imageDirectory(draft.id), "yarn.jpg").getAbsolutePath();
        store.saveDraft(draft);
        JSONObject es = new JSONObject().put("rows", "Vuelta 1: punto").put("c2c", "Diagonal 1: punto");
        JSONObject en = new JSONObject().put("rows", "Row 1: stitch").put("c2c", "Diagonal 1: stitch");
        JSONObject result = new JSONObject().put("instructions", new JSONObject().put("es", es).put("en", en));
        Models.Project project = new Models.Project(draft, result.toString()); store.saveProject(project); return project;
    }

    private void write(String path, String value) throws Exception {
        File file = new File(path); file.getParentFile().mkdirs();
        try (FileOutputStream output = new FileOutputStream(file)) { output.write(value.getBytes(StandardCharsets.UTF_8)); }
    }
}
