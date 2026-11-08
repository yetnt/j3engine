package com.j3d.engine.geometry;

import com.j3d.StaticConfig;
import com.j3d.StaticRefs;
import com.j3d.engine.math.matrix.Vector3;
import com.j3d.engine.scene.SceneManager;
import com.j3d.engine.scene.SceneObjectTags;
import com.j3d.engine.scene.draw.RenderState;
import com.j3d.engine.scene.draw.ViewType;
import com.j3d.engine.scene.nodes.geometry.GObject;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.List;
import java.util.UUID;

public class Triangle implements Pure<Triangle> {

    private final Vector3 p1;
    private final Vector3 p2;
    private final Vector3 p3;
    private boolean isValid = true;
    private SceneObjectTags inheritedTags = new SceneObjectTags();

    @Override
    public Triangle inherit(SceneObjectTags tags) {
        this.inheritedTags = tags;
        return this;
    }

    @Override
    public SceneObjectTags getInherited() {
        return inheritedTags;
    }

    private boolean doubleSided = false;
    
    public Triangle(Vector3 p1, Vector3 p2, Vector3 p3) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
    }

    public double area() {
        return area(p1, p2, p3);
    }
    public static double area(Vector3 A, @NotNull Vector3 B, @NotNull Vector3 C) {
        return
                B.sub(A).cross(C.sub(A)).magnitude() / 2;
    }

    @Override
    public UUID getId() {
        return UUID.randomUUID();
    }

    @Override
    public Vector3 getPivot() {
        return Vector3.reduceToVector3(List.of(p1, p2, p3), Vector3::add).div(3);
    }

    public Vector3 getP1() {
        return p1;
    }

    public Vector3 getP2() {
        return p2;
    }

    public Vector3 getP3() {
        return p3;
    }

    public boolean isDoubleSided() {
        return doubleSided;
    }

    public void setDoubleSided(boolean doubleSided) {
        this.doubleSided = doubleSided;
    }
    

    @Override
    public RenderState<Triangle, GObject> toRenderState(GObject parent) {
        RenderState<Triangle, GObject> rs = Pure.super.toRenderState(parent);
        rs.setConsumers(
                (g) -> {
                    if (parent.isDeletedState()) return;
                    if (StaticConfig.getViewType() == ViewType.NORMAL) {
                        g.setColor(parent.getColour());
                        g.fillPolygon(new int[]{
                                        p1.toPoint(StaticRefs.getCamera()).toScreen().x,
                                        p2.toPoint(StaticRefs.getCamera()).toScreen().x,
                                        p3.toPoint(StaticRefs.getCamera()).toScreen().x
                                },
                                new int[]{
                                        p1.toPoint(StaticRefs.getCamera()).toScreen().y,
                                        p2.toPoint(StaticRefs.getCamera()).toScreen().y,
                                        p3.toPoint(StaticRefs.getCamera()).toScreen().y
                                },
                                3
                        );
                    }
                },
                (g) -> {
                    if (StaticConfig.getViewType() == ViewType.NORMAL) {
                        g.setColor(parent.getColour().brighter());
                        g.setStroke(new BasicStroke(2));
                        g.fillPolygon(new int[]{
                                        p1.toPoint(StaticRefs.getCamera()).toScreen().x,
                                        p2.toPoint(StaticRefs.getCamera()).toScreen().x,
                                        p3.toPoint(StaticRefs.getCamera()).toScreen().x
                                },
                                new int[]{
                                        p1.toPoint(StaticRefs.getCamera()).toScreen().y,
                                        p2.toPoint(StaticRefs.getCamera()).toScreen().y,
                                        p3.toPoint(StaticRefs.getCamera()).toScreen().y
                                },
                                3
                        );
                        g.setStroke(new BasicStroke(1));
                    }
                    SceneManager sm = StaticRefs.throwIfNull(StaticRefs.getSceneManager());
                    sm.drawText3D(
                            g,
                            getPivot().sub(Vector3.UNIT),
                            "Tri-" + parent.getId().toString().substring(0, 4),
                            StaticRefs.getCamera());
                }
        );
        return rs;
    }
}
