package com.lord.mythical_creatures_port.client;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.electrifiedded.archaiclib.original.OriginalModAssets;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class OriginalWeaponModel extends ModelBase {
    private final List<ModelRenderer> parts = new ArrayList<>();
    private final boolean claw;
    private OriginalWeaponModel(boolean claw) {
        this.claw = claw;
        textureWidth = claw ? 512 : 256;
        textureHeight = 256;
    }

    static OriginalWeaponModel load(boolean claw) {
        String path = "twilightsparkle/basic/mob/" + (claw ? "GiantBearClaw" : "AlicornSword") + ".class";
        File[] jars = OriginalModAssets.folder().listFiles((dir, name) -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".jar"));
        if (jars == null) return null;
        for (File jar : jars) {
            try (ZipFile zip = new ZipFile(jar)) {
                ZipEntry entry = zip.getEntry(path);
                if (entry == null || entry.getSize() > 1000000) continue;
                try (InputStream stream = zip.getInputStream(entry)) {
                    ClassNode node = new ClassNode();
                    new ClassReader(stream).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                    OriginalWeaponModel model = new OriginalWeaponModel(claw);
                    for (MethodNode method : node.methods) if (method.name.equals("<init>") && method.desc.equals("()V")) model.readConstructor(method);
                    if (model.parts.size() != (claw ? 10 : 36)) throw new IllegalArgumentException("Unexpected model part count: " + model.parts.size());
                    MythicalCreaturesPort.LOGGER.info("Loaded {} original weapon model parts from {}", model.parts.size(), jar.getName());
                    return model;
                }
            } catch (Exception e) { MythicalCreaturesPort.LOGGER.warn("Could not read weapon geometry from {}", jar.getName(), e); }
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
                if (field.owner.endsWith("/ModelRenderer") && field.desc.equals("Z")) {
                    AbstractInsnNode value = previousReal(insn);
                    AbstractInsnNode target = previousReal(value);
                    if (target instanceof FieldInsnNode && created.containsKey(((FieldInsnNode)target).name)) {

                        created.get(((FieldInsnNode)target).name).mirror = number(value) != 0;
                    }
                }
            }
        }
        parts.addAll(created.values());
        for (ModelRenderer part : parts) if (part.cubeList.isEmpty()) throw new IllegalArgumentException("Empty cuboid");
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
    void draw(float scale) {
        if (claw) {
            net.minecraft.client.renderer.GlStateManager.enableBlend();
            net.minecraft.client.renderer.GlStateManager.tryBlendFuncSeparate(770,771,1,0);
            net.minecraft.client.renderer.GlStateManager.color(1F,1F,1F,.45F);
            for (int i=0;i<Math.min(2,parts.size());i++) parts.get(i).render(scale);
            net.minecraft.client.renderer.GlStateManager.color(1,1,1,1);
            net.minecraft.client.renderer.GlStateManager.disableBlend();
            for (int i=2;i<parts.size();i++) parts.get(i).render(scale);
        } else for (ModelRenderer part : parts) part.render(scale);
    }
}
