package com.lord.mythical_creatures_port.client;

import com.electrifiedded.archaiclib.original.OriginalModAssets;
import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.lord.mythical_creatures_port.entity.LegacyCreature;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import java.io.File;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class OriginalCreatureModel extends ModelBase {
    private final Map<String, ModelRenderer> parts = new LinkedHashMap<>();
    private final Map<String, float[]> rest = new LinkedHashMap<>();
    private final LegacyCreature.Kind kind;
    private OriginalAnimation animation;
    private float wingSpeed = 1F;
    private boolean animationFailed;
    private OriginalCreatureModel(LegacyCreature.Kind kind) {
        this.kind = kind;
        textureWidth = textureHeight = kind.textureSize;
    }
    static OriginalCreatureModel load(LegacyCreature.Kind kind) {
        String path = "twilightsparkle/basic/mob/" + kind.modelClass + ".class";
        File[] jars = OriginalModAssets.folder().listFiles((dir, name) -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".jar"));
        if (jars == null) return null;
        for (File jar : jars) {
            try (ZipFile zip = new ZipFile(jar)) {
                ZipEntry entry = zip.getEntry(path);
                if (entry == null || entry.getSize() > 1000000 || entry.getSize() < 0) continue;
                try (InputStream stream = zip.getInputStream(entry)) {
                    ClassNode node = new ClassNode();
                    new ClassReader(stream).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                    OriginalCreatureModel model = new OriginalCreatureModel(kind);
                    for (MethodNode method : node.methods) {
                        if (method.name.equals("<init>") && (method.desc.equals("()V") || method.desc.equals("(F)V"))) model.readConstructor(method);
                    }
                    if (model.parts.size() != kind.partCount) throw new IllegalArgumentException("Unexpected model part count: " + model.parts.size());
                    model.animation = new OriginalAnimation(node, model.parts, model.wingSpeed);
                    model.parts.forEach((name, part) -> model.rest.put(name, new float[]{part.rotateAngleX,part.rotateAngleY,part.rotateAngleZ,part.rotationPointX,part.rotationPointY,part.rotationPointZ}));
                    try {
                        model.animation.render(null,0,0,0,0,0,.0625F,false);
                        model.animation.render(null,1,1,10,0,0,.0625F,false);
                    } catch (RuntimeException e) {
                        model.animationFailed=true;
                        MythicalCreaturesPort.LOGGER.warn("Original pose validation failed for {}",kind.id,e);
                    }
                    model.resetPose();
                    MythicalCreaturesPort.LOGGER.info("Loaded {} original model parts for {}", model.parts.size(), kind.id);
                    return model;
                }
            } catch (Exception e) { MythicalCreaturesPort.LOGGER.warn("Could not read creature geometry for {} from {}", kind.id, jar.getName(), e); }
        }
        return null;
    }
    private void readConstructor(MethodNode method) {
        Map<String, ModelRenderer> created = new LinkedHashMap<>();
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode)insn;
                boolean modelRenderer = call.owner.endsWith("/ModelRenderer");
                if (modelRenderer && call.name.equals("<init>") && call.desc.endsWith(";II)V")) {
                    AbstractInsnNode next = nextReal(insn);
                    if (!(next instanceof FieldInsnNode) || next.getOpcode() != Opcodes.PUTFIELD) continue;
                    float[] v = numbersBefore(insn, 2);
                    String field = ((FieldInsnNode)next).name;
                    ModelRenderer part = new ModelRenderer(this, (int)v[0], (int)v[1]);
                    part.setTextureSize(textureWidth, textureHeight);
                    created.put(field, part);
                } else if (modelRenderer && call.desc.startsWith("(FFFIII)")) {
                    float[] v = numbersBefore(insn, 6);
                    ModelRenderer part = findPart(insn, 6, created);
                    if (part != null) part.addBox(v[0],v[1],v[2],(int)v[3],(int)v[4],(int)v[5]);
                } else if (modelRenderer && call.desc.equals("(II)Lnet/minecraft/client/model/ModelRenderer;")) {
                    float[] v = numbersBefore(insn, 2);
                    ModelRenderer part = findPart(insn, 2, created);
                    if (part != null) part.setTextureSize((int)v[0], (int)v[1]);
                } else if (modelRenderer && call.desc.equals("(FFF)V")) {
                    float[] v = numbersBefore(insn, 3);
                    ModelRenderer part = findPart(insn, 3, created);
                    if (part != null) part.setRotationPoint(v[0],v[1],v[2]);
                } else if (call.desc.endsWith("/ModelRenderer;FFF)V")) {
                    float[] v = numbersBefore(insn, 3);
                    ModelRenderer part = findPart(insn, 3, created);
                    if (part != null) { part.rotateAngleX=v[0]; part.rotateAngleY=v[1]; part.rotateAngleZ=v[2]; }
                }
            } else if (insn instanceof FieldInsnNode && insn.getOpcode() == Opcodes.PUTFIELD) {
                FieldInsnNode field = (FieldInsnNode)insn;
                if (field.name.equals("wingspeed") && field.desc.equals("F")) wingSpeed=number(previousReal(insn));
                if (field.desc.equals("I") && field.name.equals("field_78090_t")) textureWidth=(int)number(previousReal(insn));
                if (field.desc.equals("I") && field.name.equals("field_78089_u")) textureHeight=(int)number(previousReal(insn));
                if (field.owner.endsWith("/ModelRenderer") && field.desc.equals("Z")) {
                    AbstractInsnNode value = previousReal(insn);
                    AbstractInsnNode target = previousReal(value);
                    if (target instanceof FieldInsnNode && created.containsKey(((FieldInsnNode)target).name)) {
                        created.get(((FieldInsnNode)target).name).mirror = number(value) != 0;
                    }
                }
            }
        }
        parts.putAll(created);
        for (ModelRenderer part : parts.values()) if (part.cubeList.isEmpty()) throw new IllegalArgumentException("Empty cuboid");
    }
    private static ModelRenderer findPart(AbstractInsnNode call, int skip, Map<String,ModelRenderer> parts) {
        AbstractInsnNode n=call;
        for (int i=0;i<=skip;i++) n=previousReal(n);
        return n instanceof FieldInsnNode ? parts.get(((FieldInsnNode)n).name) : null;
    }
    private static AbstractInsnNode previousReal(AbstractInsnNode n) {
        if (n == null) return null;
        do { n=n.getPrevious(); } while (n!=null && n.getOpcode()<0);
        return n;
    }
    private static AbstractInsnNode nextReal(AbstractInsnNode n) {
        do { n=n.getNext(); } while (n!=null && n.getOpcode()<0);
        return n;
    }
    private static float[] numbersBefore(AbstractInsnNode n,int count) {
        float[] out=new float[count];
        for (int i=count-1;i>=0;i--) { n=previousReal(n); out[i]=number(n); }
        return out;
    }
    private static float number(AbstractInsnNode n) {
        if (n instanceof LdcInsnNode && ((LdcInsnNode)n).cst instanceof Number) return ((Number)((LdcInsnNode)n).cst).floatValue();
        if (n instanceof IntInsnNode) return ((IntInsnNode)n).operand;
        if (n!=null && n.getOpcode()>=Opcodes.ICONST_M1 && n.getOpcode()<=Opcodes.ICONST_5) return n.getOpcode()-Opcodes.ICONST_0;
        if (n!=null && n.getOpcode()>=Opcodes.FCONST_0 && n.getOpcode()<=Opcodes.FCONST_2) return n.getOpcode()-Opcodes.FCONST_0;
        throw new IllegalArgumentException("Non-constant model parameter");
    }
    private void resetPose() {
        parts.forEach((name, part) -> { float[] r=rest.get(name); part.rotateAngleX=r[0]; part.rotateAngleY=r[1]; part.rotateAngleZ=r[2]; part.setRotationPoint(r[3],r[4],r[5]); });
    }
    @Override public void render(Entity entity,float limbSwing,float limbSwingAmount,float age,float headYaw,float headPitch,float scale) {
        if (!animationFailed) {
            net.minecraft.client.renderer.GlStateManager.pushMatrix();
            try { animation.render(entity,limbSwing,limbSwingAmount,age,headYaw,headPitch,scale,true); return; }
            catch (RuntimeException e) { animationFailed=true; MythicalCreaturesPort.LOGGER.warn("Original pose failed for {}",kind.id,e); resetPose(); }
            finally { net.minecraft.client.renderer.GlStateManager.popMatrix(); }
        }
        for (ModelRenderer part : parts.values()) part.render(scale);
    }
}
