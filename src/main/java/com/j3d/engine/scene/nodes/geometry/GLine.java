package com.j3d.engine.scene.nodes.geometry;

import com.j3d.StaticRefs;
import com.j3d.engine.geometry.Segment;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.react.pubsub.IdempotentSubscriber;
import com.j3d.engine.react.pubsub.payloads.GPointMovedNotification;
import com.j3d.engine.scene.copy.CopyProperties;
import com.j3d.engine.scene.copy.InvalidCopyException;
import com.j3d.engine.scene.draw.RenderState;
import com.j3d.engine.scene.nodes.Thing;
import com.j3d.engine.scene.nodes.geometry.base.DecomposeWhenDrawn;
import com.j3d.engine.scene.nodes.geometry.base.GHasList;
import com.j3d.engine.scene.nodes.geometry.base.HasParents;
import com.j3d.gen.properties.Property;
import com.j3d.jaiva.EngineObject;
import com.j3d.jaiva.TypeConverter;
import com.j3d.jaiva.packs.getters.GettersPack;
import com.j3d.jaiva.packs.getters.J3DGetterException;
import com.j3d.storage.files.protocol.proj.ProjectFile;
import com.j3d.ui.dialog.Spinner;

import java.util.*;
import java.util.stream.Collectors;

/**
 * GLine represents, you guessed it, a line.
 * <p>
 *     A GLine's pivot is always defined as its midpoint.
 * </p>
 * <p>
 *     A GLine is drawn by a parent {@link GTri} but otherwise is stored
 *     alongside other GObjects within a {@link Thing}. And a GLine also
 *     draws it's relevant {@link GPoint}s
 * </p>
 * @author Lehlogonolo Poole
 * @see Thing
 * @see GPoint
 * @see GTri
 */
