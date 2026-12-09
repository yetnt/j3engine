package com.j3d.gen.grid;

import com.j3d.engine.math.CartesianPoint;
import com.j3d.engine.math.ScreenPoint;
import com.j3d.engine.math.convert.ConversionWithOffset;
import com.j3d.engine.math.plane.AxisPlane;
import com.j3d.engine.react.pubsub.*;
import com.j3d.engine.react.pubsub.payloads.ReactivePointInvalidatedNotification;
import com.j3d.engine.scene.nodes.geometry.GObject;
import com.j3d.engine.scene.nodes.geometry.GPoint;
import com.j3d.ui.theme.J3DTheme;
import io.github.yetnt.utils.qol.Colours;

import java.awt.*;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.function.Supplier;

public class ReactivePoint extends Point implements PubAndSubInterface {

    GPoint gp;
    Supplier<AxisPlane> axisPlaneSuppler;
    Function<CartesianPoint, CartesianPoint> pointRounder;
    ArrayList<Subscriber> events = new ArrayList<>();
    boolean invalid = false;

    public ReactivePoint(GPoint gPoint, Supplier<AxisPlane> axisPlaneSupplier, Function<CartesianPoint, CartesianPoint> pointRounder) {
        this.gp = gPoint;
        this.pointRounder = pointRounder;
        gPoint.subscribe(this);
        this.axisPlaneSuppler = axisPlaneSupplier;
    }

    @Override
    public CartesianPoint getPoint(ConversionWithOffset props) {
        AxisPlane axisPlane = axisPlaneSuppler.get();
        if (!axisPlane.toNormalPlane().onPlane(gp.getPivot())) {
            invalid = true;
            publish(NotificationType.REACTIVE_POINT_INVALIDATED, new ReactivePointInvalidatedNotification(this));
        }
        return pointRounder.apply(axisPlane.fromWorld(gp.getPivot()));
    }

    @Override
    public void draw(Graphics2D graphics2D, ConversionWithOffset props) {
        // same logic as super but different colour lol
        // draw as circle.
        ScreenPoint sp = getPoint(props).toScreen(props);
        int size = 10;

        Stroke original = graphics2D.getStroke();
        graphics2D.setStroke(new BasicStroke(2));
        graphics2D.setColor(Colours.alphaChannel(J3DTheme.TEXT_SECONDARY.color().darker(), 160));
        graphics2D.fillOval(sp.x - size / 2, sp.y - size / 2, size, size);
        graphics2D.setColor(Color.black);
        graphics2D.setStroke(original);
    }

    @Override
    public void drawWorld(Graphics2D graphics2D, AxisPlane axisPlane) {
        // no logic.
    }

    @Override
    public GPoint render(AxisPlane plane, ArrayList<GObject> objects) {
        return gp;
    }

    @Override
    public <K> void onNotif(NotificationType notificationType, Notification<K> notification) {
        if (notificationType == NotificationType.GPOINT_RECALC_PIVOT) {
            boolean onPlane = axisPlaneSuppler.get()
                    .toNormalPlane()
                    .onPlane(gp.getPivot());
            if (!onPlane) {
                invalid = true;
                publish(NotificationType.REACTIVE_POINT_INVALIDATED, new Notification<>(this) {
                });
            }
        }
    }

    @Override
    public void subscribe(Subscriber event) {
        Publisher.genericSubscribe(events, event);
    }

    @Override
    public void unsubscribe(Subscriber event) {
        Publisher.genericUnsubscribe(events, event);
    }

    @Override
    public void unsubscribeAll() {
        Publisher.genericUnsubscribeAll(events);
    }

    @Override
    public <K> void publish(NotificationType notificationType, Notification<K> properties) {
        Publisher.genericPublish(events, notificationType, properties);
    }

    @Override
    public boolean isSubscribed(Subscriber e) {
        return events.contains(e);
    }

    public GPoint getGPoint() {
        return gp;
    }
}
