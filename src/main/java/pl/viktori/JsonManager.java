package pl.viktori;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class JsonManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME_OLD = "portal_exits.json";
    private static final String FILE_NAME = "viktori_portals.json";

    public static void save(MinecraftServer server) {
        Path path = getPath(FILE_NAME, server);
        Set<String> data = PortalExitMap.INSTANCE.mapToStringSet();

        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load(MinecraftServer server) {
        Path path = getPath(FILE_NAME, server);
        if (!Files.exists(path)) {
            path = getPath(FILE_NAME_OLD, server);
            if (!Files.exists(path)) {
                return;
            }
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            Type setType = new TypeToken<HashSet<String>>(){}.getType();
            Set<String> loadedData = GSON.fromJson(reader, setType);

            PortalExitMap.INSTANCE.mapFromStringSet(loadedData);
            System.out.println("Loaded ViktoriPortals from file, size: " + loadedData.size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Path getPath(String filename, MinecraftServer server) {
        return server.getRunDirectory().resolve(filename);
    }
}