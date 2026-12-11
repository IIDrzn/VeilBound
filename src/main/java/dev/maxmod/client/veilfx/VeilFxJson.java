package dev.maxmod.client.veilfx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonNull;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.HashSet;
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
        JsonObject root = object(parse(json), "root");
        fields(root, "id", "schema_version", "duration_ticks", "looping", "nodes");
        JsonArray nodes = array(required(root, "nodes"), "nodes");
        if (nodes.size() < 1 || nodes.size() > MAX_NODES) throw new IllegalArgumentException("Invalid node count");
        List<Node> decoded = new ArrayList<>(nodes.size());
        for (JsonElement element : nodes) decoded.add(node(object(element, "node")));
        return new VeilFxGraph(string(root, "id"), integer(root, "schema_version"),
                integer(root, "duration_ticks"), bool(root, "looping"), decoded);
    }

    /** Bound nesting and reject duplicate fields before constructing the tree. */
    private static JsonElement parse(String json) {
        try (JsonReader reader = new JsonReader(new StringReader(json))) {
            JsonElement value = read(reader, 0);
            if (reader.peek() != JsonToken.END_DOCUMENT) throw new IllegalArgumentException("Trailing graph content");
            return value;
        } catch (IOException | IllegalStateException ex) {
            throw new IllegalArgumentException("Malformed graph JSON", ex);
        }
    }

    private static JsonElement read(JsonReader reader, int depth) throws IOException {
        if (depth > 16) throw new IllegalArgumentException("Graph JSON nesting exceeds limit");
        return switch (reader.peek()) {
            case BEGIN_OBJECT -> {
                JsonObject object = new JsonObject();
                Set<String> names = new HashSet<>();
                reader.beginObject();
                while (reader.hasNext()) {
                    String name = reader.nextName();
                    if (!names.add(name)) throw new IllegalArgumentException("Duplicate graph field: " + name);
                    object.add(name, read(reader, depth + 1));
                }
                reader.endObject();
                yield object;
            }
            case BEGIN_ARRAY -> {
                JsonArray array = new JsonArray();
                reader.beginArray();
                while (reader.hasNext()) {
                    if (array.size() >= 256) throw new IllegalArgumentException("Graph array exceeds limit");
                    array.add(read(reader, depth + 1));
                }
                reader.endArray();
                yield array;
            }
            case STRING -> new JsonPrimitive(reader.nextString());
            case NUMBER -> new JsonPrimitive(new BigDecimal(reader.nextString()));
            case BOOLEAN -> new JsonPrimitive(reader.nextBoolean());
            case NULL -> { reader.nextNull(); yield JsonNull.INSTANCE; }
            default -> throw new IllegalArgumentException("Unexpected JSON token: " + reader.peek());
        };
    }

    private static Node node(JsonObject value) {
        fields(value, "id", "parent", "renderer", "attachment", "orientation", "material",
                "width", "height", "depth", "opacity", "emissive_multiplier", "frame_count",
                "frames_per_tick", "max_particles", "spatial", "asset", "emitter", "window");
        String parent = value.has("parent") && !value.get("parent").isJsonNull() ? string(value, "parent") : null;
        Material material = value.has("material") && !value.get("material").isJsonNull()
                ? material(object(value.get("material"), "material")) : null;
        return new Node(string(value, "id"), parent, kind(Renderer.class, string(value, "renderer")),
                kind(Attachment.class, string(value, "attachment")), kind(Orientation.class, string(value, "orientation")),
                material, curve(value, "width"), curve(value, "height"), curve(value, "depth"),
                curve(value, "opacity"), curve(value, "emissive_multiplier"), integer(value, "frame_count"),
                number(value, "frames_per_tick"), integer(value, "max_particles"),
                value.has("spatial") ? spatial(object(required(value,"spatial"),"spatial")) : Spatial.IDENTITY,
                value.has("asset") ? asset(object(required(value,"asset"),"asset")) : null,
                value.has("emitter")?emitter(object(required(value,"emitter"),"emitter")):null,
                value.has("window")?window(object(required(value,"window"),"window")):Window.ALWAYS);
    }

    private static Emitter emitter(JsonObject v){
        fields(v,"rate","burst","lifetime","radius","speed","motion");
        return new Emitter(integer(v,"rate"),integer(v,"burst"),integer(v,"lifetime"),number(v,"radius"),number(v,"speed"),kind(Motion.class,string(v,"motion")));
    }
    private static Window window(JsonObject v){
        fields(v,"start","end");return new Window(number(v,"start"),number(v,"end"));
    }
    private static Spatial spatial(JsonObject v) {
        fields(v,"x","y","z","yaw","pitch","roll");
        return new Spatial(number(v,"x"),number(v,"y"),number(v,"z"),number(v,"yaw"),number(v,"pitch"),number(v,"roll"));
    }

    private static Asset asset(JsonObject v) {
        fields(v,"texture","shape","columns","rows","frame_width","frame_height","rgb");
        return new Asset(string(v,"texture"),kind(Shape.class,string(v,"shape")),integer(v,"columns"),integer(v,"rows"),
                integer(v,"frame_width"),integer(v,"frame_height"),integer(v,"rgb"));
    }

    private static Material material(JsonObject value) {
        fields(value, "id", "blend", "emissivity", "bloom", "bloom_radius", "depth_test", "depth_write", "parallax", "distortion");
        return new Material(string(value, "id"), kind(Blend.class, string(value, "blend")),
                number(value, "emissivity"), number(value, "bloom"), number(value, "bloom_radius"),
                bool(value, "depth_test"), bool(value, "depth_write"),
                value.has("parallax")?number(value,"parallax"):0,
                value.has("distortion")?number(value,"distortion"):0);
    }

    private static Curve curve(JsonObject value, String name) {
        JsonElement raw = required(value, name);
        if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isNumber()) return Curve.constant(number(value, name));
        Interpolation interpolation=Interpolation.LINEAR;
        if(raw.isJsonObject()){
            var definition=raw.getAsJsonObject();fields(definition,"interpolation","keys");
            interpolation=kind(Interpolation.class,string(definition,"interpolation"));raw=required(definition,"keys");
        }
        JsonArray array = array(raw, name);
        if (array.size() < 1 || array.size() > 128) throw new IllegalArgumentException("Invalid curve length: " + name);
        List<Key> keys = new ArrayList<>(array.size());
        for (JsonElement item : array) {
            JsonObject key = object(item, name);
            fields(key, "time", "value");
            keys.add(new Key(number(key, "time"), number(key, "value")));
        }
        return new Curve(keys,interpolation);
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
