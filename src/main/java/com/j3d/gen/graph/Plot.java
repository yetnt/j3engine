package com.j3d.gen.graph;

import com.j3d.engine.math.CartesianPoint;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public final class Plot {
    private final HashMap<GraphNode<?>, CartesianPoint> map = new HashMap<>();

    public Plot() {

    }

    @Nullable
    public CartesianPoint get(final GraphNode<?> node) {
        return map.get(node);
    }

    public void set(final GraphNode<?> node, final CartesianPoint point) {
        map.put(node, point);
    }

    public boolean contains(final GraphNode<?> node) {
        return map.containsKey(node);
    }

    public HashMap<GraphNode<?>, CartesianPoint> getMap() {
        return map;
    }
}
