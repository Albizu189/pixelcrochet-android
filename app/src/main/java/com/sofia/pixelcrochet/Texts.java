package com.sofia.pixelcrochet;

import java.util.HashMap;
import java.util.Map;

final class Texts {
    private static final Map<String, String> ES = new HashMap<>();
    private static final Map<String, String> EN = new HashMap<>();
    private Texts() {}

    private static void add(String key, String es, String en) { ES.put(key, es); EN.put(key, en); }
    static String t(String language, String key) {
        String value = ("en".equals(language) ? EN : ES).get(key);
        return value == null ? key : value;
    }
    static String[] help(String language) {
        return "en".equals(language) ? new String[]{
                "Take or choose two images: the design to reproduce and the yarn available.",
                "Drag the rectangle around the yarn and choose how many colors to detect.",
                "Review the palette. Enter a maximum pixel count for limited yarn, or leave it blank.",
                "Choose tapestry, intarsia or C2C, the pixel dimensions and hook size.",
                "Generate the project. A native animation shows progress; cancellation keeps your draft.",
                "Open Instructions and mark each row or diagonal complete. Your current step and date are saved.",
                "Projects and drafts can be resumed, renamed, edited or deleted. Everything stays on this device."
        } : new String[]{
                "Toma o elige dos imágenes: el dibujo que quieres reproducir y las lanas disponibles.",
                "Arrastra el rectángulo para rodear las lanas y elige cuántos colores detectar.",
                "Revisa la paleta. Escribe un máximo de píxeles si una lana es limitada o déjalo vacío.",
                "Elige tapestry, intarsia o C2C, las dimensiones en píxeles y el grosor de aguja.",
                "Genera el proyecto. Una animación nativa indica el cálculo; cancelar conserva el borrador.",
                "Abre Instrucciones y marca cada vuelta o diagonal. Se guardan el paso actual y la fecha.",
                "Puedes continuar, renombrar, modificar o eliminar proyectos y borradores. Todo queda en el dispositivo."
        };
    }

