package com.j3d.gen.graph.plot;

import com.j3d.engine.scene.SceneManager;
import com.j3d.engine.scene.nodes.layer.LayerList;
import com.j3d.gen.graph.Plot;

public interface PlotMethod {
    void plot(final Plot plot, PlotFilter filter, LayerList layers) throws Exception;
}
