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
        if (nodes.size() < 1 || nodes.size() > MAX_NODES+4) throw new IllegalArgumentException("Invalid node count");
        List<Node> decoded = new ArrayList<>(nodes.size());
        for (JsonElement element : nodes) decoded.add(node(object(element, "node")));
        return new VeilFxGraph(string(root, "id"), integer(root, "schema_version"),
                integer(root, "duration_ticks"), bool(root, "looping"), decoded);
    }

    /** Canonical resource-format export, round-trippable with the strict decoder. */
    public static String encode(VeilFxGraph graph){
        var root=new JsonObject();
        root.addProperty("id",graph.id());root.addProperty("schema_version",graph.schemaVersion());
        root.addProperty("duration_ticks",graph.durationTicks());root.addProperty("looping",graph.looping());
        var nodes=new JsonArray();
        for(Node n:graph.nodes()){
            var o=new JsonObject();
            o.addProperty("id",n.id());if(n.parent()!=null)o.addProperty("parent",n.parent());
            o.addProperty("renderer",lower(n.renderer()));o.addProperty("attachment",lower(n.attachment()));
            o.addProperty("orientation",lower(n.orientation()));
            o.add("width",writeCurve(n.width()));o.add("height",writeCurve(n.height()));o.add("depth",writeCurve(n.depth()));
            o.add("opacity",writeCurve(n.opacity()));o.add("emissive_multiplier",writeCurve(n.emissiveMultiplier()));
            o.addProperty("frame_count",n.frameCount());o.addProperty("frames_per_tick",n.framesPerTick());
            o.addProperty("max_particles",n.maxParticles());
            var s=n.spatial();var spatial=new JsonObject();
            spatial.addProperty("x",s.x());spatial.addProperty("y",s.y());spatial.addProperty("z",s.z());
            spatial.addProperty("yaw",s.yaw());spatial.addProperty("pitch",s.pitch());spatial.addProperty("roll",s.roll());o.add("spatial",spatial);
            var w=new JsonObject();w.addProperty("start",n.window().start());w.addProperty("end",n.window().end());o.add("window",w);
            if(n.material()!=null){
                var m=n.material();var v=new JsonObject();v.addProperty("id",m.id());v.addProperty("blend",lower(m.blend()));
                v.addProperty("emissivity",m.emissivity());v.addProperty("bloom",m.bloom());v.addProperty("bloom_radius",m.bloomRadius());
                v.addProperty("depth_test",m.depthTest());v.addProperty("depth_write",m.depthWrite());
                v.addProperty("parallax",m.parallax());v.addProperty("distortion",m.distortion());o.add("material",v);
            }
            if(n.asset()!=null){
                var a=n.asset();var v=new JsonObject();v.addProperty("texture",a.texture());v.addProperty("shape",lower(a.shape()));
                v.addProperty("columns",a.columns());v.addProperty("rows",a.rows());v.addProperty("frame_width",a.frameWidth());
                v.addProperty("frame_height",a.frameHeight());v.addProperty("rgb",a.rgb());o.add("asset",v);
            }
            if(n.emitter()!=null){
                var e=n.emitter();var v=new JsonObject();v.addProperty("rate",e.rate());v.addProperty("burst",e.burst());
                v.addProperty("lifetime",e.lifetime());v.addProperty("radius",e.radius());v.addProperty("speed",e.speed());
                v.addProperty("motion",lower(e.motion()));v.addProperty("simulation",lower(e.simulation()));o.add("emitter",v);
            }
            if(!n.nativeLook().equals(NativeLook.INHERIT)){var a=n.nativeLook();var v=new JsonObject();v.addProperty("rgb",a.rgb());v.addProperty("strength",a.strength());v.addProperty("reach",a.reach());v.addProperty("thickness",a.thickness());v.addProperty("count",a.count());v.addProperty("expansion",a.expansion());o.add("native_look",v);}
            if(!n.enabled())o.addProperty("enabled",false);
            if(!n.spatialCurves().isEmpty()){var curves=new JsonObject();for(var axis:SpatialAxis.values())if(n.spatialCurves().containsKey(axis))curves.add(lower(axis),writeCurve(n.spatialCurves().get(axis)));o.add("spatial_curves",curves);}
            nodes.add(o);
        }
        root.add("nodes",nodes);
        return new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root)+"\n";
    }
    private static String lower(Enum<?> value){return value.name().toLowerCase(Locale.ROOT);}
    private static JsonElement writeCurve(Curve curve){
        var o=new JsonObject();o.addProperty("interpolation",lower(curve.interpolation()));var keys=new JsonArray();
        for(Key k:curve.keys()){var v=new JsonObject();v.addProperty("time",k.time());v.addProperty("value",k.value());keys.add(v);}
        o.add("keys",keys);return o;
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
                "frames_per_tick", "max_particles", "spatial", "asset", "emitter", "window","native_look","enabled","spatial_curves");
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
                value.has("window")?window(object(required(value,"window"),"window")):Window.ALWAYS,
                value.has("native_look")?nativeLook(object(required(value,"native_look"),"native_look")):NativeLook.INHERIT,
                !value.has("enabled")||bool(value,"enabled"),value.has("spatial_curves")?spatialCurves(object(required(value,"spatial_curves"),"spatial_curves")):java.util.Map.of());
    }

    private static java.util.Map<SpatialAxis,Curve> spatialCurves(JsonObject v){
        var result=new java.util.EnumMap<SpatialAxis,Curve>(SpatialAxis.class);
        for(var entry:v.entrySet()){var axis=kind(SpatialAxis.class,entry.getKey());if(result.putIfAbsent(axis,curve(v,entry.getKey()))!=null)throw new IllegalArgumentException("Duplicate spatial axis");}
        return result;
    }
    private static NativeLook nativeLook(JsonObject v){fields(v,"rgb","strength","reach","thickness","count","expansion");return new NativeLook(integer(v,"rgb"),number(v,"strength"),number(v,"reach"),number(v,"thickness"),integer(v,"count"),number(v,"expansion"));}
    private static Emitter emitter(JsonObject v){
        fields(v,"rate","burst","lifetime","radius","speed","motion","simulation");
        return new Emitter(integer(v,"rate"),integer(v,"burst"),integer(v,"lifetime"),number(v,"radius"),number(v,"speed"),kind(Motion.class,string(v,"motion")),v.has("simulation")?kind(Simulation.class,string(v,"simulation")):Simulation.LOCAL);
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