public final class GLine extends GObject implements
        HasParents<GTri>, IdempotentSubscriber<GPointMovedNotification, Vector3>,
        DecomposeWhenDrawn<Segment>, GHasList {
    /**
     * The startpoint of this line
     */
    private GPoint pointA;
    /**
     * The endPoint of this line.
     */
    private GPoint pointB;
    private boolean deletedState = false;
    private final HashSet<GTri> parents = new HashSet<>();

    /**
     * Constructs a GLine.
     * @implSpec This is used by {@link ProjectFile#readFile(String, String, Spinner)} during a project file read and should only be used in that case.
     * @param id The id of the line defined by the file
     * @param A The first constructed GPoint reference.
     * @param B The second constructed GPoint reference.
     * @return A GLine
     */
    public static GLine fromRaw(String id, GPoint A, GPoint B) {
        GLine gl = new GLine(A, B);
        gl.setId(UUID.fromString(id));
        return gl;
    }

    @Override
    public boolean isDeletedState() {
        return deletedState;
    }

    /**
     * Default Constructor
     *
     * @param A The start point
     * @param B THe end point
     */
    public GLine(GPoint A, GPoint B) {
        pointA = A;
        pointB = B;

        // set the pivot to the midpoint of the line
        setPivot(A.getPivot().add(B.getPivot()).div(2));

        if (isFake()) return;
        A.subscribe(this);
        A.addParent(this);
        B.subscribe(this);
        B.addParent(this);

        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).hasNoParent(this);
        A.addParent(this);
        B.subscribe(this);
        addProps();
    }

    private void addProps() {
        properties.addAll(List.of(
                new Property<>("Point A", this::getA, GLine.class)
                        .holds(GPoint.class)
                        .setDescription("The start point of this line").constant(),
                new Property<>("Point B", this::getB, GLine.class)
                        .holds(GPoint.class)
                        .setDescription("The end point of this line").constant()
        ));
        pivotProperty.constant(); // the pivot cannot be edited.
    }

    /**
     * @implNote This also deletes it's child points.
     * @return true if the line was deleted
     */
    @Override
    public boolean deleteSelf() {
        // TODO: If a line is deleted but it was parented, triangles loose integrity (and calling delete on it is unsafe as it refernces this currently deleted line.)
        super.deleteSelf();
        getPointStream().forEach(
                p -> {
                    p.removeParent(this);
                    if (!p.hasParent()) p.deleteSelf();
                }
        );
        return true;
    }

    /**
     * Returns the end GPoint
     * @return GPoint
     */
    public GPoint getB() {
        return pointB;
    }

    /**
     * Returns the start GPoint
     * @return start
     */
    public GPoint getA() {
        return pointA;
    }

    /**
     * Calculates and returns the length of this line.
     * @return a double representing the length of the line.
     */
    public double length() {
        return Math.sqrt(
                Math.pow(pointA.getPivot().getX()- pointB.getPivot().getX(), 2) + Math.pow(pointA.getPivot().getY()- pointB.getPivot().getY(), 2)
        );
    }

    @Override
    public String toString() {
        return "GLine [ " + pointA +
                " -> " + pointB +
                " ]";
    }

    @Override
    public ArrayList<GPoint> getPoints() {
        return new ArrayList<>(List.of(pointA, pointB));
    }

    @Override
    public HashSet<GTri> getParents() {
        return parents;
    }

    @Override
    public void addParent(GTri parent) {
        parents.add(parent);
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).hasParent(this);
    }

    @Override
    public void removeParent(GTri parent) {
        boolean su = parents.remove(parent);
        StaticRefs.throwIfNull(StaticRefs.getSceneManager()).hasNoParent(this);
    }

    @Override
    public void onNotif(NotificationType notificationType, Notification notification) {
        if (notificationType == NotificationType.GPOINT_RECALC_PIVOT && notification instanceof GPointMovedNotification p)
            handlePossibleDuplicates(notificationType, p);
    }

    @Override
    public Vector3 getDupeObjectToCheck() {
        return getPivot();
    }

    @Override
    public void handlePossibleDuplicates(NotificationType type, GPointMovedNotification payload) {
        Vector3 piv = getA().getPivot().add(getB().getPivot()).div(2);
        if (!piv.equals(getDupeObjectToCheck())) {
            setPivot(piv);
            invalidateAll();
            decompose();
        }
    }

    @Override
    public void copy(CopyProperties props) throws InvalidCopyException {
        GPoint a = props.existsOrElse(pointA.getId(), pointA::copySelf);
        GPoint b = props.existsOrElse(pointB.getId(), pointB::copySelf);
        props.add(getId(), copy(a, b));
    }

    private GLine copy(GPoint copyA, GPoint copyB) {
        GLine line = new GLine(
                copyA,
                copyB
        );
        line.setColour(getColour());
        return line;
    }

    public static GLine getOrCreateCopy(CopyProperties copyProperties, GLine original) throws InvalidCopyException {
        // check if the line already exists
        if (copyProperties.exists(original.getId()))
            return (GLine) copyProperties.get(original.getId());

        // if it doesnt the points are guarnteed already existing
        GPoint a = (GPoint) copyProperties.get(original.getA().getId());
        GPoint b = (GPoint) copyProperties.get(original.getB().getId());
        GLine line = original.copy(a, b);
        copyProperties.add(original.getId(), line);
        return line;
    }

    public ArrayList<GPoint> explode(GTri tri) {
        boolean ownedByOne = getParents().contains(tri) && getParents().size() == 1;
        if (ownedByOne) {
            ArrayList<GPoint> pointsList = getPointStream().collect(Collectors.toCollection(ArrayList::new));
            pointsList.forEach(point -> {
                if (point != null) {
                    point.explode(this);
                    unsubscribe(point);
                    point.unsubscribe(this);
                }
            });
            StaticRefs.throwIfNull(StaticRefs.getSceneManager()).hasParent(this);
            pointA = null;
            pointB = null;
            return pointsList;
        }
        return getPointStream().collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Checks if this GLine's points are identical to the given points, regardless of order.
     * @param A The first GPoint to compare.
     * @param B The second GPoint to compare.
     * @return true if the points match, false otherwise.
     */
    public boolean identicalPoints(GPoint A, GPoint B) {
        return (pointA.equals(A) && pointB.equals(B))
                ||
                (pointA.equals(B) && pointB.equals(A));
    }

    /**
     * Retrieves an existing GLine from a list if its points match the given points, or creates a new GLine if no match is found.
     * @param lines The list of existing GLines to search through.
     * @param A The first GPoint for comparison or new GLine creation.
     * @param B The second GPoint for comparison or new GLine creation.
     * @return An existing GLine with matching points, or a new GLine if none exists.
     */
    public static GLine getInstance(HashSet<GLine> lines, GPoint A, GPoint B) {
        if (lines.isEmpty()) return new GLine(A, B);

        return lines.stream()
                .filter(line -> line.identicalPoints(A, B))
                .findAny()
                .orElseGet(() -> new GLine(A, B));
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        GLine gLine = (GLine) o;
        return getId().equals(gLine.getId());
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    public Segment toSegment() {
        return new Segment(
                pointA.getPivot(),
                pointB.getPivot()
        );
    }

    private RenderState<Segment, GObject> renderState;
    @Override
    public void decompose() {
        if (renderState != null) renderState.invalidate();
        if (renderState == null || !renderState.isValid()) {
            renderState = toSegment().inherit(getTags()).toRenderState(this);
        }
    }

    @Override
    public ArrayList genericRenderStateList() {
        decompose();
        return getDecomposeList();
    }

    @Override
    public ArrayList<RenderState<Segment, GObject>> getDecomposeList() {
        if (renderState == null) return new ArrayList<>();
        return new ArrayList<>(Collections.singletonList(renderState));
    }

    @Override
    public EngineObject.Type getEngineObjectType() {
        return EngineObject.Type.GLINE;
    }

    @Override
    public EngineObject toObject() {
        return super.toObject()
                .addProperty(getA().asReference())
                .addProperty(getB().asReference());
    }

    // assuming the incoming engine object is a type of GObject
    public static class EngineObjectUtils {
        public static EngineObject getPointA(GettersPack.WrappedProperties call, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.GLINE, call);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().get(3));
            return TypeConverter.fromArr(arr);
        }
        public static EngineObject getPointB(GettersPack.WrappedProperties call, EngineObject object) throws J3DGetterException{
            TypeConverter.expectObjectType(object, EngineObject.Type.GLINE, call);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().get(4));
            return TypeConverter.fromArr(arr);
        }
    }
}