    static {
        add("tagline", "Tu foto, tus lanas, tu patrón.", "Your photo, your yarn, your pattern.");
        add("home", "Inicio", "Home"); add("newProject", "Nuevo proyecto", "New project");
        add("projects", "Proyectos", "Projects"); add("drafts", "Borradores", "Drafts");
        add("more", "Más", "More"); add("help", "Cómo usar", "How to use"); add("about", "Acerca de", "About");
        add("settings", "Ajustes", "Settings"); add("start", "Empezar un patrón", "Start a pattern");
        add("resume", "Continuar", "Resume"); add("view", "Ver proyecto", "View project");
        add("heroTitle", "De una imagen a algo hecho a mano.", "From an image to something handmade.");
        add("heroText", "Convierte tus ideas en patrones de crochet con los colores de las lanas que ya tienes. Los cálculos ocurren dentro de la aplicación, sin internet.", "Turn your ideas into crochet patterns using your yarn colors. All calculations happen inside the app, without internet.");
        add("offline", "APK offline y privada", "Offline and private APK");
        add("offlineText", "Las fotos, los cálculos y tu avance se guardan solo en el almacenamiento privado de esta aplicación. No necesitas una cuenta.", "Photos, calculations and progress stay in this app's private storage. No account needed.");
        add("emptyProjects", "Aún no hay proyectos terminados.", "No finished projects yet.");
        add("emptyDrafts", "No tienes borradores guardados.", "You have no saved drafts.");
        add("recentProjects", "Tus proyectos", "Your projects"); add("recentDrafts", "Sigue donde lo dejaste", "Pick up where you left off");
        add("photosTitle", "Primero, las imágenes", "First, the images");
        add("photosText", "Añade la imagen que quieres tejer y una foto de las lanas.", "Add the image to crochet and a photo of your yarn.");
        add("patternPhoto", "Imagen del patrón", "Pattern image"); add("yarnPhoto", "Foto de las lanas", "Yarn photo");
        add("camera", "Usar cámara", "Use camera"); add("gallery", "Elegir de galería", "Choose from gallery");
        add("next", "Continuar", "Continue"); add("back", "Atrás", "Back"); add("saveExit", "Guardar y salir", "Save and exit");
        add("cancel", "Cancelar", "Cancel"); add("delete", "Eliminar", "Delete"); add("edit", "Modificar", "Edit");
        add("save", "Guardar", "Save"); add("paletteTitle", "Descubre tu paleta", "Discover your palette");
        add("paletteText", "Arrastra el rectángulo para rodear las lanas. Arrastra el círculo para cambiar su tamaño.", "Drag the rectangle around the yarn. Drag the circle to resize it.");
        add("colors", "Cantidad de colores", "Number of colors"); add("extract", "Extraer colores", "Extract colors");
        add("paletteReady", "Ajusta el máximo de píxeles por color; déjalo vacío para no poner límite.", "Set each color's maximum pixels, or leave it blank for no limit.");
        add("unlimited", "Sin límite", "No limit"); add("pixels", "píxeles máx.", "max. pixels");
        add("settingsTitle", "Prepara el tejido", "Prepare your piece"); add("projectName", "Nombre del proyecto", "Project name");
        add("technique", "Técnica", "Technique"); add("dimensions", "Dimensiones del patrón", "Pattern dimensions");
        add("width", "Ancho (píxeles)", "Width (pixels)"); add("height", "Alto (píxeles)", "Height (pixels)");
        add("hook", "Grosor de aguja", "Hook size"); add("generate", "Generar proyecto", "Generate project");
        add("loadingTitle", "Tejiendo los píxeles…", "Stitching the pixels…");
        add("loadingPalette", "Buscando los colores de tus lanas…", "Finding your yarn colors…");
        add("loadingGeneration", "Calculando patrón, instrucciones y materiales…", "Calculating pattern, instructions and materials…");
        add("loadingText", "La primera ejecución puede tardar un poco. Puedes cancelar sin perder el borrador.", "The first run may take a little longer. You can cancel without losing your draft.");
        add("cancelOperation", "Cancelar operación", "Cancel operation"); add("cancelled", "Cálculo cancelado. El borrador sigue guardado.", "Calculation cancelled. Your draft is still saved.");
        add("pattern", "Patrón", "Pattern"); add("instructions", "Instrucciones", "Instructions"); add("materials", "Materiales", "Materials");
        add("progress", "Avance", "Progress"); add("step", "Paso", "Step"); add("of", "de", "of");
        add("previous", "Anterior", "Previous"); add("completeNext", "Completar y seguir", "Complete and continue");
        add("completed", "Proyecto completado", "Project completed"); add("lastSaved", "Último paso completado", "Last completed step");
        add("noProgress", "Marca el primer paso cuando lo termines.", "Mark the first step when you finish it.");
        add("meters", "Metros estimados por color", "Estimated meters by color"); add("estimatedSize", "Tamaño estimado de la pieza", "Estimated finished size");
        add("notes", "Notas del proyecto", "Project notes"); add("notesPlaceholder", "Guarda detalles, cambios o recordatorios…", "Keep details, changes or reminders…");
        add("updated", "Actualizado", "Updated"); add("deleteDraftQuestion", "¿Eliminar este borrador y sus archivos locales?", "Delete this draft and its local files?");
        add("deleteProjectQuestion", "¿Eliminar este proyecto y perder también su avance?", "Delete this project and its saved progress?");
        add("rename", "Renombrar", "Rename"); add("editableCopy", "Crear copia editable", "Create editable copy");
        add("language", "Idioma", "Language"); add("theme", "Apariencia", "Appearance");
        add("light", "Modo claro", "Light mode"); add("dark", "Modo oscuro", "Dark mode");
        add("localData", "Datos locales", "Local data");
        add("localDataText", "Los datos no se sincronizan. Si desinstalas la APK o borras sus datos, se perderán proyectos, borradores y fotos.", "Data does not sync. Uninstalling the APK or clearing its data erases projects, drafts and photos.");
        add("aboutTitle", "Matemáticas que se convierten en puntos.", "Mathematics turned into stitches.");
        add("aboutAuthor", "Basada en la tesis de Erika Torres Figueiras", "Based on the thesis by Erika Torres Figueiras");
        add("aboutBody", "PixelCrochet nace del trabajo «Cuantización del color como paso intermedio para la obtención automática de patrones de Crochet». En palabras sencillas: la app agrupa los colores de tus lanas, encuentra cuál se parece más a cada píxel de la imagen y convierte el resultado en pasos de crochet. También estima cuánta lana necesitas.", "PixelCrochet grows out of “Color quantization as an intermediate step for the automatic generation of crochet patterns.” In simple terms: the app groups your yarn colors, finds the closest match for each pixel and turns the result into crochet steps. It also estimates how much yarn you need.");
        add("collaboration", "El código es abierto. Revisa el repositorio, propón mejoras o colabora.", "The code is open. Explore the repository, suggest improvements or collaborate.");
        add("repo", "Ver repositorio en GitHub", "View GitHub repository");
        add("helpTitle", "De la foto al último punto", "From photo to final stitch");
        add("helpIntro", "No necesitas saber matemáticas ni procesamiento de imágenes.", "You do not need mathematics or image-processing knowledge.");
        add("helpTips", "Consejos para una mejor foto", "Tips for a better photo");
        add("helpTipText", "Usa luz uniforme, evita sombras fuertes y separa las lanas de un fondo liso. Para más detalle, aumenta los píxeles; para una pieza pequeña, redúcelos.", "Use even light, avoid strong shadows and separate yarn from a plain background. Use more pixels for detail and fewer for a small piece.");
        add("error", "Algo no salió bien", "Something went wrong"); add("requiredImages", "Añade las dos imágenes para continuar.", "Add both images to continue.");
        add("requiredPalette", "Extrae la paleta antes de continuar.", "Extract the palette before continuing.");
        add("requiredName", "Escribe un nombre para el proyecto.", "Enter a project name.");
        add("capacityError", "La suma de los máximos debe cubrir todos los píxeles del patrón.", "The combined maximums must cover every pattern pixel.");
        add("cameraError", "No pudimos abrir la cámara. Revisa el permiso o elige una imagen de la galería.", "Could not open the camera. Check permission or choose a gallery image.");
        add("originalCode", "Algoritmo original incluido en la APK y ejecutado en tu dispositivo.", "Original algorithm bundled in the APK and run on your device.");
        add("noResults", "Nada por aquí todavía.", "Nothing here yet."); add("open", "Abrir", "Open");
        add("saved", "Guardado localmente", "Saved locally"); add("copyReady", "Copia editable creada", "Editable copy created");
        add("nameSaved", "Nombre actualizado", "Name updated"); add("stepSaved", "Paso y fecha guardados", "Step and date saved");
        add("installed", "Aplicación Android nativa · sin conexión", "Native Android app · offline");
    }
}
