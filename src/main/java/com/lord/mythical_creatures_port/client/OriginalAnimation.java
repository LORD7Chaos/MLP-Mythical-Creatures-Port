package com.lord.mythical_creatures_port.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import com.lord.mythical_creatures_port.entity.LegacyCreature;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import java.util.*;


final class OriginalAnimation implements Opcodes {
    private static final Object MODEL = new Object(), ACTOR = new Object(), WORLD = new Object();
    private final Map<String,ModelRenderer> parts;
    private final Map<String,MethodNode> methods = new HashMap<>();
    private final String owner;
    private final float wingSpeed;
    private boolean attacking;
    private final CreatureVisualEffects visuals = new CreatureVisualEffects();
    private static final class PoseInfo { int arm; }
    private final Map<Entity,PoseInfo> poses = new WeakHashMap<>();
    private PoseInfo pose;
    private final Random random = new Random();
    OriginalAnimation(ClassNode source, Map<String,ModelRenderer> parts, float wingSpeed) {
        this.parts=parts; this.owner=source.name; this.wingSpeed=wingSpeed;
        for (MethodNode m:source.methods) if (m.name.equals("func_78088_a") || m.name.equals("func_78087_a") || isPoseHelper(m.name)) methods.put(m.name+m.desc,m);
        if (!methods.containsKey("func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V")) throw new IllegalArgumentException("Missing pose method");
    }
    private static boolean isPoseHelper(String name) { return name.equals("TailEvent") || name.equals("TailEvent2") || name.equals("TailEvent3") || name.equals("ManeEvent"); }
    void render(Entity entity,float f,float amount,float age,float yaw,float pitch,float scale,boolean draw) {
        pose = entity==null ? new PoseInfo() : poses.computeIfAbsent(entity, key -> new PoseInfo());
        attacking = entity instanceof LegacyCreature && ((LegacyCreature)entity).isPoseAttacking();
        try {
            run(methods.get("func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V"),new Object[]{MODEL,ACTOR,f,amount,age,yaw,pitch,scale},draw,0);
        } finally { if(draw) visuals.end(); }
    }
    private static Object pop(ArrayList<Object> stack) { return stack.remove(stack.size()-1); }
    private static float f(Object n) { return ((Number)n).floatValue(); }
    private static double d(Object n) { return ((Number)n).doubleValue(); }
    private Object read(FieldInsnNode i,Object receiver) {
        if(receiver==MODEL && i.owner.equals(owner)) {
            if(i.name.equals("wingspeed") && i.desc.equals("F")) return wingSpeed;
            ModelRenderer p=parts.get(i.name); if(p!=null && i.desc.endsWith("/ModelRenderer;")) return p;
        }
        if(receiver==pose && i.owner.equals("twilightsparkle/basic/mob/RenderInfo") && i.name.equals("ri1") && i.desc.equals("I")) return pose.arm;
        if(receiver==pose && i.owner.equals("twilightsparkle/basic/mob/RenderMinotaurInfo")) {
            if(i.name.equals("hipydisplayangle") && i.desc.equals("F")) return 0F;
            if(i.name.equals("thighdisplayangle") && i.desc.equals("[F")) return new float[2];
        }
        if(receiver==ACTOR && i.name.equals("field_70170_p")) return WORLD;
        if(receiver==WORLD && i.name.equals("field_73012_v")) return random;
        if(receiver instanceof ModelRenderer && i.owner.equals("net/minecraft/client/model/ModelRenderer") && i.desc.equals("F")) {
            ModelRenderer p=(ModelRenderer)receiver;
            switch(i.name) {
                case "field_78795_f": return p.rotateAngleX;
                case "field_78796_g": return p.rotateAngleY;
                case "field_78808_h": return p.rotateAngleZ;
                case "field_78800_c": return p.rotationPointX;
                case "field_78797_d": return p.rotationPointY;
                case "field_78798_e": return p.rotationPointZ;
            }
        }
        throw new IllegalArgumentException("Unsupported pose field: "+i.owner+"."+i.name);
    }
    private void write(FieldInsnNode i,Object receiver,Object value) {
        if(receiver==pose && i.owner.equals("twilightsparkle/basic/mob/RenderInfo") && i.name.equals("ri1") && i.desc.equals("I")) { pose.arm=((Number)value).intValue(); return; }
        if(!(receiver instanceof ModelRenderer) || !i.owner.equals("net/minecraft/client/model/ModelRenderer") || !i.desc.equals("F")) throw new IllegalArgumentException("Unsupported pose write");
        ModelRenderer p=(ModelRenderer)receiver; float v=f(value);
        switch(i.name) {
            case "field_78795_f": p.rotateAngleX=v; break;
            case "field_78796_g": p.rotateAngleY=v; break;
            case "field_78808_h": p.rotateAngleZ=v; break;
            case "field_78800_c": p.rotationPointX=v; break;
            case "field_78797_d": p.rotationPointY=v; break;
            case "field_78798_e": p.rotationPointZ=v; break;
            default: throw new IllegalArgumentException("Unknown pose field "+i.name);
        }
    }
    private void run(MethodNode m,Object[] args,boolean draw,int depth) {
        if(m==null || depth>4 || m.maxLocals>128) throw new IllegalArgumentException("Invalid pose method");
        Object[] locals=new Object[m.maxLocals]; System.arraycopy(args,0,locals,0,args.length);
        ArrayList<Object> stack=new ArrayList<>(); int steps=0;
        for(AbstractInsnNode pc=m.instructions.getFirst();pc!=null;) {
            if(++steps>20000 || stack.size()>128) throw new IllegalArgumentException("Pose limit exceeded");
            AbstractInsnNode next=pc.getNext(); int op=pc.getOpcode();
            switch(op) {
                case -1: break;
                case ACONST_NULL: stack.add(null); break;
                case ALOAD: case FLOAD: stack.add(locals[((VarInsnNode)pc).var]); break;
                case ASTORE: case FSTORE: locals[((VarInsnNode)pc).var]=pop(stack); break;
                case FCONST_0: case FCONST_1: case FCONST_2: stack.add((float)(op-FCONST_0)); break;
                case ICONST_M1: case ICONST_0: case ICONST_1: case ICONST_2: case ICONST_3: case ICONST_4: case ICONST_5: stack.add(op-ICONST_0); break;
                case BIPUSH: case SIPUSH: stack.add(((IntInsnNode)pc).operand); break;
                case LDC: Object c=((LdcInsnNode)pc).cst; if(!(c instanceof Number)) throw new IllegalArgumentException("Non numeric pose constant"); stack.add(c); break;
                case CHECKCAST: if(pop(stack)!=ACTOR) throw new IllegalArgumentException("Invalid actor cast"); stack.add(ACTOR); break;
                case FALOAD: {int index=((Number)pop(stack)).intValue(); float[] values=(float[])pop(stack); stack.add(values[index]); break;}
                case IF_ICMPEQ: case IF_ICMPNE: {int b=((Number)pop(stack)).intValue(),a=((Number)pop(stack)).intValue(); if(op==IF_ICMPEQ?a==b:a!=b) next=((JumpInsnNode)pc).label; break;}
                case DUP: stack.add(stack.get(stack.size()-1)); break;
                case DUP_X1: Object x=pop(stack),y=pop(stack); stack.add(x);stack.add(y);stack.add(x);break;
                case FADD: case FSUB: case FMUL: case FDIV: {float b=f(pop(stack)),a=f(pop(stack)); stack.add(op==FADD?a+b:op==FSUB?a-b:op==FMUL?a*b:a/b);break;}
                case DADD: case DSUB: case DMUL: case DDIV: {double b=d(pop(stack)),a=d(pop(stack));stack.add(op==DADD?a+b:op==DSUB?a-b:op==DMUL?a*b:a/b);break;}
                case DNEG: stack.add(-d(pop(stack)));break;
                case DCONST_0: case DCONST_1: stack.add((double)(op-DCONST_0));break;
                case FNEG: stack.add(-f(pop(stack)));break;
                case F2D: stack.add((double)f(pop(stack)));break;
                case D2F: stack.add((float)d(pop(stack)));break;
                case FCMPL: case FCMPG: case DCMPL: case DCMPG: {double b=d(pop(stack)),a=d(pop(stack));stack.add(Double.isNaN(a)||Double.isNaN(b)?(op==FCMPG||op==DCMPG?1:-1):a>b?1:a==b?0:-1);break;}
                case IFLE: case IFLT: case IFGE: case IFGT: case IFEQ: case IFNE: {int v=((Number)pop(stack)).intValue();if(op==IFLE?v<=0:op==IFLT?v<0:op==IFGE?v>=0:op==IFGT?v>0:op==IFEQ?v==0:v!=0) next=((JumpInsnNode)pc).label;break;}
                case GOTO: next=((JumpInsnNode)pc).label;break;
                case GETFIELD: stack.add(read((FieldInsnNode)pc,pop(stack)));break;
                case PUTFIELD: {Object value=pop(stack);write((FieldInsnNode)pc,pop(stack),value);break;}
                case GETSTATIC: {FieldInsnNode i=(FieldInsnNode)pc;if(!i.owner.equals("net/minecraft/client/renderer/OpenGlHelper") || !i.name.equals("field_77476_b")) throw new IllegalArgumentException("Static pose field");stack.add(0);break;}
                case INVOKESTATIC: case INVOKEVIRTUAL: case INVOKESPECIAL: {
                    MethodInsnNode i=(MethodInsnNode)pc; int count=Type.getArgumentTypes(i.desc).length; Object[] v=new Object[count+(op==INVOKESTATIC?0:1)];for(int j=v.length-1;j>=0;j--)v[j]=pop(stack);
                    if(i.owner.equals("net/minecraft/client/model/ModelRenderer") && i.name.equals("func_78785_a") && i.desc.equals("(F)V") && v[0] instanceof ModelRenderer) {if(draw)((ModelRenderer)v[0]).render(f(v[1]));}
                    else if(i.owner.equals("net/minecraft/client/model/ModelBase") && (i.name.equals("func_78088_a")||i.name.equals("func_78087_a")) && v[0]==MODEL) {   }
                    else if(i.owner.equals(owner) && (isPoseHelper(i.name)||i.name.equals("func_78087_a")) && v[0]==MODEL) run(methods.get(i.name+i.desc),v,draw,depth+1);
                    else if(i.owner.equals("twilightsparkle/basic/mob/MyIronWill") && i.name.equals("getRenderMinotaurInfo") && i.desc.equals("()Ltwilightsparkle/basic/mob/RenderMinotaurInfo;") && v[0]==ACTOR) stack.add(pose);
                    else if(i.owner.equals("twilightsparkle/basic/mob/MyToughGuy") && i.name.equals("getRenderInfo") && i.desc.equals("()Ltwilightsparkle/basic/mob/RenderInfo;") && v[0]==ACTOR) stack.add(pose);
                    else if(i.owner.equals("twilightsparkle/basic/mob/MyToughGuy") && i.name.equals("setRenderInfo") && i.desc.equals("(Ltwilightsparkle/basic/mob/RenderInfo;)V") && v[0]==ACTOR && v[1]==pose) { }
                    else if(i.owner.equals("java/util/Random") && i.name.equals("nextInt") && i.desc.equals("(I)I") && v[0]==random) stack.add(random.nextInt(((Number)v[1]).intValue()));
                    else if((i.owner.equals("twilightsparkle/basic/mob/MyToughGuy") || i.owner.equals("twilightsparkle/basic/mob/MyCrabzilla") || i.owner.equals("twilightsparkle/basic/mob/MyWindigo")) && i.name.equals("getAttacking") && i.desc.equals("()I") && v[0]==ACTOR) stack.add(attacking?1:0);
                    else if(i.owner.equals("org/lwjgl/opengl/GL11") && i.name.equals("glTranslatef") && i.desc.equals("(FFF)V")) { if(draw) GlStateManager.translate(f(v[0]),f(v[1]),f(v[2])); }
                    else if(i.owner.equals("org/lwjgl/opengl/GL11") && i.name.equals("glScalef") && i.desc.equals("(FFF)V")) { if(draw) GlStateManager.scale(f(v[0]),f(v[1]),f(v[2])); }
                    else if(i.owner.equals("java/lang/Math") && i.name.equals("toRadians") && i.desc.equals("(D)D")) stack.add(Math.toRadians(d(v[0])));
                    else if(i.owner.equals("net/minecraft/util/MathHelper") && i.name.equals("func_76126_a") && i.desc.equals("(F)F")) stack.add(MathHelper.sin(f(v[0])));
                    else if(i.owner.equals("net/minecraft/util/MathHelper") && i.name.equals("func_76134_b") && i.desc.equals("(F)F")) stack.add(MathHelper.cos(f(v[0])));
                    else if(i.owner.equals("java/lang/Math") && i.name.equals("cos") && i.desc.equals("(D)D")) stack.add(Math.cos(d(v[0])));
                    else if(i.owner.equals("java/lang/Math") && i.name.equals("sin") && i.desc.equals("(D)D")) stack.add(Math.sin(d(v[0])));
                    else if(i.owner.equals("java/lang/Math") && i.name.equals("abs") && i.desc.equals("(F)F")) stack.add(Math.abs(f(v[0])));
                    else if(i.owner.equals("java/util/Random") && i.name.equals("nextFloat") && i.desc.equals("()F") && v[0]==random) stack.add(random.nextFloat());
                    else if(i.owner.equals("org/lwjgl/opengl/GL11") && Arrays.asList("glPushMatrix()V","glPopMatrix()V","glEnable(I)V","glDisable(I)V","glBlendFunc(II)V","glColor4f(FFFF)V").contains(i.name+i.desc)) {
                        if(draw) {

                            if(i.name.equals("glEnable") && ((Number)v[0]).intValue()==3042) visuals.begin();
                            else if(i.name.equals("glDisable") && ((Number)v[0]).intValue()==3042) visuals.end();
                            else if(i.name.equals("glColor4f")) visuals.color(f(v[0]),f(v[1]),f(v[2]),f(v[3]));
                        }
                    }
                    else if(i.owner.equals("net/minecraft/client/renderer/OpenGlHelper") && i.name.equals("func_77475_a") && i.desc.equals("(IFF)V")) { if(draw) visuals.light(f(v[1]),f(v[2])); }
                    else throw new IllegalArgumentException("Unsupported pose call: "+i.owner+"."+i.name+i.desc);
                    break;
                }
                case RETURN: return;
                default: throw new IllegalArgumentException("Unsupported pose opcode "+op);
            }
            pc=next;
        }
    }
}
