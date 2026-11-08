package com.j3d.engine.scene.nodes;

import com.j3d.StaticConfig;
import com.j3d.StaticRefs;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.react.actions.Action;
import com.j3d.engine.react.actions.ConstructorAction;
import com.j3d.engine.react.actions.DirtyVoidAction;
import com.j3d.engine.react.actions.VoidAction;
import com.j3d.engine.react.events.EventEmitter;
import com.j3d.engine.react.events.EventListener;
import com.j3d.engine.react.events.EventPayload;
import com.j3d.engine.react.events.EventType;
import com.j3d.engine.scene.SceneManager;
import com.j3d.engine.scene.SceneObjectTags;
import com.j3d.engine.scene.nodes.geometry.GLine;
import com.j3d.engine.scene.nodes.geometry.GObject;
import com.j3d.engine.scene.nodes.geometry.GPoint;
import com.j3d.engine.scene.nodes.geometry.GTri;
import com.j3d.engine.scene.nodes.layer.Layer;
import com.j3d.gen.properties.Property;
import com.j3d.gen.settings.Settings;
import com.j3d.jaiva.EngineObject;
import com.j3d.jaiva.TypeConverter;
import com.j3d.jaiva.packs.getters.GettersPack;
import com.j3d.jaiva.packs.getters.J3DGetterException;
import com.j3d.storage.files.protocol.proj.PF1;
import com.j3d.storage.files.protocol.proj.ProjectFile;
import com.j3d.ui.dialog.Spinner;
import com.j3d.ui.engine.floating.tree.TreeNodeIdentity;
import com.j3d.ui.theme.J3DTheme;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.time.LocalTime;
import java.util.*;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A Thing, or more commonly in engine lingo, a mesh, is an {@link SceneObjectList}
 * which makes up an entire 3d object made of {@link GTri}s, {@link GPoint}s and {@link GLine}s.
 * <p>
 *     A Thing, can be transformed in any means necessary and is the only "object"
 *     which the user can actually interact with. They can interact with GObjects but a Thing
 *     is the first tangible <i>thing</i>. (pun intended)
 * </p>
 * <p>
 *     A Thing is the first user tangible object. So it naturally has to interact with
 *     the app in many different ways whther it be showing itself in the {@link javax.swing.JTree}
 *     or being written to a {@link ProjectFile}
 * </p>
 * @implSpec
 *     As a user tangible object, most operations return an {@link Action} which
 *     represent the transform or editing of the Thing and should be recorded to
 *     the history by the caller method otherwise the user cannot undo and redo
 *     said actions.
 * @author Lehlogonolo Poole
 * @see SceneObjectList
 * @see Vector3
 * @see Action
 */
public final class Thing implements SceneObjectList {

    /** The centroid of the Thing, calculated from the GPoints it contains. */
    private Vector3 centroid;

    /** The unique identifier for this Thing. */
    private UUID id;

    /**
     * The name of this Thing.
     */
    private String name = "Thing";

    private final ArrayList<Property<?, ?>> properties = new ArrayList<>();
    private final SceneObjectTags objectTags = new SceneObjectTags();

    /**
     * What the thing should do when it gets selected within the tree GUI
     */
    private final BiConsumer<Thing, DefaultMutableTreeNode>  onSelectCallback =
            (o, t) -> {
                if (this.isBg || this.hidden) return;
                StaticRefs.getLog().println(name + " thing was selected in the tree.");
                StaticRefs.throwIfNull(StaticRefs.getSceneManager()).select(this);
                StaticRefs.throwIfNull(StaticRefs.getMainPanel()).repaint();
            };

    /**
     * Gets the name of this Thing.
     * @return The name of this Thing.
     */
    @Override
    public String getName() {
        return name;
    }

    /** The master list of GObjects that compose this 3D Thing. */
    private final ArrayList<GObject> objects = new ArrayList<>();

    /** The list of points that compose this 3D Thing. */
    private final List<GPoint> points = new ArrayList<>();

