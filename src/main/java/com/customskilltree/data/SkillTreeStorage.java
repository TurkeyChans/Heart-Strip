package com.customskilltree.data;

import com.customskilltree.CustomSkillTreeMod;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SkillTreeStorage {
    private static SkillTreeData current = SkillTreeData.createDefault();

    private SkillTreeStorage() {}

    public static Path getFilePath() {
        return FMLPaths.CONFIGDIR.get().resolve(CustomSkillTreeMod.MOD_ID).resolve("trees.json");
    }

    public static SkillTreeData get() {
        return current;
    }

    public static SkillTreeData loadOrCreate() {
        Path path = getFilePath();
        try {
            if (Files.exists(path)) {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                SkillTreeData loaded = SkillTreeData.fromJson(json);
                current = loaded;
                CustomSkillTreeMod.LOGGER.info("Loaded {} skill nodes from {}", loaded.nodes.size(), path);
                return current;
            }
            SkillTreeData defaults = SkillTreeData.createDefault();
            save(defaults);
            CustomSkillTreeMod.LOGGER.info("Created starter skill tree at {}", path);
            return current;
        } catch (Exception e) {
            CustomSkillTreeMod.LOGGER.error("Failed to load skill tree from {}, using defaults", path, e);
            current = SkillTreeData.createDefault();
            return current;
        }
    }

    public static boolean save(SkillTreeData data) {
        data.validate();
        Path path = getFilePath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, data.toJson(), StandardCharsets.UTF_8);
            current = data.copy();
            return true;
        } catch (IOException e) {
            CustomSkillTreeMod.LOGGER.error("Failed to save skill tree to {}", path, e);
            return false;
        }
    }
}
