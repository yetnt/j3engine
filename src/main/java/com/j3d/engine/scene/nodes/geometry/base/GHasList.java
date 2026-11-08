package com.j3d.engine.scene.nodes.geometry.base;

import com.j3d.engine.scene.nodes.geometry.GPoint;

import java.util.ArrayList;
import java.util.stream.Stream;

public interface GHasList {
     ArrayList<GPoint> getPoints();
     default Stream<GPoint> getPointStream() {
         return getPoints().stream();
     }
}
