package com.j3d.gen.graph;

import com.j3d.StaticRefs;
import com.j3d.engine.math.CartesianPoint;
import com.j3d.engine.math.ScreenPoint;
import com.j3d.engine.scene.SceneObject;
import com.j3d.engine.scene.nodes.Thing;
import com.j3d.engine.scene.nodes.geometry.*;
import com.j3d.engine.scene.nodes.layer.Layer;
import com.j3d.gen.graph.plot.Layered;
import com.j3d.gen.graph.plot.PlotFilter;
import com.j3d.ui.engine.floating.graph.GraphPanel;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.HashSet;
import java.util.LinkedHashSet;

/**
 *
 * @author yetnt
 */
public class GraphManager {
    GraphPanel gp;
    Plot plot = new Plot();
    LinkedHashSet<GraphNode.DrawableNode> drawableNodes;
    public GraphManager(@NotNull GraphPanel gp) throws Exception {
        this.gp = gp;
        regenerate();
        (gp.getDrawPanel()).setConsumer((g) -> {
//            CartesianPoint point = new CartesianPoint(0, 0);
//            ScreenPoint point1 = point.toScreen(gp.newConversion());
//            g.fillOval(point1.x, point1.y, 20, 20);
//            CartesianPoint point2 = new CartesianPoint(10, 10);
//            ScreenPoint point3 = point2.toScreen(gp.newConversion());
//            g.fillOval(point3.x, point3.y, 20, 20);

            drawableNodes.forEach(drawableNode -> {
                Stroke s = g.getStroke();
                Color col = g.getColor();
                if (drawableNode instanceof GraphNode.Connection connection) {
                    Paint paint = g.getPaint();
                    ScreenPoint start = posToScreenPoint(connection.parentPoint());
                    ScreenPoint end = posToScreenPoint(connection.childPoint());
                    g.setPaint(
                            new GradientPaint(
                                    start.x, start.y,
                                    Color.RED,
                                    end.x, end.y,
                                    io.github.yetnt.utils.qol.Colours.alphaChannel(col, 100)
                            )
                    );
                    g.setStroke(new BasicStroke(2));
                    g.drawLine(start.x, start.y, end.x, end.y);
                    g.setPaint(paint);
                } else if (drawableNode instanceof GraphNode.DrawNode drawNode) {
                    ScreenPoint pos = posToScreenPoint(drawNode.point());
                    GraphNode<?> node1 = drawNode.node();
                    if (
                            node1.sceneObject() instanceof GObject &&
                            StaticRefs.throwIfNull(StaticRefs.getSceneManager())
                                    .getSelected()
                                    .contains(node1.sceneObject())
                    )
                        g.setColor(Color.RED);
                    SceneObject obj = node1.sceneObject();
                    switch (obj) {
                        case GTri _ -> {
                            // (x+1, y+1)
                            // (x-2, y)
                            // (x+1, y-1)
                            g.setColor(Color.CYAN);
                            g.fillPolygon(
                                    new int[]{pos.x + 5, pos.x - 6, pos.x + 5},
                                    new int[]{pos.y + 5, pos.y, pos.y - 5},
                                    3);
                        }
                        case GLine _ -> {
                            g.setColor(Color.ORANGE);
                            g.setStroke(new BasicStroke(3));
                            g.drawLine(pos.x - 5, pos.y, pos.x + 5, pos.y);
                        }
                        case GPolygon _ -> {
                            g.setColor(Color.PINK);
                            g.fillPolygon(
                                    new int[]{pos.x + 7, pos.x, pos.x - 7, pos.x},
                                    new int[]{pos.y, pos.y - 7, pos.y, pos.y + 7},
                                    4
                            );
                        }
                        case GCurve _ -> {
                            g.setColor(Color.YELLOW);
                            g.setStroke(new BasicStroke(3));
                            g.drawArc(
                                    pos.x - 10, pos.y - 5, 20, 20, 0, 135
                            );
                        }
                        case GPoint _ -> {
                            g.setColor(Color.WHITE);
                            g.fillOval(
                                    pos.x - 5, pos.y - 5, 10, 10
                            );
                        }
                        case GPolyline _ -> {
                            ScreenPoint startMdpt = new ScreenPoint(pos.x - 10, pos.y - 5);
                            ScreenPoint ctrl1 = new ScreenPoint(pos.x - 5, pos.y + 5);
                            ScreenPoint ctrl2 = new ScreenPoint(pos.x + 5, pos.y - 5);
                            ScreenPoint end = new ScreenPoint(pos.x + 10, pos.y + 5);

                            g.setStroke(new BasicStroke(3));
                            g.setColor(Color.GREEN);
                            g.drawLine(startMdpt.x, startMdpt.y, ctrl1.x, ctrl1.y);
                            g.drawLine(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y);
                            g.drawLine(ctrl2.x, ctrl2.y, end.x, end.y);
                        }
                        case null, default -> {
                            if (obj instanceof Thing) g.setColor(Color.BLUE.brighter());
                            else if (obj instanceof Layer) g.setColor(Color.GREEN.darker());
                            g.fillRect(pos.x - 5, pos.y - 5, 10, 10);
                        }
                    }
                }
                g.setStroke(s);
                g.setColor(col);
            });
        });
    }

    public void regenerate() throws Exception {
        plot.generate(new Layered(), new PlotFilter.Builder().build());
        drawableNodes = plot.plot();
    }

    @NotNull
    private ScreenPoint posToScreenPoint(@NotNull CartesianPoint cartesianPoint) {
        return cartesianPoint.toScreen(gp.newConversion());
    }
}
