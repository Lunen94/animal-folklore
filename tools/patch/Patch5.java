import jdk.internal.org.objectweb.asm.*; import jdk.internal.org.objectweb.asm.tree.*; import java.nio.file.*; import java.util.*;
public class Patch5 {
  static final String P="com/example/animalfolklore/",G="com/example/animalfolklore/gear/DamageRules",RK="Lnet/minecraft/resources/ResourceKey;",EN="Lnet/minecraft/world/entity/Entity;",DS="Lnet/minecraft/world/damagesource/DamageSource;";
  static ClassNode read(String c) throws Exception { ClassNode n=new ClassNode(); new ClassReader(Files.readAllBytes(Path.of("cur/"+P+c+".class"))).accept(n,0); return n; }
  static void write(ClassNode n) throws Exception { ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS); n.accept(w); Path p=Path.of("new/"+n.name+".class"); Files.createDirectories(p.getParent()); Files.write(p,w.toByteArray()); System.out.println("  "+n.name); }
  static Object c(AbstractInsnNode n){ return n instanceof LdcInsnNode l?l.cst:n.getOpcode()==Opcodes.DCONST_1?(Object)1.0:null; }
  static void one(boolean b,String s){ if(!b) throw new RuntimeException(s); }
  static MethodNode with(ClassNode c,java.util.function.Predicate<MethodNode> p){ MethodNode r=null; for(var m:c.methods) if(p.test(m)){ one(r==null,"둘"); r=m; } one(r!=null,"없음"); return r; }
  static boolean has(MethodNode m,Object... v){ List<Object> l=new ArrayList<>(); for(var n:m.instructions) if(c(n)!=null) l.add(c(n)); return l.containsAll(List.of(v)); }
  static boolean field(MethodNode m,String f){ for(var n:m.instructions) if(n instanceof FieldInsnNode q&&q.name.equals(f)) return true; return false; }
  static void rep(MethodNode m,Object a,Object b){ int k=0; for(var n:m.instructions.toArray()) if(a.equals(c(n))){ m.instructions.set(n,new LdcInsnNode(b)); k++; } one(k==1,a+" "+k); System.out.println("    "+a+" -> "+b); }
  public static void main(String[] z) throws Exception {
    ClassNode n=read("gear/GearRegistry"); rep(with(n,m->has(m,11.0f)&&field(m,"QILIN_TOOL")),11.0f,15.0f); write(n);
    n=read("gear/BeastGear"); var q=with(n,m->has(m,13.0,14.0,1.6)&&field(m,"QILIN_TOOL")); rep(q,13.0,29.0); rep(q,14.0,30.0); write(n);
    n=read("caleuche/CaleucheRegistry"); rep(with(n,m->has(m,3.0f)&&field(m,"DIAMOND")),3.0f,2.0f); write(n);
    n=read("norse/NorseRegistry"); q=with(n,m->has(m,"gungnir",-2.6)&&!m.name.equals("<clinit>")); rep(q,1.0,21.0); int k=0;
    for(var i:q.instructions.toArray()) if(i instanceof MethodInsnNode mm&&mm.name.equals("rarity")){ InsnList l=new InsnList(); l.add(new IntInsnNode(Opcodes.BIPUSH,18)); l.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/world/item/Item$Properties","enchantable","(I)Lnet/minecraft/world/item/Item$Properties;",false)); q.instructions.insert(i,l); k++; } one(k==1,"rarity"); write(n);
    n=read("norse/OdinEntity"); q=with(n,m->m.name.equals("createAttributes")); rep(q,2600.0,2700.0); rep(q,20.0,23.0); k=0;
    for(var i:q.instructions.toArray()) if(i.getOpcode()==Opcodes.ARETURN){ InsnList l=new InsnList(); l.add(new FieldInsnNode(Opcodes.GETSTATIC,"net/minecraft/world/entity/ai/attributes/Attributes","ARMOR_TOUGHNESS","Lnet/minecraft/core/Holder;")); l.add(new LdcInsnNode(13.0)); l.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder","add","(Lnet/minecraft/core/Holder;D)Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;",false)); q.instructions.insertBefore(i,l); k++; } one(k==1,"odin"); write(n);
    n=read("combat/Desperation"); q=with(n,m->has(m,200.0f)); k=0;
    for(var i:q.instructions.toArray()) if(Float.valueOf(200).equals(c(i))){ // aload e, level, [boss, damageSources, boss, boss, indirectMagic], 200f
      AbstractInsnNode im=i.getPrevious(),b2=im.getPrevious(),b1=b2.getPrevious(),ds=b1.getPrevious(),b0=ds.getPrevious(); one(((MethodInsnNode)im).name.equals("indirectMagic")&&((MethodInsnNode)ds).name.equals("damageSources")&&b0 instanceof VarInsnNode,"desp");
      q.instructions.insertBefore(b0,new VarInsnNode(Opcodes.ALOAD,((VarInsnNode)b0.getPrevious()).var)); q.instructions.set(ds,new InsnNode(Opcodes.NOP)); q.instructions.set(b0,new FieldInsnNode(Opcodes.GETSTATIC,G,"TRUE_DAMAGE",RK));
      q.instructions.set(im,new MethodInsnNode(Opcodes.INVOKESTATIC,G,"source","(Lnet/minecraft/server/level/ServerLevel;"+RK+EN+EN+")"+DS,false)); k++; } one(k==1,"desp"+k); write(n);
    n=read("gear/BeastGear$VermilionBow"); q=with(n,m->m.name.equals("appendHoverText")&&(m.access&Opcodes.ACC_SYNTHETIC)==0); for(var i:q.instructions.toArray()) if(i.getOpcode()==Opcodes.RETURN){ InsnList l=new InsnList(); l.add(new VarInsnNode(Opcodes.ALOAD,1)); l.add(new VarInsnNode(Opcodes.ALOAD,4)); l.add(new MethodInsnNode(Opcodes.INVOKESTATIC,G,"tooltip","(Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;)V",false)); q.instructions.insertBefore(i,l); } write(n);
  } }
