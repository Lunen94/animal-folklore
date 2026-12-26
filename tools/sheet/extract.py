# 정리 엑셀용 데이터 뽑기: 생물 능력치·드랍·조합법·아이템 → data.json. 다음에 build.py로 엑셀을 만든다.
import json, os, re, glob
ROOT=os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))); JAVA=ROOT+"/src/main/java/com/example/animalfolklore"; RES=ROOT+"/src/main/resources"
BS={k:v for blk in re.findall(r"public static final float ([^;]+);", open(JAVA+"/entity/BossScale.java").read()) for k,v in re.findall(r"(\w+) = ([\d.]+)f", blk)}
ko=json.load(open(RES+"/assets/animalfolklore/lang/ko_kr.json"))
VAN={"leather":"가죽","rotten_flesh":"썩은 살점","gold_nugget":"금 조각","iron_nugget":"철 조각","kelp":"다시마","rabbit_hide":"토끼 가죽",
 "rabbit_foot":"토끼발","raw_iron":"철 원석","magma_cream":"마그마 크림"}
def iname(full):
    ns,i=full.split(":") if ":" in full else ("minecraft",full)
    if ns=="animalfolklore": return ko.get(f"item.animalfolklore.{i}") or ko.get(f"block.animalfolklore.{i}") or i
    return VAN.get(i, full)
# entities (설화 몹만: 바다 먹거리 물고기는 뺀다)
FISH={"mackerel","spanish_mackerel","tuna","prawn","scallop"}
E=[]
for reg in ("registry/ModEntities.java","sea/SeaMobs.java","palace/PalaceRegistry.java","qilin/QilinRegistry.java","aspido/AspidoRegistry.java","kraken/KrakenRegistry.java","imugi/ImugiRegistry.java","caleuche/CaleucheRegistry.java","midboss/MidbossRegistry.java","ghoul/GhoulRegistry.java","nightfolk/NightfolkRegistry.java","legend/LegendRegistry.java","beast/BeastRegistry.java","peril/PerilRegistry.java","friend/FriendRegistry.java"):
    ents=open(JAVA+"/"+reg).read()
    for m in re.finditer(r'registerEntityType\("(\w+)",\s*(\w+)::new,\s*MobCategory\.(\w+),\s*(?:builder|b) -> (?:builder|b)\.sized\(([^)]*)\)([^;]*);', ents, re.S):
        id_,cls,cat,size,rest=m.groups()
        if id_ in FISH: continue
        path=glob.glob(f"{JAVA}/**/{cls}.java", recursive=True)[0]
        src=open(path).read()
        consts=dict(re.findall(r"(\w+)\s*=\s*([\d.]+)f?;", src))
        blk=src[src.find("createAttributes"):]; blk=blk[:blk.find(";")+1]
        attrs={}
        for a,v in re.findall(r"Attributes\.(\w+),\s*([\w.]+)", blk):
            attrs[a]=float(consts.get(v,v).rstrip("f"))
        sz=[eval(re.sub(r"com\.example\.animalfolklore\.entity\.BossScale\.(\w+)", lambda m: BS[m.group(1)], x).replace("AspidochelonEntity.SINK","4.0").replace("f","")) for x in size.split(",")]
        _x=re.search(r"xpReward\s*=\s*(\d+)", src)
        E.append(dict(id=id_,cls=cls,cat=cat,name=ko.get(f"entity.animalfolklore.{id_}",id_),w=round(sz[0],2),h=round(sz[1],2),
                      fire="fireImmune" in rest,attrs=attrs,xpr=int(_x.group(1)) if _x else None))
# 신규 레지스트리 (mob("id", Cls::new, MobCategory.X, w, h, eye[, fire]) 형태)
for reg in ("kelite/KeliteRegistry.java","kfolk/KfolkRegistry.java","vermin/VerminRegistry.java","uelite/UeliteRegistry.java","wfolk/WfolkRegistry.java","norse/NorseRegistry.java","norse/dvergr/DvergrRegistry.java","ancient/AncientRegistry.java"):
    src_r=open(JAVA+"/"+reg).read()
    found=[m.groups() for m in re.finditer(r'= mob\("(\w+)",\s*(\w+)::new,\s*MobCategory\.(\w+),\s*([\d.]+)f,\s*([\d.]+)f,\s*([\d.]+)f(?:,\s*(true|false))?\)', src_r)]
    # 탄 사람 자리 등을 따로 정한 것: registerEntityType("id", Cls::new, MobCategory.X, b -> b.sized(w, h).eyeHeight(e)...);
    for m in re.finditer(r'registerEntityType\("(\w+)",\s*(\w+)::new,\s*MobCategory\.(\w+),\s*b -> b\.sized\(([\d.]+)f,\s*([\d.]+)f\)\.eyeHeight\(([\d.]+)f\)([^;]*);', src_r, re.S):
        found.append(m.groups()[:6]+("true" if "fireImmune" in m.group(7) else "false",))
    for id_,cls,cat,w,h,eye,fi in found:
        path=glob.glob(f"{JAVA}/**/{cls}.java", recursive=True)[0]
        src=open(path).read()
        consts=dict(re.findall(r"(\w+)\s*=\s*([\d.]+)f?;", src))
        i0=src.find("createAttributes"); blk=src[i0:]; blk=blk[:blk.find(";")+1]
        attrs={}
        for a,v in re.findall(r"Attributes\.(\w+),\s*([\w.]+)", blk):
            try: attrs[a]=float(consts.get(v,v).rstrip("f"))
            except ValueError: pass
        mb=re.search(r"base\(([\d.]+),\s*([\d.]+),\s*([\d.]+),\s*([\d.]+)\)", blk)
        if mb:
            attrs.update(MAX_HEALTH=float(mb.group(1)),ARMOR=float(mb.group(2)),ATTACK_DAMAGE=float(mb.group(3)),MOVEMENT_SPEED=float(mb.group(4)),KNOCKBACK_RESISTANCE=1.0,FOLLOW_RANGE=64.0,STEP_HEIGHT=1.5)
        xp=re.search(r"xpReward\s*=\s*(\d+)", src)
        E.append(dict(id=id_,cls=cls,cat=cat,name=ko.get(f"entity.animalfolklore.{id_}",id_),w=float(w),h=float(h),fire=(fi=="true"),attrs=attrs,xp=int(xp.group(1)) if xp else None))
