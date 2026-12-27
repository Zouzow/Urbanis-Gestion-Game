package com.urbanis.storage;

import com.badlogic.gdx.files.FileHandle;
import com.urbanis.model.GameSave;
import com.urbanis.model.SavedElement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

/**
 * Unit tests for {@link SaveFile} using temporary files outside {@code assets/}.
 */
class SaveFileTest {
    @TempDir
    Path tempDir;

    @Test
    void aWrittenSaveIsReadBackIdentical() {
        FileHandle handle = new FileHandle(tempDir.resolve("save.json").toFile());
        SaveFile saveFile = new SaveFile(handle);
        Assertions.assertFalse(saveFile.exists());

        List<SavedElement> elements = List.of(
            new SavedElement(5, 9, "CONCRETE"),
            new SavedElement(5, 9, "HOUSE"),
            new SavedElement(2, 3, "ROAD")
        );
        GameSave original = new GameSave(1250, 0.5f, elements);

        saveFile.write(original);
        Assertions.assertTrue(saveFile.exists());

        GameSave loaded = saveFile.read();
        Assertions.assertEquals(original.getBalance(), loaded.getBalance());
        Assertions.assertEquals(original.getTimeSinceLastIncome(), loaded.getTimeSinceLastIncome(), 0.001f);
        Assertions.assertEquals(elements.size(), loaded.getElements().size());
        for (int i = 0; i < elements.size(); i++) {
            Assertions.assertEquals(elements.get(i).getX(), loaded.getElements().get(i).getX());
            Assertions.assertEquals(elements.get(i).getY(), loaded.getElements().get(i).getY());
            Assertions.assertEquals(elements.get(i).getId(), loaded.getElements().get(i).getId());
        }
    }

    @Test
    void aSaveWrittenByHandIsRead() {
        FileHandle handle = new FileHandle(tempDir.resolve("manual.json").toFile());
        handle.writeString(
            "{\"balance\": 420, \"timeSinceLastIncome\": 1.25, \"elements\": ["
                + "{\"x\": 1, \"y\": 2, \"id\": \"BRIDGE\"},"
                + "{\"x\": 1, \"y\": 2, \"id\": \"PORT\"}"
                + "]}",
            false,
            "UTF-8"
        );
        SaveFile saveFile = new SaveFile(handle);

        GameSave loaded = saveFile.read();
        Assertions.assertEquals(420, loaded.getBalance());
        Assertions.assertEquals(1.25f, loaded.getTimeSinceLastIncome(), 0.001f);
        Assertions.assertEquals(2, loaded.getElements().size());
        Assertions.assertEquals("BRIDGE", loaded.getElements().get(0).getId());
        Assertions.assertEquals("PORT", loaded.getElements().get(1).getId());
    }

    @Test
    void aDamagedSaveIsRefusedWithAMessage() {
        List<String> invalidContents = List.of(
            "",
            "hello",
            "{\"balance\": 100, \"timeSinceLastIncome\": 0.5",
            "{\"timeSinceLastIncome\": 0.5, \"elements\": []}",
            "{\"balance\": -1, \"timeSinceLastIncome\": 0.5, \"elements\": []}",
            "{\"balance\": \"100\", \"timeSinceLastIncome\": 0.5, \"elements\": []}",
            "{\"balance\": null, \"timeSinceLastIncome\": 0.5, \"elements\": []}",
            "{\"balance\": 100, \"timeSinceLastIncome\": 0.5, \"elements\": [{\"x\": 1, \"y\": 2, \"id\": null}]}",
            "{\"balance\": 100, \"timeSinceLastIncome\": 0.5, \"elements\": null}"
        );

        int index = 0;
        for (String content : invalidContents) {
            FileHandle handle = new FileHandle(tempDir.resolve("invalid_" + index + ".json").toFile());
            handle.writeString(content, false, "UTF-8");
            SaveFile saveFile = new SaveFile(handle);

            IllegalArgumentException error = Assertions.assertThrows(
                IllegalArgumentException.class,
                saveFile::read
            );
            Assertions.assertTrue(error.getMessage().startsWith("The saved game cannot be read"));
            index++;
        }
    }

    @Test
    void aFileThatCannotBeWrittenIsReported() {
        Path blockingFile = tempDir.resolve("not_a_dir");
        FileHandle blocker = new FileHandle(blockingFile.toFile());
        blocker.writeString("block", false, "UTF-8");

        FileHandle impossibleTarget = new FileHandle(blockingFile.resolve("save.json").toFile());
        SaveFile saveFile = new SaveFile(impossibleTarget);
        GameSave save = new GameSave(100, 0f, List.of());

        IllegalStateException error = Assertions.assertThrows(
            IllegalStateException.class,
            () -> saveFile.write(save)
        );
        Assertions.assertTrue(error.getMessage().contains(impossibleTarget.path()));
    }
}
