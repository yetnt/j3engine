package com.j3d.gen.graph.plot;

import com.j3d.engine.math.CartesianPoint;
import com.j3d.engine.scene.SceneObject;
import com.j3d.engine.scene.nodes.Thing;
import com.j3d.engine.scene.nodes.geometry.*;
import com.j3d.engine.scene.nodes.layer.Layer;
import com.j3d.engine.scene.nodes.layer.LayerList;
import com.j3d.gen.graph.GraphNode;
import com.j3d.gen.graph.Plot;
import io.github.yetnt.utils.collection.buckets.Buckets;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;


/**
 * Will document later
 * @implNote While this almost imitates tree like structure, the scene is 99% of the time a tree but
 * in reality it is not. It's a graph. This is just bare bones impl to test the generation.
 */
public final class BottomUp implements PlotMethod {

    public BottomUp() {}

    @Override
    public void plot(Plot plot, PlotFilter filter, @NotNull LayerList layers) throws Exception {
        int y = 0;
        int layerX = 0;
        for (Layer layer : layers) {
            if (layer.getName().equals(Layer.BACKGROUND_ID)) continue;
            int thingX = 0;
            for (Thing thing : layer) {

                // this method might traverse its inner objects many times
                // but for this one, i couldnt care less.

                ArrayList<ArrayList<GObject>> buckets = Buckets.of(
                        thing.getObjects(),
                        GPoint.class,
                        GLine.class,
                        GTri.class,
                        GCurve.class,
                        GPolyline.class,
                        GPolygon.class
                );

                if (buckets.size() != 6)
                    throw new IllegalStateException("Buckets size is not 6");

                for (ArrayList<GObject> bucket : buckets) {
                    if (bucket.isEmpty() || filter.exclusions().contains(bucket.getFirst().getClass()))
                        continue;
                    for (int x = 0; x < bucket.size(); x++) {
                        GObject obj = bucket.get(x);
                        plot.set(new GraphNode<>(obj), new CartesianPoint(x*10, y));
                    }
                    y = y + 10;
                }

                if (filter.exclusions().contains(Thing.class))
                    continue;

                y = y + 20;

                plot.set(new GraphNode<SceneObject>(thing), new CartesianPoint(thingX, y));

                thingX += 20;

            }

            if (filter.exclusions().contains(Layer.class))
                continue;

            y = y + 30;

            plot.set(new GraphNode<SceneObject>(layer), new CartesianPoint(layerX, y));

            layerX += 30;

        }
    }
}
