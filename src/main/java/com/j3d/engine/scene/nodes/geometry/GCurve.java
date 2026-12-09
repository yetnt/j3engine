package com.j3d.engine.scene.nodes.geometry;

import com.j3d.engine.geometry.Segment;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.react.pubsub.Notification;
import com.j3d.engine.react.pubsub.NotificationType;
import com.j3d.engine.react.pubsub.IdempotentSubscriber;
import com.j3d.engine.react.pubsub.payloads.GPointMovedNotification;
import com.j3d.engine.scene.copy.CopyProperties;
import com.j3d.engine.scene.copy.InvalidCopyException;
import com.j3d.engine.scene.draw.RenderState;
import com.j3d.engine.scene.nodes.geometry.base.DecomposeWhenDrawn;
import com.j3d.engine.scene.nodes.geometry.base.GHasList;
import com.j3d.gen.properties.Property;
import com.j3d.jaiva.EngineObject;
import com.j3d.jaiva.TypeConverter;
import com.j3d.jaiva.packs.getters.GettersPack;
import com.j3d.jaiva.packs.getters.J3DGetterException;
import io.github.yetnt.utils.tuple.SamePair;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class GCurve extends GObject implements
        IdempotentSubscriber<GPointMovedNotification, SamePair<Double>>, DecomposeWhenDrawn<Segment>,
        GHasList {

    private GPoint start;
    private GPoint controlPoint;
    private GPoint end;
    private int amount = 50;
    private boolean deletedState;


    @NotNull
    public static GCurve fromRaw(String id, GPoint st, GPoint cp, GPoint en, Color col, int amount) {
        GCurve gp = new GCurve(st, cp, en);
        gp.setId(UUID.fromString(id));
        gp.setColour(col);
        gp.setAmount(amount);
        return gp;
    }

    public GCurve(@NotNull GPoint start, @NotNull GPoint controlPoint, @NotNull GPoint end) {

        this.start = start;
        this.controlPoint = controlPoint;
        this.end = end;

        setPivot(controlPoint.getPivot()); // set the pivot to the control point

        start.subscribe(this);
//        start.addParent(this);
        controlPoint.subscribe(this);
//        controlPoint.addParent(this);
        end.subscribe(this);
//        end.addParent(this);
        addProps();
        decompose();
    }

    public void addProps() {
        properties.addAll(List.of(
                new Property<>(
                        "Start Point",
                        this::getStart,
                        GCurve.class
                ).holds(GPoint.class).setDescription("Start Point").constant(),
                new Property<>(
                        "Control Point",
                        this::getControlPoint,
                        GCurve.class
                ).holds(GPoint.class).setDescription("Control Point").constant(),
                new Property<>(
                        "End Point",
                        this::getEnd,
                        GCurve.class
                ).holds(GPoint.class).setDescription("End Point").constant(),
                new Property<>(
                        "Edge Amount",
                        this::getAmount,
                        GCurve.class
                ).holds(Integer.class).setDescription("The edge amount of this curve")
                        .setNewValueConsumer((i) -> {
                            invalidateAll();
                            amount = i;
                            decompose();
                        })
        ));
        pivotProperty.constant(); // the pivot cannot be edited.
    }

    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

    public Vector3 point(double t) {
        double u = 1 - t;

        return start.getPivot().mult(u*u)
                .add(controlPoint.getPivot().mult(2 * u * t))
                .add(end.getPivot().mult(t*t));
    }

    @Override
    public ArrayList<GPoint> getPoints() {
        return new ArrayList<>(List.of(start, controlPoint, end));
    }

    public GPoint getStart() {
        return start;
    }

    public GPoint getEnd() {
        return end;
    }

    public GPoint getControlPoint() {
        return controlPoint;
    }

    public ArrayList<GPoint> explode() {
        deletedState = true;
        ArrayList<GPoint> pointsList = getPoints();
        pointsList.forEach(point -> {
            if (point != null) {
                point.explode(this);
                unsubscribe(point);
                point.unsubscribe(this);
            }
        });
        start = null;
        controlPoint = null;
        end = null;
        return pointsList;
    }

    ArrayList<RenderState<Segment, GObject>> segments = new ArrayList<>();

    @Override
    public void decompose() {
        segments.forEach(RenderState::invalidate);
        segments.clear();
        Vector3 prev = point(0);

        for (int i = 0; i < amount; i++) {
            double t = (double) i / amount;
            Vector3 next = point(t);

            segments.add(new Segment(prev, next).inherit(getTags()).toRenderState(this));

            prev = next;
        }
    }

    @Override
    public ArrayList<RenderState<Segment, GObject>> getDecomposeList() {
        return segments;
    }

    @Override
    public ArrayList genericRenderStateList() {
        decompose();
        return getDecomposeList();
    }

    double lengthA = 0.00;
    double lengthB = 0.00;
    double EPSILON = 1e-6;

    @Override
    public void onNotif(NotificationType notificationType, Notification notification) {
        if (notificationType == NotificationType.GPOINT_RECALC_PIVOT && notification instanceof GPointMovedNotification p)
            handlePossibleDuplicates(notificationType, p);
    }

    @Override
    public SamePair<Double> getDupeObjectToCheck() {
        return new SamePair<>(lengthA, lengthB);
    }

    @Override
    public void handlePossibleDuplicates(NotificationType type, GPointMovedNotification payload) {
        setPivot(controlPoint.getPivot());
        invalidateAll();
        decompose();
//        double reLengthA = start.getPivot().distance(controlPoint.getPivot());
//        double reLengthB = end.getPivot().distance(controlPoint.getPivot());
//        if (Math.abs(reLengthA - lengthA) > EPSILON || Math.abs(reLengthB - lengthB) > EPSILON) {
//            lengthA = reLengthA;
//            lengthB = reLengthB;
//            setPivot(payload.publisher.getPivot());
//            decompose();
//        }
    }

    public void copy(CopyProperties props) throws InvalidCopyException {
        GPoint a = props.existsOrElse(start.getId(), start::copySelf);
        GPoint control = props.existsOrElse(controlPoint.getId(), controlPoint::copySelf);
        GPoint b = props.existsOrElse(end.getId(), end::copySelf);
        props.add(getId(), copy(a, control, b));
    }

    private GCurve copy(GPoint copyA, GPoint control, GPoint copyB) {
        GCurve curve = new GCurve(
                copyA,
                control,
                copyB
        );
        curve.setColour(getColour());
        return curve;
    }

    @Override
    public EngineObject.Type getEngineObjectType() {
        return EngineObject.Type.GCURVE;
    }

    @Override
    public EngineObject toObject() {
        return super.toObject()
                .addProperty(getStart().asReference())
                .addProperty(getControlPoint().asReference())
                .addProperty(getEnd().asReference())
                .addProperty(amount);
    }

    // assuming the incoming engine object is a type of GObject
    public static class EngineObjectUtils {
        public static EngineObject getStart(GettersPack.WrappedProperties call, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.GCURVE, call);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().get(3));
            return TypeConverter.fromArr(arr);
        }
        public static EngineObject getControlPoint(GettersPack.WrappedProperties call, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.GCURVE, call);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().get(4));
            return TypeConverter.fromArr(arr);
        }
        public static EngineObject getEnd(GettersPack.WrappedProperties call, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.GCURVE, call);
            ArrayList<?> arr = TypeConverter.expectArr(object.getProperties().get(5));
            return TypeConverter.fromArr(arr);
        }
        public static int getAmount(GettersPack.WrappedProperties call, EngineObject object) throws J3DGetterException {
            TypeConverter.expectObjectType(object, EngineObject.Type.GCURVE, call);
            return TypeConverter.expectType(object.getProperties().get(6), Integer.class);
        }
    }
}
