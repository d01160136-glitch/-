package ee.c90;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Which skin (1..90) is equipped in each category. 0 or missing means none. */
public final class Data {
    public static final String[] IDS = {"sword","mace","pearl","apple","gapple","carrot","chorus","totem","xp","wings"};
    public static final String[] NAMES = {"Мечи","Булавы","Жемчуг","Яблоки","Чарки","Морковь","Хорус","Талисманы","Опыт","Крылья"};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("c90.json");
    private static final Map<String, Integer> equipped = new HashMap<>();

    public static int get(String category) { return equipped.getOrDefault(category, 0); }

    public static void toggle(String category, int number) {
        equipped.put(category, get(category) == number ? 0 : number);
        try { Files.writeString(FILE, new Gson().toJson(equipped)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Map<?, ?> saved = new Gson().fromJson(Files.readString(FILE), Map.class);
            saved.forEach((k, v) -> equipped.put((String) k, ((Number) v).intValue()));
        } catch (Exception e) { e.printStackTrace(); }
    }
}