# 멸종·설화 동물: 능력치는 AncientKind 열거형 (id, 체력, 속도, 방어, 공격, …)
_ak=open(JAVA+"/ancient/AncientKind.java").read()
for id_,hp,sp,ar,at in re.findall(r'\w+\("(\w+)",\s*([\d.]+),\s*([\d.]+),\s*([\d.]+),\s*([\d.]+),', _ak):
    for e in E:
        if e["id"]==id_:
            e["attrs"].update(MAX_HEALTH=float(hp),MOVEMENT_SPEED=float(sp),ARMOR=float(ar))
            if float(at)>0: e["attrs"]["ATTACK_DAMAGE"]=float(at)
            else: e["attrs"].pop("ATTACK_DAMAGE",None)
            if id_=="mammoth": e["attrs"]["KNOCKBACK_RESISTANCE"]=0.8; e["attrs"]["ARMOR_TOUGHNESS"]=7.0
# 니드호그의 일곱 뱀: 능력치는 NidSerpentEntity.Kind (id, 체력, 방어, 공격, 속도, 상급)
_ns=open(JAVA+"/norse/NidSerpentEntity.java").read()
for id_,hp,ar,at,sp,up in re.findall(r'\w+\("(\w+)",\s*([\d.]+),\s*([\d.]+),\s*([\d.]+),\s*([\d.]+),\s*(true|false)\)', _ns):
    for e in E:
        if e["id"]==id_:
            e["attrs"].update(MAX_HEALTH=float(hp),ARMOR=float(ar),ATTACK_DAMAGE=float(at),MOVEMENT_SPEED=float(sp),FOLLOW_RANGE=40.0,KNOCKBACK_RESISTANCE=0.6 if up=="true" else 0.3)
            e["xp"]=30 if up=="true" else 20
# 버섯들의 전쟁 (folk("id", w, h) + attributes(health, speed, attack, armor))
_mr=open(JAVA+"/mushroom/MushroomRegistry.java").read()
for id_,w,h in re.findall(r'folk\("(\w+)",\s*([\d.]+)f,\s*([\d.]+)f\)', _mr):
    m=re.search(r'put\(%s\.get\(\), WarFolkEntity\.attributes\(([\d.]+), ([\d.]+), ([\d.]+), ([\d.]+)\)([^;]*)' % id_.upper(), _mr)
    attrs=dict(MAX_HEALTH=float(m.group(1)),MOVEMENT_SPEED=float(m.group(2)),ATTACK_DAMAGE=float(m.group(3)),ARMOR=float(m.group(4)),FOLLOW_RANGE=32.0)
    kb=re.search(r'KNOCKBACK_RESISTANCE, ([\d.]+)', m.group(5))
    if kb: attrs["KNOCKBACK_RESISTANCE"]=float(kb.group(1))
    E.append(dict(id=id_,cls="WarFolkEntity",cat="CREATURE",name=ko.get(f"entity.animalfolklore.{id_}",id_),w=float(w),h=float(h),fire=False,attrs=attrs))
# loot
def cnt(fs):
    lo=hi=1; loot=None
    for f in fs or []:
        if f["function"].endswith("set_count"):
            c=f["count"]; lo,hi=(c["min"],c["max"]) if isinstance(c,dict) else (c,c)
        if "enchanted_count_increase" in f["function"] or "looting" in f["function"]:
            c=f["count"]; loot=(c["min"],c["max"]) if isinstance(c,dict) else (c,c)
    return lo,hi,loot
