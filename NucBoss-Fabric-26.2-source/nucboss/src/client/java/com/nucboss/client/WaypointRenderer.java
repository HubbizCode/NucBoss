package com.nucboss.client;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

public final class WaypointRenderer {
    public static boolean active = false;
    private static final RenderPipeline THROUGH_WALLS = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(net.minecraft.resources.Identifier.fromNamespaceAndPath("nucboss", "pipeline/waypoints_through_walls"))
                    .withDepthStencilState(Optional.empty()).build());
    private static final Vector4f WHITE = new Vector4f(1, 1, 1, 1);
    private static final Vector3f ZERO = new Vector3f();
    private static final Matrix4f IDENTITY = new Matrix4f();
    private static final StagedVertexBuffer BUFFER = new StagedVertexBuffer(() -> "NucBoss Waypoints", RenderType.SMALL_BUFFER_SIZE);
    private static List<Point> points = List.of();
    private static List<Point> extracted = List.of();

    private WaypointRenderer() {}
    public static void register() {
        LevelExtractionEvents.END_EXTRACTION.register(WaypointRenderer::extract);
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(WaypointRenderer::render);
    }
    public static void activate(double x, double y, double z) {
        int bx = (int)Math.floor(x), by = (int)Math.floor(y), bz = (int)Math.floor(z);
        points = List.of(new Point(bx + 4, by + 10, bz + 65),
                         new Point(bx + 29, by - 32, bz + 65),
                         new Point(bx + 29, by - 32, bz + 48));
        active = true;
    }
    public static void clear() { active = false; points = List.of(); }

    private static void extract(LevelExtractionContext context) {
        extracted = active ? List.copyOf(points) : List.of();
    }
    private static void render(LevelRenderContext context) {
        if (extracted.isEmpty()) { BUFFER.endFrame(); return; }
        RenderPipeline pipeline = THROUGH_WALLS;
        VertexFormat format = pipeline.getVertexFormatBinding(0);
        if (format == null) return;
        PrimitiveTopology topology = pipeline.getPrimitiveTopology();
        StagedVertexBuffer.Draw draw = BUFFER.appendDraw(format, topology,
                topology == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);
        PoseStack pose = context.poseStack();
        Vec3 camera = context.levelState().cameraRenderState.pos;
        pose.pushPose(); pose.translate(-camera.x, -camera.y, -camera.z);
        VertexConsumer out = BUFFER.getVertexBuilder(draw);
        float r = ((NucBossConfig.color >> 16) & 255) / 255f;
        float g = ((NucBossConfig.color >> 8) & 255) / 255f;
        float b = (NucBossConfig.color & 255) / 255f;
        for (Point p : extracted) {
            double x=p.x, y=p.y, z=p.z;
            if (NucBossConfig.beams) box(out, pose.last().pose(), x+0.43, y, z+0.43, x+0.57, y+128, z+0.57, r,g,b,0.28f);
            if (NucBossConfig.highlights) box(out, pose.last().pose(), x+0.25, y+0.25, z+0.25, x+0.75, y+0.75, z+0.75, r,g,b,0.42f);
            if (NucBossConfig.outlines) {
                double loX=x+0.20, hiX=x+0.80, loY=y+0.20, hiY=y+0.80, loZ=z+0.20, hiZ=z+0.80, t=0.045;
                box(out,pose.last().pose(),loX,loY,loZ,hiX,loY+t,loZ+t,r,g,b,1);
                box(out,pose.last().pose(),loX,hiY-t,loZ,hiX,hiY,loZ+t,r,g,b,1);
                box(out,pose.last().pose(),loX,loY,hiZ-t,hiX,loY+t,hiZ,r,g,b,1);
                box(out,pose.last().pose(),loX,hiY-t,hiZ-t,hiX,hiY,hiZ,r,g,b,1);
                box(out,pose.last().pose(),loX,loY,loZ,loX+t,hiY,loZ+t,r,g,b,1);
                box(out,pose.last().pose(),hiX-t,loY,loZ,hiX,hiY,loZ+t,r,g,b,1);
                box(out,pose.last().pose(),loX,loY,hiZ-t,loX+t,hiY,hiZ,r,g,b,1);
                box(out,pose.last().pose(),hiX-t,loY,hiZ-t,hiX,hiY,hiZ,r,g,b,1);
            }
        }
        pose.popPose();
        BUFFER.upload();
        StagedVertexBuffer.ExecuteInfo info = BUFFER.getExecuteInfo(draw);
        if (info != null) draw(Minecraft.getInstance(), info, pipeline);
        BUFFER.endFrame();
    }

    private static void box(VertexConsumer v, Matrix4fc m, double ax,double ay,double az,double bx,double by,double bz,float r,float g,float b,float a) {
        float x1=(float)ax,y1=(float)ay,z1=(float)az,x2=(float)bx,y2=(float)by,z2=(float)bz;
        face(v,m,x1,y1,z2,x2,y1,z2,x2,y2,z2,x1,y2,z2,r,g,b,a);
        face(v,m,x2,y1,z1,x1,y1,z1,x1,y2,z1,x2,y2,z1,r,g,b,a);
        face(v,m,x1,y1,z1,x1,y1,z2,x1,y2,z2,x1,y2,z1,r,g,b,a);
        face(v,m,x2,y1,z2,x2,y1,z1,x2,y2,z1,x2,y2,z2,r,g,b,a);
        face(v,m,x1,y2,z2,x2,y2,z2,x2,y2,z1,x1,y2,z1,r,g,b,a);
        face(v,m,x1,y1,z1,x2,y1,z1,x2,y1,z2,x1,y1,z2,r,g,b,a);
    }
    private static void face(VertexConsumer v, Matrix4fc m,float x1,float y1,float z1,float x2,float y2,float z2,float x3,float y3,float z3,float x4,float y4,float z4,float r,float g,float b,float a) {
        v.addVertex(m,x1,y1,z1).setColor(r,g,b,a); v.addVertex(m,x2,y2,z2).setColor(r,g,b,a);
        v.addVertex(m,x3,y3,z3).setColor(r,g,b,a); v.addVertex(m,x4,y4,z4).setColor(r,g,b,a);
    }
    private static void draw(Minecraft client, StagedVertexBuffer.ExecuteInfo info, RenderPipeline pipeline) {
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), WHITE, ZERO, IDENTITY);
        RenderTarget target = client.gameRenderer.mainRenderTarget();
        GpuTextureView color = target.getColorTextureView();
        if (color == null) return;
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "NucBoss waypoint rendering", color, Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(pipeline); RenderSystem.bindDefaultUniforms(pass); pass.setUniform("DynamicTransforms", transforms);
            pass.setVertexBuffer(0, info.vertexBuffer().slice()); pass.setIndexBuffer(info.indexBuffer(), info.indexType());
            pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
        }
    }
    private record Point(int x, int y, int z) {}
}