    /**
     * Whether all triangles that get added to this Thing should be single sided or not.
     */
    private boolean solid = false;

    /** The parent layer of this Thing. */
    private Layer parent;

    /** A Flag set by the Thing itself to check whether its part of the background. if so it only draws the
     * axes and the background.
     */
    private boolean isBg = false;

    /**
     * Governed by {@link SceneObjectList}, whether this Thing is hidden or not.
     */
    private boolean hidden = false;
    /**
     * Governed by {@link SceneObjectList}, whether this Thing is for deletion or not.
     */
    private boolean forDeletion = false;

    /**
     * Required by {@link SceneObjectList}, The Tree Node Identity object defining this Thing
     * within the Tree GUI.
     */
    private TreeNodeIdentity<Thing> treeNodeIdentity;
    /**
     * Required by {@link SceneObjectList}, The actual tree node reference
     * for this Thing within the Tree GUI.
     */
    private DefaultMutableTreeNode treeNode;

    /**
     * Constructs a Thing.
     * @implSpec This is used by {@link PF1#readFile(String, String, Spinner)} during a project file read and should only be used in that case.
     * @param name The name of the Thing defined in the file.
     * @param id The ID of the Thing defined in the file.
     * @param hidden Whether the Thing is hidden or not.
     * @param l The parent layer of the Thing.
     * @return A Thing
     */
    public static Thing fromRaw(String name, String id, boolean hidden, Layer l) {
        Thing t = new Thing(l, name, false);
        t.setHidden(hidden);
        t.setId(UUID.fromString(id));
        return t;
    }

    /**
     * Sets this thing's unique identifier
     * @implSpec This is intended to be used when this is created from
     * file loading or anything where it hasnt had a UUID attached to it already.
     * Otherwise the UUID is treated as immutable.
     * @param uuid The new UUID
     * @see PF1#readFile(String, String, Spinner)
     */
    private void setId(UUID uuid) {
        this.id = uuid;
    }

    @Override
    public void invokeSwingHooks() {
        treeNodeIdentity = new TreeNodeIdentity<>(
                name, this, onSelectCallback
        );
        treeNode = StaticRefs.getLayerTree().addNode(parent.getTreeNode(), treeNodeIdentity);
        toggleSaved();
        addProps();
        SceneManager.history.add(
                new ConstructorAction() {
                    @Override
                    public void cleanup() throws Exception {
                        if (isForDeletion()) {
                            parent.remove(thing);
                            thing.instantDelete();
                        }
                    }

                    private final Thing thing = Thing.this;
                    @Override
                    public Void run() {
                        // will be called after undo, so we need to re-add the thing
                        setForDeletion(false);
                        thing.treeNode = StaticRefs.getLayerTree().addNode(parent.getTreeNode(), treeNodeIdentity);
                        objectsStream()
                                .filter(s -> s instanceof GTri)
                                .map(g -> (GTri)g)
                                .map(GTri::toRenderState)
                                .forEach(StaticRefs.throwIfNull(StaticRefs.getSceneManager()).getRenderer()::register);
                        return null;
                    }

                    @Override
                    public void undo() {
                        setForDeletion(true);
                        StaticRefs.getLayerTree().removeNode(thing.treeNode);
                    }

                    @Override
                    public String getDescription() {
                        return "Construct:Thing";
                    }

                    private final LocalTime now = LocalTime.now();
                    @Override
                    public LocalTime getTime() {
                        return now;
                    }
                }
        );
    }