L={}
for p in glob.glob(RES+"/data/animalfolklore/loot_table/entities/*.json"):
    mob=os.path.basename(p)[:-5]; d=json.load(open(p)); rows=[]
    for pool in d.get("pools",[]):
        pc=[c.get("condition") for c in pool.get("conditions",[])]
        for e in pool.get("entries",[]):
            if e.get("type")!="minecraft:item": continue
            lo,hi,loot=cnt(e.get("functions"))
            conds=pc+[c.get("condition") for c in e.get("conditions",[])]
            chance=None; cb=None
            for c in pool.get("conditions",[])+e.get("conditions",[]):
                if "random_chance" in c.get("condition",""):
                    ch=c.get("chance"); 
                    if isinstance(ch,dict): chance=ch.get("value", ch)
                    else: chance=ch
                    if "enchanted" in c["condition"] or "unenchanted_chance" in c: 
                        chance=c.get("unenchanted_chance",chance); cb=c.get("enchanted_chance")
            _ni=sum(1 for x in pool.get("entries",[]) if x.get("type")=="minecraft:item"); _ro=pool.get("rolls",1)
            rows.append(dict(item=e["name"],name=iname(e["name"]),lo=lo,hi=hi,loot=loot,player="minecraft:killed_by_player" in conds,pick=_ni if (_ni>1 and _ro==1) else 0,
                             chance=chance,cb=cb))
    L[mob]=rows
# recipes
def ingname(x):
    if isinstance(x,list): return " 또는 ".join(ingname(i) for i in x)
    if isinstance(x,dict): x=x.get("item") or ("#"+x.get("tag",""))
    if x.startswith("#"): return {"#minecraft:coals":"석탄/목탄","#minecraft:planks":"판자(아무 종류)","#minecraft:logs":"원목(아무 종류)"}.get(x,x)
    return iname(x)
R=[]
for p in sorted(glob.glob(RES+"/data/animalfolklore/recipe/*.json")):
    d=json.load(open(p)); t=d["type"].split(":")[1]; res=d["result"]; rid=res["id"]; n=res.get("count",1)
    ings={}
    if "pattern" in d:
        for row in d["pattern"]:
            for ch in row:
                if ch!=" ": k=ingname(d["key"][ch]); ings[k]=ings.get(k,0)+1
        pat=" / ".join(r.replace(" ","·") for r in d["pattern"]); keys=", ".join(f"{k}={ingname(v)}" for k,v in d["key"].items())
    elif "ingredients" in d:
        for x in d["ingredients"]: k=ingname(x); ings[k]=ings.get(k,0)+1
        pat="모양 없음"; keys=""
    elif "ingredient" in d:
        ings[ingname(d["ingredient"])]=1; keys=""
        pat={"stonecutting":"석재 절단기","smelting":"화로","smoking":"훈연기","campfire_cooking":"모닥불","blasting":"용광로"}.get(t,t)
    elif "base" in d:
        for x in [v for v in (d.get("template"),d["base"],d["addition"]) if v]: k=ingname(x); ings[k]=ings.get(k,0)+1
        pat="대장장이 작업대"; keys=(f"견본={ingname(d['template'])}, " if d.get("template") else "")+f"바탕={ingname(d['base'])}, 더할 것={ingname(d['addition'])}"
    R.append(dict(file=os.path.basename(p),type=t,result=rid,rname=iname(rid),count=n,ings=ings,pattern=pat,keys=keys))
items=[]
for reg in ("registry/ModItems.java","ancient/AncientRegistry.java","sea/SeaMobs.java","palace/PalaceRegistry.java","mushroom/MushroomRegistry.java","qilin/QilinRegistry.java","gear/GearRegistry.java","aspido/AspidoRegistry.java","pet/PetRegistry.java","midboss/MidbossRegistry.java"):
    items+=re.findall(r'(?:register\w*Item|wardPiece|\bpiece|\bfood|\bbucket)\("(\w+)"', open(JAVA+"/"+reg).read())
seen=set(items)
for k in ko:
    if k.startswith(("item.animalfolklore.","block.animalfolklore.")):
        i=k.split(".")[-1]
        if i not in seen and not i.endswith("spawn_egg"): items.append(i); seen.add(i)
def tip(i):
    t=[]; n=0
    while f"tooltip.animalfolklore.{i}.{n}" in ko: t.append(ko[f"tooltip.animalfolklore.{i}.{n}"]); n+=1
    return " / ".join(t)
I=[dict(id=i,name=iname("animalfolklore:"+i),tip=tip(i)) for i in items]
json.dump(dict(entities=E,loot=L,recipes=R,items=I),open(os.path.join(os.path.dirname(os.path.abspath(__file__)),"data.json"),"w"),ensure_ascii=False,indent=1)
for e in E: print(e["name"],e["cat"],e["w"],e["h"],e["attrs"])
for k,v in L.items(): print(k,[(r["name"],r["lo"],r["hi"],r["loot"],r["player"],r["chance"],r["cb"]) for r in v])
for r in R: print(r["rname"],r["count"],r["type"],r["ings"])
print(len(I),"items")
