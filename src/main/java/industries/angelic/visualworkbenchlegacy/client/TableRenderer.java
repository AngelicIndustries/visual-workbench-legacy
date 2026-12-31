package industries.angelic.visualworkbenchlegacy.client;

import java.util.Collection;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import industries.angelic.visualworkbenchlegacy.compat.Station;

// Draw only nonempty snapshots. No TESR is replaced on a host mod's tile.
final class TableRenderer extends RenderItem {

    TableRenderer() {
        setRenderManager(RenderManager.instance);
    }

    @Override
    public boolean shouldBob() {
        return false;
    }

    @Override
    public byte getMiniBlockCount(ItemStack stack, byte original) {
        return 1;
    }

    @Override
    public byte getMiniItemCount(ItemStack stack, byte original) {
        return 1;
    }

    void draw(Collection<Tabletop> tables, float partial) {
        Minecraft mc = Minecraft.getMinecraft();
        Frustrum camera = new Frustrum();
        double x = RenderManager.renderPosX, y = RenderManager.renderPosY, z = RenderManager.renderPosZ;
        camera.setPosition(x, y, z);
        float oldX = OpenGlHelper.lastBrightnessX, oldY = OpenGlHelper.lastBrightnessY;
        boolean framed = renderInFrame;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            mc.entityRenderer.enableLightmap(partial);
            RenderHelper.enableStandardItemLighting();
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_CULL_FACE);
            renderInFrame = true;
            float time = (mc.theWorld.getTotalWorldTime() % 100000L) + partial;
            for (Tabletop display : tables) {
                int tx = display.x, ty = display.y, tz = display.z;
                if (display.distanceSq(x, y, z) > 32 * 32 || !camera.isBoxInFrustum(tx, ty, tz, tx + 1, ty + 2, tz + 1))
                    continue;
                int light = mc.theWorld.getLightBrightnessForSkyBlocks(tx, ty + 1, tz, 0);
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 65535, light >>> 16);
                double top = display.height();
                GL11.glPushMatrix();
                try {
                    GL11.glTranslated(tx + .5 - x, ty + top - y, tz + .5 - z);
                    if (display.station == Station.POT) GL11.glScaled(.72, .8, .72);
                    GL11.glRotatef(display.turn.angle(partial), 0, 1, 0);
                    for (int i = 0; i < 9; i++) if (display.items[i] != null) drawItem(display.items[i], i, time);
                    if (Config.result && display.items[9] != null) drawItem(display.items[9], 9, time);
                } finally {
                    GL11.glPopMatrix();
                }
            }
        } finally {
            renderInFrame = framed;
            RenderHelper.disableStandardItemLighting();
            mc.entityRenderer.disableLightmap(partial);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, oldX, oldY);
            GL11.glPopAttrib();
        }
    }

    private void drawItem(EntityItem entity, int index, float time) {
        ItemStack stack = entity.getEntityItem();
        boolean block = stack.getItem() instanceof ItemBlock && RenderBlocks.renderItemIn3d(
            Block.getBlockFromItem(stack.getItem())
                .getRenderType());
        GL11.glPushMatrix();
        try {
            GL11.glColor4f(1, 1, 1, 1);
            float scale;
            if (index == 9) {
                GL11.glTranslated(0, .37 + .04 * Math.sin(time / 10), 0);
                GL11.glRotatef((float) Math.toDegrees(time / 20), 0, 1, 0);
                scale = block ? .95f : .65f;
            } else {
                double height = Config.flat ? (block ? .065 : .009)
                    : .09375 + Math.abs((time + index * 20) % 100 - 50) * .00025;
                GL11.glTranslated((index % 3 - 1) * .1875, height, (index / 3 - 1) * .1875);
                if (Config.flat) GL11.glRotatef(-90, 1, 0, 0);
                scale = block ? .4f : .34f;
            }
            GL11.glScalef(scale, scale, scale);
            if (!block) GL11.glTranslatef(0, -.102f, 0);
            doRender(entity, 0, 0, 0, 0, 0);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
