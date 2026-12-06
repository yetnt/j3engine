package com.j3d.gen.graph;

import com.j3d.StaticRefs;
import com.j3d.engine.math.CartesianPoint;
import com.j3d.gen.graph.plot.PlotFilter;
import com.j3d.gen.graph.plot.PlotMethod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public final class Plot {
    private HashMap<UUID, GraphNode<?>> nodes = new HashMap<>();
    private HashMap<GraphNode<?>, CartesianPoint> map = new HashMap<>();
    private PlotFilter filter;

    public Plot() {

    }

    public void generate(@NotNull PlotMethod method, PlotFilter plotFilter) throws Exception {
        map.clear();
        nodes.clear();
        filter = plotFilter;

        method.plot(this, plotFilter, StaticRefs.throwIfNull(
                StaticRefs.getSceneManager()
        ).layers);
    }

    @NotNull
    public LinkedHashSet<GraphNode.DrawableNode> plot() {
        LinkedHashSet<GraphNode.DrawableNode> nodes = new LinkedHashSet<>();
        LinkedHashSet<GraphNode.DrawableNode> connections = new LinkedHashSet<>();
        map.forEach((node, point) -> {
            GraphNode.DrawNode drawNode = new GraphNode.DrawNode(node, point);
            ArrayList<GraphNode<?>> children = GraphNode.getImmediateChildren(
                    node, this
            );
            nodes.add(drawNode);
            for (GraphNode<?> child : children) {
                if (filter != null && filter.exclusions().contains(child.sceneObject().getClass()))
                    continue;
                GraphNode.Connection connection = new GraphNode.Connection(node, point, child, map.get(child));
                node.addConnection(connection);
                connections.add(connection);
            }
        });
        nodes.addAll(connections);
        return new LinkedHashSet<>(nodes.reversed());
    }

    @Nullable
    public GraphNode<?> getNode(UUID id) {
        return nodes.get(id);
    }

    @Nullable
    public CartesianPoint get(final GraphNode<?> node) {
        return map.get(node);
    }

    public void set(final GraphNode<?> node, final CartesianPoint point) {
        map.put(node, point);
        nodes.put(node.sceneObject().getId(), node);
    }

    public boolean contains(final GraphNode<?> node) {
        return map.containsKey(node);
    }

    public HashMap<GraphNode<?>, CartesianPoint> getMap() {
        return map;
    }
}
