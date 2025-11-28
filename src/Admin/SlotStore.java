
package Admin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SlotStore {

    private static final String FILE_NAME = "slots.json";
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public List<Slot> loadOrInit() {
        File f = new File(FILE_NAME);
        if (!f.exists()) {
            List<Slot> initial = generate20Slots();
            save(initial);
            return initial;
        }
        try (Reader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<List<Slot>>(){}.getType();
            List<Slot> slots = gson.fromJson(r, type);
            if (slots == null || slots.isEmpty()) {
                slots = generate20Slots();
                save(slots);
            }
            return slots;
        } catch (IOException e) {
            e.printStackTrace();
            List<Slot> fallback = generate20Slots();
            save(fallback);
            return fallback;
        }
    }

    public void save(List<Slot> slots) {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(FILE_NAME), StandardCharsets.UTF_8)) {
            gson.toJson(slots, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<Slot> generate20Slots() {
        List<Slot> list = new ArrayList<>();
        // A01..A20, 4 rows × 5 cols
        for (int i = 1; i <= 20; i++) {
            list.add(new Slot(String.format("A%02d", i)));
        }
        return list;
    }

    public Optional<Slot> findById(List<Slot> slots, String id) {
        return slots.stream().filter(s -> Objects.equals(s.id, id)).findFirst();
    }
}
