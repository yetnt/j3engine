/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.j3d.ui.engine.floating.graph;

import com.j3d.ui.engine.floating.grid2d.DrawablePanel;

/**
 *
 * @author yetnt
 */
public class GraphManager {
    GraphPanel gp;
    public GraphManager(GraphPanel gp) {
        this.gp = gp;
        ((DrawablePanel)gp.drawPanel).setConsumer((g) -> {
            g.drawOval(200, 200, 20, 20);
        });
    }
}
