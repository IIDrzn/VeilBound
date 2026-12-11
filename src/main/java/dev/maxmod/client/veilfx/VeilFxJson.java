package dev.maxmod.client.veilfx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** Version-one asset decoder. Resource discovery and actual reload event wiring belong to the client adapter. */
public final class VeilFxJson {
    private static final int MAX_JSON_CHARS = 262144;
    private VeilFxJson() {}

    /** Decode all supplied resource texts before publishing anything. */
    public static void reload(VeilFxRuntime runtime, Collection<String> resources) {
        if (resources.size() > VeilFxRuntime.MAX_GRAPHS) throw new IllegalArgumentException("Too many graphs");
        List<VeilFxGraph> graphs = new ArrayList<>(resources.size());
        for (String resource : resources) graphs.add(decode(resource));
        runtime.publish(graphs);
    }

    public static VeilFxGraph decode(String json) {
        if (json == null || json.length() > MAX_JSON_CHARS) throw new IllegalArgumentException("Invalid graph resource length");
        JsonObject root = object(JsonParser.parseString(json), "root");
        fields(root, "id", "schema_version", "duration_ticks", "looping", "nodes");
        JsonArray nodes = array(required(root, "nodes"), "nodes");
        if (nodes.size() < 1 || nodes.size() > MAX_NODES) throw new IllegalArgumentException("Invalid node count");
        List<Node> decoded = new ArrayList<>(nodes.size());
        for (JsonElement element : nodes) decoded.add(node(object(element, "node")));
        return new VeilFxGraph(string(root, "id"), integer(root, "schema_version"),
                integer(root, "duration_ticks"), bool(root, "looping"), decoded);
    }

    private static Node node(JsonObject value) {
        fields(value, "id", "parent", "renderer", "attachment", "orientation", "material",
                "width", "height", "depth", "opacity", "emissive_multiplier", "frame_count",
                "frames_per_tick", "max_particles");
        String parent = value.has("parent") && !value.get("parent").isJsonNull() ? string(value, "parent") : null;
        Material material = value.has("material") && !value.get("material").isJsonNull()
                ? material(object(value.get("material"), "material")) : null;
        return new Node(string(value, "id"), parent, kind(Renderer.class, string(value, "renderer")),
                kind(Attachment.class, string(value, "attachment")), kind(Orientation.class, string(value, "orientation")),
                material, curve(value, "width"), curve(value, "height"), curve(value, "depth"),
                curve(value, "opacity"), curve(value, "emissive_multiplier"), integer(value, "frame_count"),
                number(value, "frames_per_tick"), integer(value, "max_particles"));
    }

    private static Material material(JsonObject value) {
        fields(value, "id", "blend", "emissivity", "bloom", "bloom_radius", "depth_test", "depth_write");
        return new Material(string(value, "id"), kind(Blend.class, string(value, "blend")),
                number(value, "emissivity"), number(value, "bloom"), number(value, "bloom_radius"),
                bool(value, "depth_test"), bool(value, "depth_write"));
    }

    private static Curve curve(JsonObject value, String name) {
        JsonElement raw = required(value, name);
        if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isNumber()) return Curve.constant(number(value, name));
        JsonArray array = array(raw, name);
        if (array.size() < 1 || array.size() > 128) throw new IllegalArgumentException("Invalid curve length: " + name);
        List<Key> keys = new ArrayList<>(array.size());
        for (JsonElement item : array) {
            JsonObject key = object(item, name);
            fields(key, "time", "value");
            keys.add(new Key(number(key, "time"), number(key, "value")));
        }
        return new Curve(keys);
    }

    private static void fields(JsonObject value, String... names) {
        Set<String> allowed = Set.of(names);
        for (String key : value.keySet())
            if (!allowed.contains(key)) throw new IllegalArgumentException("Unknown graph field: " + key);
    }

    private static JsonElement required(JsonObject value, String name) {
        JsonElement result = value.get(name);
        if (result == null || result.isJsonNull()) throw new IllegalArgumentException("Missing field: " + name);
        return result;
    }

    private static JsonObject object(JsonElement value, String name) {
        if (!value.isJsonObject()) throw new IllegalArgumentException("Expected object: " + name);
        return value.getAsJsonObject();
    }

    private static JsonArray array(JsonElement value, String name) {
        if (!value.isJsonArray()) throw new IllegalArgumentException("Expected array: " + name);
        return value.getAsJsonArray();
    }

    private static JsonPrimitive primitive(JsonObject value, String name) {
        JsonElement raw = required(value, name);
        if (!raw.isJsonPrimitive()) throw new IllegalArgumentException("Expected primitive: " + name);
        return raw.getAsJsonPrimitive();
    }

    private static String string(JsonObject value, String name) {
        JsonPrimitive raw = primitive(value, name);
        if (!raw.isString()) throw new IllegalArgumentException("Expected string: " + name);
        return raw.getAsString();
    }

    private static boolean bool(JsonObject value, String name) {
        JsonPrimitive raw = primitive(value, name);
        if (!raw.isBoolean()) throw new IllegalArgumentException("Expected boolean: " + name);
        return raw.getAsBoolean();
    }

    private static double number(JsonObject value, String name) {
        JsonPrimitive raw = primitive(value, name);
        if (!raw.isNumber()) throw new IllegalArgumentException("Expected number: " + name);
        double result = raw.getAsDouble();
        finite(result, name);
        return result;
    }

    private static int integer(JsonObject value, String name) {
        JsonPrimitive raw = primitive(value, name);
        if (!raw.isNumber()) throw new IllegalArgumentException("Expected integer: " + name);
        try { return raw.getAsBigDecimal().intValueExact(); }
        catch (ArithmeticException ex) { throw new IllegalArgumentException("Invalid integer: " + name, ex); }
    }

    private static <T extends Enum<T>> T kind(Class<T> type, String value) {
        return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
    }
}
