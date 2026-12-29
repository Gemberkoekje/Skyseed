package dev.gemberkoekje.skyseed.gametest;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.worldgen.structure.DevStructureGenerator;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Are the committed buildings still what the code makes? The game loads the {@code .nbt} files, and the generator never
 * overwrites one, so a change in a {@code *Templates.java} does nothing until its files are deleted and written again.
 * Only on 1.21.1, because that version writes the files.
 */
@GameTestHolder(Skyseed.MODID)
@PrefixGameTestTemplate(false)
public final class StructureFileTests {
    private static final int BLOCKS_SHOWN = 3;

    private StructureFileTests() {}

    @GameTest(template = "gametest/region")
    public static void structureFilesMatchTheirCode(GameTestHelper helper) throws IOException {
        final Path committed = Path.of(System.getProperty("skyseed.structureDir"));
        final Path fresh = Files.createTempDirectory("skyseed-structures");
        try {
            DevStructureGenerator.generateInto(fresh);
            final Set<String> made = files(fresh);
            final Set<String> ours = files(committed);
            final List<String> wrong = new ArrayList<>();
            for (final String file : made) {
                final String difference = ours.contains(file)
                        ? difference(read(committed.resolve(file)), read(fresh.resolve(file)))
                        : "is missing";
                if (!difference.isEmpty()) {
                    wrong.add(file + " " + difference);
                }
            }
            ours.stream().filter(file -> !made.contains(file)).forEach(file -> wrong.add(file + " isn't made by any code"));
            wrong.forEach(line -> Skyseed.LOGGER.error("[skyseed] structure file {}", line));
            helper.assertTrue(!made.isEmpty(), "the generator wrote nothing");
            helper.assertTrue(wrong.isEmpty(), wrong.size() + " structure files don't match their code. Delete them and run "
                    + ":1.21.1:runGameTestServer to write them again: " + wrong);
            helper.succeed();
        } finally {
            try (Stream<Path> all = Files.walk(fresh)) {
                for (final Path path : all.sorted(java.util.Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    private static Set<String> files(Path folder) throws IOException {
        try (Stream<Path> all = Files.walk(folder)) {
            return all.filter(p -> p.toString().endsWith(".nbt")).map(p -> folder.relativize(p).toString().replace('\\', '/'))
                    .collect(Collectors.toCollection(TreeSet::new));
        }
    }

    private static CompoundTag read(Path file) throws IOException {
        return NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
    }

    /** What differs, or nothing. Two files that list the same blocks in another order are the same building. */
    private static String difference(CompoundTag committed, CompoundTag fresh) {
        if (committed.getInt("DataVersion") != fresh.getInt("DataVersion")) {
            return "was written by another Minecraft version";
        }
        if (!committed.get("size").equals(fresh.get("size"))) {
            return "has another size: " + committed.get("size") + ", the code makes " + fresh.get("size");
        }
        final Map<String, String> ours = blocks(committed);
        final Map<String, String> theirs = blocks(fresh);
        final Set<String> places = new TreeSet<>(ours.keySet());
        places.addAll(theirs.keySet());
        final List<String> other = places.stream().filter(p -> !ours.getOrDefault(p, "").equals(theirs.getOrDefault(p, "")))
                .map(p -> p + " is " + ours.getOrDefault(p, "empty") + ", the code makes " + theirs.getOrDefault(p, "empty")).toList();
        if (!other.isEmpty()) {
            return "has " + other.size() + " other blocks, such as " + String.join("; ", other.subList(0, Math.min(BLOCKS_SHOWN, other.size())));
        }
        return entities(committed).equals(entities(fresh)) ? "" : "has other entities";
    }

    private static Map<String, String> blocks(CompoundTag file) {
        final ListTag palette = file.getList("palette", Tag.TAG_COMPOUND);
        final Map<String, String> blocks = new HashMap<>();
        for (final Tag tag : file.getList("blocks", Tag.TAG_COMPOUND)) {
            final CompoundTag block = (CompoundTag) tag;
            blocks.put(block.get("pos").toString(), palette.getCompound(block.getInt("state")) + (block.contains("nbt") ? " " + block.get("nbt") : ""));
        }
        return blocks;
    }

    private static Set<String> entities(CompoundTag file) {
        return file.getList("entities", Tag.TAG_COMPOUND).stream().map(Tag::toString).collect(Collectors.toCollection(TreeSet::new));
    }
}
