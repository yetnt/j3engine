package com.j3d.gen.graph;

import com.j3d.engine.math.CartesianPoint;
import com.j3d.engine.scene.SceneObject;
import com.j3d.engine.scene.nodes.Thing;
import com.j3d.engine.scene.nodes.geometry.*;
import com.j3d.engine.scene.nodes.layer.Layer;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;

public final class GraphNode<T extends SceneObject> {
    private final T sceneObject;
    private final HashSet<Connection> childConnections = new HashSet<>();

    public GraphNode(T sceneObject) {
        this.sceneObject = sceneObject;
    }

    public void addConnection(@NotNull Connection c) {
        childConnections.add(c);
    }

    public HashSet<Connection> getChildConnections() {
        return childConnections;
    }

    @NotNull
    public static ArrayList<GraphNode<?>> getImmediateChildren(@NotNull GraphNode<?> node, Plot plot) {
        ArrayList<SceneObject> children = new ArrayList<>();
        switch (node.sceneObject) {
            case Layer l -> children.addAll(l);
            case Thing t -> children.addAll(t.getObjects());
            case GLine l -> children.addAll(l.getPoints());
            case GTri t -> children.addAll(t.getLegStream().toList());
            case GPoint _ -> {
            }
            case GCurve c -> children.addAll(c.getPoints());
            case GPolygon p -> children.addAll(p.getPoints());
            case GPolyline p -> children.addAll(p.getPoints());
            default -> throw new IllegalStateException("Unexpected value: " + node.sceneObject);
        }
        ArrayList<GraphNode<?>> immediateChildren = new ArrayList<>();
        for (SceneObject child : children) {
            GraphNode<?> childNode = plot.getNode(child.getId());
            if (childNode == null) continue;
            immediateChildren.add(childNode);
        }
        return immediateChildren;
    }

    public T sceneObject() {
        return sceneObject;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (GraphNode) obj;
        return Objects.equals(this.sceneObject, that.sceneObject);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sceneObject);
    }

    @Override
    public String toString() {
        return "GraphNode[" +
                "sceneObject=" + sceneObject + ']';
    }


    public interface DrawableNode {
    }

    public record DrawNode(GraphNode<?> node, CartesianPoint point) implements DrawableNode {
    }

    public record Connection(
            GraphNode<?> parent,
            CartesianPoint parentPoint,
            GraphNode<?> child,
            CartesianPoint childPoint
    ) implements DrawableNode {
    }
}