    /**
     * Constructs a Thing.
     * @param l The parent layer of the Thing.
     * @param name The name of the Thing.
     * @param invokeSwingHooks Whether to run GUI related hooks
     */
    public Thing(Layer l, String name, boolean invokeSwingHooks) {
        toggleSaved();
        l = l == null ? StaticRefs.throwIfNull(StaticRefs.getSceneManager()).layers.get(1) : l;
        if (l.getName().equals(Layer.BACKGROUND_ID)) {
            isBg = true;
            final Thing thisInstance = this;
            Settings.sceneProperties.axisLength.attachListener(new EventListener() {
                @Override
                public <K> void onEvent(EventType event, EventPayload<K> properties) {
                    if (event != EventType.SETTING_CODE_UPDATED && event != EventType.SUPDATED)
                        return;

                    thisInstance.objects.clear();
                }
            });
        }
        l.add(this);
        this.name = name;
        id = UUID.randomUUID();
        if (isBg)
            return;
        // Add to history for undo/redo functionality
        parent = l;
        if (invokeSwingHooks)
            invokeSwingHooks();
    }

    /**
     * Constructs a Thing and runs GUI related hooks.
     *
     * @param l    The parent layer of the Thing.
     * @param name The name of the Thing.
     */
    public Thing(Layer l, String name) {
        this(l, name, true);
    }

    /**
     * Adds one or more GObjects to this Thing.
     * @param gObjects The GObjects to add.
     */
    @Contract("_ -> this")
    public Thing addObjs(@NotNull GObject ...gObjects) {
        toggleSaved();
        if (gObjects.length == 0) {
            return this;
        }
        Collections.addAll(objects, gObjects);
        calculateCentroid(gObjects);
        return this;
    }

    private void calculateCentroid(@NotNull GObject[] gObjects) {
        ArrayList<Vector3> pts = new ArrayList<>();
        for (GObject ob : gObjects) {
            if (ob instanceof GPoint p) {
                pts.add(p.getPivot());
                points.add(p);
            } else if (ob instanceof GTri tri && solid) {
                tri.setDoubleSided(false);
            }
        }
        if (!pts.isEmpty()) {
            Vector3 sum = Vector3.reduceToVector3(pts, Vector3::add);
            centroid = sum.div(pts.size());
        }
    }

    /**
     * Draws this Thing to the screen.
     * @param graphics2D The Graphics2D instance
     * @implSpec This is caled by {@link Layer#draw(Graphics2D)}
     */
    public void draw(Graphics2D graphics2D) {
        if (isBg) {
//            graphics2D.setColor(new Color(52, 52, 52));
            graphics2D.setColor(J3DTheme.BACKGROUND.color());
            graphics2D.fillRect(0, 0, StaticConfig.screenSize.width, StaticConfig.screenSize.height);

            if (getObjects().isEmpty()) {
                ArrayList<GObject> objs1 = StaticRefs.throwIfNull(StaticRefs.getSceneManager()).axis(StaticRefs.getCamera());
                ArrayList<GObject> objs2 = StaticRefs.throwIfNull(StaticRefs.getSceneManager()).axisGrid();

                this.objects.addAll(objs1);
                this.objects.addAll(objs2);

                this.objects.forEach(EventEmitter::detachAll);
            }
//            objects.stream()
//                    .map(GObject::genericRenderStateList)
//                    .flatMap(ArrayList::stream)
//                    .forEach(StaticRefs.throwIfNull(StaticRefs.getSceneManager()).getRenderer()::register);
//
//            return;
        } else {
            if (isForDeletion() || isHidden()) return;
        }

        objects.stream()
                .map(GObject::genericRenderStateList)
                .flatMap(ArrayList::stream)
                .forEach(StaticRefs.throwIfNull(StaticRefs.getSceneManager()).getRenderer()::register);
    }

    /**
     * Returns the unique identifier of this Thing.
     * @return The UUID of this Thing.
     */
    @Override
    public UUID getId() {
        return id;
    }

    /**
     * Returns the GObjects that compose this Thing.
     * @return The GObjects that compose this Thing.
     */
    public ArrayList<GObject> getObjects() {
        return objects;
    }

    /**
     * Returns the centroid of this Thing.
     * @return The centroid of this Thing.
     */
    public Vector3 getCentroid() {
        return centroid;
    }

