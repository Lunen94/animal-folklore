# 옛 JAR 의 바깥 참조에서 컴파일용 빈 클래스를 만든다
import re,os,sys,collections,shutil
os.chdir("/home/claude/patch/v5")
P={"B":"byte","C":"char","D":"double","F":"float","I":"int","J":"long","S":"short","Z":"boolean","V":"void"}
def ty(d,i=0):
    a=0
    while d[i]=="[": a+=1;i+=1
    if d[i]=="L": j=d.index(";",i); t=d[i+1:j].replace("/",".").replace("$","."); i=j+1
    else: t=P[d[i]]; i+=1
    return t+"[]"*a,i
def desc(d):
    i=1;a=[]
    while d[i]!=")": t,i=ty(d,i);a.append(t)
    return a,ty(d,i+1)[0]
cls=collections.defaultdict(lambda:{"m":{},"f":{},"i":False})
allnames=set()
for l in open("refs.txt"):
    op,_,_k,ref=re.match(r"(\w+) (//) (Method|Field|InterfaceMethod) (.*)",l).groups()
    m=re.match(r'([\w/$]+)\."?([\w$<>]+)"?:(.*)',ref)
    if not m: continue
    o,n,d=m.groups()
    for x in re.findall(r"L([\w/$]+);",d): allnames.add(x)
    allnames.add(o)
    if _k=="Field": cls[o]["f"][n]=(ty(d)[0],"static" in op)
    else:
        c=cls[o]; c["i"]|=_k=="InterfaceMethod"; c["m"][(n,d)]="static" if op=="invokestatic" else c["m"].get((n,d),"")
exec(open("hier.py").read())   # SUP, GEN, EXTRA, IFACE, ENUM, REPLACE
names={x for x in allnames|set(cls)|set(SUP)|set(EXTRA) if x.startswith(("net/minecraft","net/neoforged","com/mojang","org/jspecify"))}
for x in list(names):
    while "$" in x: x=x.rsplit("$",1)[0]; names.add(x)
kids=collections.defaultdict(list)
for x in sorted(names):
    if "$" in x: kids[x.rsplit("$",1)[0]].append(x)
ok=lambda *t: all((lambda b: b in P.values() or b.startswith("java.") or b.replace(".","/") in {n.replace("$","/") for n in ()} or b in DOT)(y.rstrip("[]")) for y in t)
DOT={n.replace("/",".").replace("$",".") for n in names}
def isif(x): return (cls[x]["i"] if x in cls else False) or x in IFACE
def anc(x):
    r=[]; st=[y.split("<")[0] for y in SUP.get(x,[])]
    while st: y=st.pop().replace(".","/"); r.append(y); st+= [z.split("<")[0] for z in SUP.get(y,[])]
    return r
def body(x,top):
    s=x.rsplit("/",1)[1] if top else x.rsplit("$",1)[1]; I=isif(x); c=cls.get(x,{"m":{},"f":{}}); out=[]
    sup=[y.replace("/",".").replace("$",".") for y in SUP.get(x,[])]
    ext=[y for y,z in zip(sup,SUP.get(x,[])) if isif(z.split("<")[0])]; ex=[y for y,z in zip(sup,SUP.get(x,[])) if not isif(z.split("<")[0])]
    enum=x in ENUM
    h=f"public {'' if top else 'static '}{'enum' if enum else 'interface' if I else 'abstract class' if x in ABST else 'class'} {s}{GEN.get(x,'')}"
    if I and ext: h+=" extends "+",".join(ext)
    if not I:
        if ex: h+=" extends "+ex[0]
        if ext: h+=" implements "+",".join(ext)
    out.append(h+" {")
    if enum: out.append(",".join(ENUM[x])+";")
    skip=set()
    if x in EXTRA: out.append(EXTRA[x]); skip=set(re.findall(r"(\w+)\s*\(",EXTRA[x]))|set(re.findall(r"(\w+)\s*(?:=|;)",EXTRA[x]))
    for n,(t,st) in c["f"].items():
        if enum and n in ENUM[x] or n in skip: continue
        if not ok(t): continue
        v="null" if t not in P.values() else "false" if t=="boolean" else "0"
        out.append(f"public static {t} {n} = ({t}) {v};" if I or st else f"public {t} {n};")
    ctor=False; sn=s
    for (n,d),st in c["m"].items():
        a,r=desc(d)
        if not ok(r,*a): continue
        ps=",".join(f"{t} a{i}" for i,t in enumerate(a)); ps=ps.replace("java.lang.Object[] a%d"%(len(a)-1),"java.lang.Object... a%d"%(len(a)-1)) if a else ps
        if n=="<init>":
            if enum or sn in skip: continue
            if "$" in x and False: pass
            ctor|=not a; out.append(f"public {sn}({ps}) {{ super(); }}"); continue
        if n in skip or n in("getClass",) or enum and n in("values","valueOf","ordinal","name") : continue
        # 부모와 반환형이 다르면 그대로 둔다 (공변)
        ret="" if r=="void" else f"return ({r}) "+("false" if r=="boolean" else "0" if r in P.values() else "null")+";"
        if I: out.append(f"{'static' if st else 'default'} {r} {n}({ps}) {{ {ret} }}")
        else: out.append(f"public {st} {r} {n}({ps}) {{ {ret} }}")
    if not I and not enum and not ctor and sn not in skip: out.append(f"public {sn}() {{ super(); }}")
    if x in ADD: out.append(ADD[x])
    for k in kids[x]: out.append(body(k,False))
    return "\n".join(out)+"\n}"
shutil.rmtree("stubsrc",ignore_errors=True)
for x in names:
    if "$" in x: continue
    if x in REPLACE and REPLACE[x] is None: continue
    f="stubsrc/"+x+".java"; os.makedirs(os.path.dirname(f),exist_ok=True)
    open(f,"w").write("package "+x.rsplit("/",1)[0].replace("/",".")+";\n"+(REPLACE.get(x) or body(x,True)))
os.makedirs("stubsrc/it/unimi/dsi/fastutil/objects",exist_ok=True)
open("stubsrc/it/unimi/dsi/fastutil/objects/Object2IntMap.java","w").write("package it.unimi.dsi.fastutil.objects; public interface Object2IntMap<K> { interface Entry<K> extends java.util.Map.Entry<K,Integer> { int getIntValue(); } }")
print(len(names))
