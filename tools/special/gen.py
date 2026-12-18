import sys, json
pass
exec(open('/home/claude/animal-folklore/tools/sheet/restat.py').read())
exec(open('/home/claude/animal-folklore/tools/special/data.py',encoding='utf-8').read())
ko=json.load(open('/home/claude/animal-folklore/src/main/resources/assets/animalfolklore/lang/ko_kr.json',encoding='utf-8'))
order=list(R); g={}
for i,k in enumerate(order):
    g[k]='엘리트' if i<=order.index('dead_captain') else '상급 엘리트' if i<=order.index('mammoth') else '중간보스' if i<=order.index('kraken') else '사방신'
rows=[]; summ=[]
for idx,k in enumerate(order):
    name=ko[f'entity.animalfolklore.{k}']; atk=R[k][3]
    pats=D.get(k,[]); n=5+(idx%6)
    cnt={'약':0,'큰':0,'발악':0}
    if not pats and k not in A:
        rows.append([g[k],name,atk,'—','(해당 없음: 우호·비전투 몹)','','','','','','',''])
    for kind,pn,st,m,eff,tell in pats:
        cnt[kind]+=1
        a=atk if atk is not None else 32
        if isinstance(m,str): dmg=m if not m.isdigit() else m+' (고정)'
        elif m is None: dmg='피해 없음(보조·정보 기술)'
        elif kind=='약': dmg=f'{max(2,round(a*m))} (기본 공격의 절반)'
        else: dmg=f'{round(a*m)} (기본 공격 ×{m})'
        import re
        if (k,pn) in CD: cd=CD[(k,pn)]
        elif kind=='약':
            mm=re.search(r'(\d+(?:\.\d+)?)초마다',tell+eff)
            cd=(mm.group(1)+'초') if mm and '0.' not in mm.group(1)[:2] else {'엘리트':'6초','상급 엘리트':'5초','중간보스':'4초','사방신':'3초'}[g[k]]
        else: cd='최소 %s + 약패턴 %d회 후'%({'상급 엘리트':'20초','중간보스':'18초','사방신':'15초'}[g[k]],n)
        trig='쿨타임마다 사용' if kind=='약' else '쿨타임이 지나고 약패턴 횟수를 채우면'
        rows.append([g[k],name,a,kind,pn,st,dmg,eff,tell,cd,'',''])
    for pn,trig,typ,tell,eff,surv in A.get(k,[]):
        cnt['발악']+=1
        dm='체력 반칸만 남김 (고정 피해, 방어·포션 무시. 기믹으로 막으면 0)' if typ=='반칸형' else '즉사급 (방어 무시 100 이상. 기믹으로 막으면 0)'
        rows.append([g[k],name,atk if atk is not None else 32,'발악',pn,'신규',dm,eff,tell,trig+' (재사용 없음)',typ,surv])
    summ.append([g[k],name,atk if atk is not None else 32,cnt['약'],cnt['큰'],cnt['발악']])
# 검사
bad=[]
for gr,nm,a,w,b,s in summ:
    if gr=='엘리트' and (b or s): bad.append(nm)
    if gr=='중간보스' and nm!='슬레이프니르' and s!=1: bad.append(nm+' 발악')
    if gr=='사방신' and s<2: bad.append(nm+' 발악')
print('규칙 위반',bad)
print({gr:(sum(1 for r in summ if r[0]==gr),sum(r[3] for r in summ if r[0]==gr),sum(r[4] for r in summ if r[0]==gr),sum(r[5] for r in summ if r[0]==gr)) for gr in ('엘리트','상급 엘리트','중간보스','사방신')})
json.dump({'rows':rows,'summ':summ},open('/tmp/special_out.json','w'),ensure_ascii=False)