    @Override
    public ArrayList<Property<?, ?>> getProperties() {
        return properties;
    }

    /**
     * Solidifies the Thing by setting all its {@link GTri}s to be single-sided.
     * @return This Thing, for method chaining.
     */
    public Thing solidify() {
        solid = true;
        toggleSaved();
        objectsStream()
                .filter(s -> s instanceof GTri)
                .map(g -> (GTri)g)
                .forEach(t -> t.setDoubleSided(false));
        return this;
    }

    private void addProps() {
        properties.add(
                new Property<>("Thing Name", this::getName, Thing.class)
                        .holds(String.class)
                        .setNewValueConsumer(this::setName)
                        .setDescription("The name given to this Thing")
        );
        properties.add(
                new Property<>("Thing ID", this::getId, Thing.class)
                        .holds(UUID.class)
                        .setDescription("The id given to this Thing")
                        .constant()
        );
        properties.add(
                new Property<>("Object Amount", getObjects()::size, Thing.class)
                        .holds(Integer.class)
                        .setDescription("The amount of objects within this Thing")
                        .constant()
        );
        properties.add(
                new Property<>("Centroid", this::getCentroid, Thing.class)
                        .holds(Vector3.class)
                        .setDescription("The centroid of this Thing, usually its geometric centre")
                        .constant()
        );
    }

    private void setName(String s) {
        name = s;
        getIdentity().setLabel(s);
        toggleSaved();
    }

    @Override
    public SceneObjectTags getTags() {
        return objectTags;
    }

    public static void moveObjects(ArrayList<GObject> stuff, Thing to) {
        // finder all parent Thing where the stuff live.
        HashSet<Thing> things = stuff
                .stream()
                .map(StaticRefs.throwIfNull(StaticRefs.getSceneManager())::findObjectParent)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
        for (Thing t : things) {
            t.removeObjects(stuff);
        }

        to.addObjs(stuff.toArray(GObject[]::new));
    }

    private void removeObjects(ArrayList<GObject> stuff) {
        objects.removeAll(stuff);
    }

