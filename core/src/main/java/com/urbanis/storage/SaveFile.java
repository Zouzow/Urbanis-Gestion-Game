package com.urbanis.storage;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.SerializationException;
import com.urbanis.model.GameSave;
import com.urbanis.model.SavedElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reads and writes a {@link GameSave} in JSON format using a LibGDX {@link FileHandle}.
 * <p>
 * This class only translates between {@link GameSave} and JSON; it knows no game rules
 * and does not choose the file path itself.
 */
public final class SaveFile {
    private final FileHandle file;

    /**
     * Creates a save file wrapper around the given LibGDX file handle.
     *
     * @param file target file for saving and loading
     * @throws NullPointerException if {@code file} is {@code null}
     */
    public SaveFile(FileHandle file) {
        this.file = Objects.requireNonNull(file, "file must not be null");
    }

    /**
     * Tells whether the save file currently exists.
     *
     * @return {@code true} if the file exists
     */
    public boolean exists() {
        return file.exists();
    }

    /**
     * Writes the given save in UTF-8 JSON format, replacing any previous content.
     *
     * @param save the game state to write
     * @throws NullPointerException  if {@code save} is {@code null}
     * @throws IllegalStateException if the file cannot be written, including its path in the message
     */
    public void write(GameSave save) {
        Objects.requireNonNull(save, "save must not be null");
        JsonValue root = new JsonValue(JsonValue.ValueType.object);
        root.addChild("balance", new JsonValue(save.getBalance()));
        root.addChild("timeSinceLastIncome", new JsonValue(save.getTimeSinceLastIncome()));

        JsonValue elementsArray = new JsonValue(JsonValue.ValueType.array);
        // Keep the exact order so infrastructure is restored before elements that depend on it.
        for (SavedElement element : save.getElements()) {
            JsonValue entry = new JsonValue(JsonValue.ValueType.object);
            entry.addChild("x", new JsonValue(element.getX()));
            entry.addChild("y", new JsonValue(element.getY()));
            entry.addChild("id", new JsonValue(element.getId()));
            elementsArray.addChild(entry);
        }
        root.addChild("elements", elementsArray);

        String content = root.prettyPrint(JsonWriter.OutputType.json, 2);
        try {
            file.writeString(content, false, "UTF-8");
        } catch (GdxRuntimeException | SerializationException | IllegalArgumentException | IllegalStateException error) {
            throw new IllegalStateException("Cannot write save file: " + file.path(), error);
        }
    }

    /**
     * Reads and validates a {@link GameSave} from the file.
     *
     * @return the restored game save
     * @throws IllegalArgumentException if the file is missing, empty, or malformed; the message starts
     *                                  with {@code "The saved game cannot be read"}
     */
    public GameSave read() {
        try {
            String content = file.readString("UTF-8");
            JsonValue root = new JsonReader().parse(content);
            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("Save content must be a JSON object.");
            }
            if (!root.has("balance") || !root.has("timeSinceLastIncome") || !root.has("elements")) {
                throw new IllegalArgumentException("Missing required save fields.");
            }

            JsonValue balanceNode = root.get("balance");
            JsonValue timeNode = root.get("timeSinceLastIncome");
            JsonValue elementsNode = root.get("elements");

            if (!balanceNode.isNumber() || balanceNode.isString()) {
                throw new IllegalArgumentException("Field 'balance' must be an integer.");
            }
            if (!timeNode.isNumber() || timeNode.isString()) {
                throw new IllegalArgumentException("Field 'timeSinceLastIncome' must be a number.");
            }
            if (!elementsNode.isArray()) {
                throw new IllegalArgumentException("Field 'elements' must be an array.");
            }
            
            int balance = balanceNode.asInt();
            float timeSinceLastIncome = timeNode.asFloat();
            List<SavedElement> elements = new ArrayList<>();

            for (JsonValue entry = elementsNode.child; entry != null; entry = entry.next) {
                if (!entry.isObject()) {
                    throw new IllegalArgumentException("Each saved element must be a JSON object.");
                }
                if (!entry.has("x") || !entry.has("y") || !entry.has("id")) {
                    throw new IllegalArgumentException("Saved element is missing x, y, or id.");
                }
                JsonValue xNode = entry.get("x");
                JsonValue yNode = entry.get("y");
                JsonValue idNode = entry.get("id");
                if (!xNode.isNumber() || xNode.isString() || !yNode.isNumber() || yNode.isString()) {
                    throw new IllegalArgumentException("Saved element coordinates must be integers.");
                }
                if (!idNode.isString()) {
                    throw new IllegalArgumentException("Saved element id must be a string.");
                }
                elements.add(new SavedElement(xNode.asInt(), yNode.asInt(), idNode.asString()));
            }

            return new GameSave(balance, timeSinceLastIncome, elements);
        } catch (GdxRuntimeException | SerializationException | IllegalArgumentException | IllegalStateException error) {
            throw new IllegalArgumentException("The saved game cannot be read: " + error.getMessage(), error);
        }
    }
}