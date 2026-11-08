package com.j3d.engine.scene.nodes;

import com.j3d.engine.geometry.Pure;
import com.j3d.engine.interact.selection.SelectionManager;
import com.j3d.engine.scene.SceneObject;
import com.j3d.engine.scene.SceneObjectTags;
import com.j3d.engine.scene.draw.RenderState;
import com.j3d.engine.scene.nodes.geometry.GObject;
import com.j3d.engine.scene.nodes.geometry.GPolygon;
import com.j3d.gen.properties.PropertiesUI;

import java.awt.*;
import java.util.function.Consumer;

/**
 * Common tags used with the entire {@link SceneObjectTags} thing. These apply to any {@link SceneObject}
 * @see SceneObject
 * @see SceneObjectTags
 * @see SelectionManager
 * @see RenderState
 * @see Pure
 * @author Lehlogonlo Poole
 */
public final class CommonTags {
    /**
     * Marks a {@link GObject} asa unselectable, meaning {@link SelectionManager}
     * won't even consider it, which in turn means {@link PropertiesUI} can never
     * discover it.
     * @implSpec The expected value of this key is to be a boolean {@code true} value
     */
    public static final String UNSELECTABLE = "unselectable";
    /**
     * Tells the renderer when drawing lines in {@link RenderState#draw(Graphics2D)}
     * to set the stroke to a specific thickness.
     * @implSpec The expected value of this key is to be an {@link Integer}
     */
    public static final String RENDERER_STROKE_SIZE = "rendStokeSize";
    /**
     * Tells the renderer after drawing, to call your own post draw consumer.
     * @implSpec The expected value of this key is to be an {@link Consumer}
     * that consumes a {@link Graphics2D}
     */
    public static final String RENDERER_POST_DRAW = "renderPostDraw";
    /**
     * Marker flag that this instance (Whether it be {@link GObject} or {@link Pure}/{@link RenderState}
     * inheriting this property from it's parent) should not be trusted or otherwise in a specific context
     * is unreliable.
     * <p>
     *     An example would be {@link GPolygon} which allows drawing an outline of itself, however the
     *     user can change the triangulation method which invalidates those lines, making them unreliable
     *     as they may not actually represent the current state of the polygon.
     * </p>
     * @implSpec The expected value of this key is to be a boolean {@code true} value
     */
    public static final String VOLATILE = "volatile";
}