    /**
     * Creates a copy of this Thing, adding its GObjects to the specified sceneManager and layer.
     * @param sceneManager The sceneManager to associate the new Thing with.
     * @param l The layer to add the new Thing to.
     * @return An Action that performs the copy operation and itself returns the
     * new Thing.
     */
    public Action<Thing> copy(SceneManager sceneManager, Layer l) {
        toggleSaved();
        final Thing current = this;
        return new Action<Thing>() {
            private Thing newThing;

            @Override
            public Thing run() {
                newThing = new Thing(l, current.name + " copy").addObjs(objects.toArray(GObject[]::new));
                return newThing;
            }

            @Override
            public void undo() {
                sceneManager.removeThing(newThing);
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:Copy";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    /**
     * Scales the Thing by a uniform factor around its centroid.
     * @param scale The uniform scaling factor.
     * @return An Action which performs the scae operation.
     */
    public VoidAction scale(double scale) {
        toggleSaved();
        return new VoidAction() {
            private final ArrayList<Vector3> originalPositions = new ArrayList<>();
            @Override
            public Void run() {
                for (GPoint p : points) {
                    originalPositions.add(p.getPivot().copy());
                    p.setPivot(p.getPivot().sub(centroid).mult(scale).add(centroid));
                }
                return null;
            }

            @Override
            public void undo() {
                for (int i = 0; i < points.size(); i++) {
                    points.get(i).setPivot(originalPositions.get(i));
                }
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:ScaleUniform";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    /**
     * Scales the Thing by a vector factor around its centroid.
     * @param scale The scaling vector, where each component scales along its respective axis.
     * @return An Action which performs the scale operation.
     */
    public VoidAction scale(Vector3 scale) {
        toggleSaved();
        return new VoidAction() {
            private final ArrayList<Vector3> originalPositions = new ArrayList<>();
            @Override
            public Void run() {
                for (GPoint p : points) {
                    originalPositions.add(p.getPivot().copy());
                    p.setPivot(p.getPivot().sub(centroid).mult(scale).add(centroid));
                }
                return null;
            }

            @Override
            public void undo() {
                for (int i = 0; i < points.size(); i++) {
                    points.get(i).setPivot(originalPositions.get(i));
                }
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:ScaleVector";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    /**
     * Translates the Thing by a given vector.
     * @param v The translation vector.
     * @return An Action which performs the translation operation.
     */
    public VoidAction translate(Vector3 v) {
        toggleSaved();
        return new VoidAction() {
            private final ArrayList<Vector3> originalPositions = new ArrayList<>();
            @Override
            public Void run() {
                for (GPoint p : points) {
                    originalPositions.add(p.getPivot().copy());
                    p.setPivot(p.getPivot().add(v));
                }
                return null;
            }

            @Override
            public void undo() {
                for (int i = 0; i < points.size(); i++) {
                    points.get(i).setPivot(originalPositions.get(i));
                }
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:ScaleVector";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    /**
     * Rotates the Thing around a given axis by a given angle.
     * @param axis The rotation axis.
     * @param angleDegrees The rotation angle in degrees.
     * @return An Action which performs the rotation operation.
     */
    public VoidAction rotate(Vector3 axis, double angleDegrees) {
        toggleSaved();
        return new VoidAction() {
            private final ArrayList<Vector3> originalPositions = new ArrayList<>();
            @Override
            public Void run() {
                for (GPoint p : points) {
                    originalPositions.add(p.getPivot().copy());
                    Vector3 dir = p.getPivot().sub(centroid);
                    dir = dir.rotateAroundAxis(axis, angleDegrees);
                    p.setPivot(centroid.add(dir));
                }
                return null;
            }

            @Override
            public void undo() {
                for (int i = 0; i < points.size(); i++) {
                    points.get(i).setPivot(originalPositions.get(i));
                }
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:Rotate";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    /**
     * Rotates the Thing around a given axis by a given angle.
     * @param centre The rotation centre.
     * @param axis The rotation axis.
     * @param angleDegrees The rotation angle in degrees.
     * @return An Action which performs the rotation operation.
     */
    public VoidAction rotate(Vector3 centre, Vector3 axis, double angleDegrees) {
        toggleSaved();
        return new VoidAction() {
            private final ArrayList<Vector3> originalPositions = new ArrayList<>();
            @Override
            public Void run() {
                for (GPoint p : points) {
                    originalPositions.add(p.getPivot().copy());
                    Vector3 dir = p.getPivot().sub(centre);
                    dir = dir.rotateAroundAxis(axis, angleDegrees);
                    p.setPivot(centroid.add(dir));
                }
                return null;
            }

            @Override
            public void undo() {
                for (int i = 0; i < points.size(); i++) {
                    points.get(i).setPivot(originalPositions.get(i));
                }
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:Rotate";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    /**
     * @implSpec Deletes all underlying GObjects. This overrides all history functionality
     * and should never be used by a user.
     */
    @Override
    public void instantDelete() {
        for (GObject o : objects) {
            if (o instanceof GTri tri)
                tri.deleteSelf();
        }
    }

    @Override
    public TreeNodeIdentity<Thing> getIdentity() {
        return treeNodeIdentity;
    }

    @Override
    public DefaultMutableTreeNode getTreeNode() {
        return treeNode;
    }

    @Override
    public BiConsumer<? extends SceneObjectList, DefaultMutableTreeNode> getOnSelect() {
        return onSelectCallback;
    }

    @Override
    public boolean isHidden() {
        return hidden;
    }

    @Override
    public void setHidden(boolean hidden) {
        this.hidden = hidden;
        if (hidden) {
            for (GObject o : objects) {
                if (o instanceof GTri tri)
                    tri.setHidden(true);
            }
        } else {
            for (GObject o : objects) {
                if (o instanceof GTri tri)
                    tri.setHidden(false);
            }
        }
    }

    @Override
    public boolean isForDeletion() {
        return forDeletion;
    }

    @Override
    public void setForDeletion(boolean forDeletion) {
        this.forDeletion = forDeletion;
    }

    @Override
    public Action<Boolean> toggleVisibility() {
        toggleSaved();
        final Thing t = this;
        return new Action<Boolean>() {
            final boolean oldState = t.hidden;
            @Override
            public Boolean run() {
                t.setHidden(!t.hidden);
                return t.hidden;
            }

            @Override
            public void undo() {
                t.setHidden(oldState);
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:VisibilityToggle";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    @Override
    public DirtyVoidAction deleteLater() {
        toggleSaved();
        final Thing t = this;
        final DefaultMutableTreeNode parentLayerNode = (DefaultMutableTreeNode) treeNode.getParent();
        return new DirtyVoidAction() {
            @Override
            public void cleanup() throws Exception {
                 StaticRefs.throwIfNull(StaticRefs.getSceneManager()).removeThing(t);
                 t.instantDelete();
            }

            @Override
            public Void run() {
                t.setForDeletion(true);
                StaticRefs.getLayerTree().removeNode(treeNode);
                return null;
            }

            @Override
            public void undo() {
                t.setForDeletion(false);
                t.treeNode = StaticRefs.getLayerTree().addNode(parentLayerNode, treeNodeIdentity);
            }

            @Override
            public boolean isReversible() {
                return true;
            }

            @Override
            public String getDescription() {
                return "Thing:Delete";
            }

            private final LocalTime now = LocalTime.now();
            @Override
            public LocalTime getTime() {
                return now;
            }
        };
    }

    public Stream<GObject> objectsStream() {
        return objects.stream();
    }

    public boolean isSolid() {
        return solid;
    }

    public void remove(GObject tri) {
        objects.remove(tri);
        calculateCentroid(
                getObjects().toArray(new GObject[0])
        );
    }

    public EngineObject asReference() {
        return new EngineObject(EngineObject.Type.REF)
                .addProperty(EngineObject.Type.THING)
                .addProperty(getId().toString());
    }

    public EngineObject toObject() {
        return new EngineObject(EngineObject.Type.THING)
                .addProperty(TypeConverter.convertUUID(getId()))
                .addProperty(getCentroid().toObject())
                .addProperty(getName())
                .addProperty(isSolid())
                .addProperty(isHidden())
                .addProperty(isForDeletion())
                .addProperty(objectsStream().map(GObject::asReference).collect(Collectors.toCollection(ArrayList::new)));
    }



    // assuming the incoming engine object is a type of GObject
    public static class EngineObjectUtils {
        @NotNull
        public static EngineObject getUuid(GettersPack.WrappedProperties c, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.THING, c);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().getFirst());
            return TypeConverter.fromArr(arr);
        }
        @NotNull
        public static EngineObject getCentroid(GettersPack.WrappedProperties c, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.THING, c);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().get(1));
            return TypeConverter.fromArr(arr);
        }
        public static String getName(GettersPack.WrappedProperties c, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.THING, c);
            return TypeConverter.expectType(object.getProperties().get(2), String.class);
        }
        public static boolean getIsSolid(GettersPack.WrappedProperties c, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.THING, c);
            return TypeConverter.expectType(object.getProperties().get(3), Boolean.class);
        }
        public static boolean getIsHidden(GettersPack.WrappedProperties c, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.THING, c);
            return TypeConverter.expectType(object.getProperties().get(4), Boolean.class);
        }
        public static boolean getIsForDeletion(GettersPack.WrappedProperties c, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.THING, c);
            return TypeConverter.expectType(object.getProperties().get(5), Boolean.class);
        }
        @NotNull
        public static ArrayList<EngineObject> getObjects(GettersPack.WrappedProperties c, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.THING, c);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().get(6));
            return TypeConverter.fromArrOfArr(arr);
        }
    }
}
