package com.botato.blockhighlight;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

/**
 * Draws markers with vanilla's gizmo system. Gizmos submitted during a client tick
 * stay on screen until the next tick, and "always on top" gives the X-ray effect.
 */
public class BlockMarkerRenderer {

    public static boolean enabled = true;

    private static final double E = 0.002;
    private static final float LINE_WIDTH = 2.5f;
    private static final int FILL_ALPHA = 120;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(BlockMarkerRenderer::submit);
    }

    private static void submit(Minecraft mc) {
        if (!enabled || mc.level == null || mc.player == null) return;

        String dim = mc.level.dimension().identifier().toString();
        for (BlockMarker m : MarkerDataManager.getMarkersForDimension(dim)) {
            if (m.hidden) continue;

            AABB box = new AABB(m.x - E, m.y - E, m.z - E, m.x + 1 + E, m.y + 1 + E, m.z + 1 + E);
            int rgb = m.hexColor & 0xFFFFFF;

            if (m.renderFilled) {
                show(Gizmos.cuboid(box, GizmoStyle.fill((FILL_ALPHA << 24) | rgb)), m);
            }
            if (m.renderOutline) {
                show(Gizmos.cuboid(box, GizmoStyle.stroke(0xFF000000 | rgb, LINE_WIDTH)), m);
            }
        }
    }

    private static void show(GizmoProperties gizmo, BlockMarker m) {
        if (m.renderSeeThrough) gizmo.setAlwaysOnTop();
    }
}
