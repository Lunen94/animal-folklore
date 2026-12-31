# build.py 가 불러 쓰는 새 시트 (2026-12-27). 수치는 facts.json(서버가 뽑은 값)과 발전과제 데이터에서 읽는다.
import re as _re2
def _inum(i, pat):
    for t in _F.tips(i):
        m = _re2.fullmatch(pat, t)
        if m: return m
_iname = {it["id"]: it["name"] for it in D["items"]}
# ---- 무기
_w = []
for _i, _v in _F.ITEMS.items():
    _mg = _inum(_i, r"마법 피해 (\d+)"); _el = _inum(_i, r"(불|물|바람|쇠|황금) 속성 피해 \+(\d+)"); _tr = _inum(_i, r"고정 피해 \+(\d+)")
    if not (_F.attr(_i, "attack_damage") or _mg or _el): continue
    _ph = None if _mg or _i in ("vermilion_bow", "cedar_forest_longbow", "wendigo_antler_bow", "imugi_fang_crossbow") else round(_F.attr(_i, "attack_damage") + 1, 2)
    _sp = None if _i in ("vermilion_bow", "cedar_forest_longbow", "wendigo_antler_bow", "imugi_fang_crossbow") else round(_F.attr(_i, "attack_speed") + 4, 2)
    _spec = [t for t in _F.tips(_i) if not _re2.fullmatch(r"마법 피해 \d+|(불|물|바람|쇠|황금) 속성 피해 \+\d+|고정 피해 \+\d+", t)]
    if _i == "kamaitachi_sickle": _el = (None, "바람", "2")   # 칼날이 맞붙은 상대에게도 맞는다 (CommonGear.BLADE_DAMAGE)
    if _i == "hundun_wand": _el = (None, "무작위", "9")
    _w.append([_iname.get(_i, _i), "마법" if _mg else "활" if _i in ("vermilion_bow", "cedar_forest_longbow", "wendigo_antler_bow", "imugi_fang_crossbow") else "근접", _ph, int(_mg[1]) if _mg else None, _el[1] if _el else "-", int(_el[2]) if _el else None, int(_tr[1]) if _tr else None, _sp, None, _v["durability"], "\n".join(_spec)])
_w.sort(key=lambda x: -((x[2] or 0) + (x[3] or 0) + (x[5] or 0) + (x[6] or 0)) * (x[7] or 1))
_ws = sheet("무기", ["무기", "종류", "물리", "마법", "속성", "속성 피해", "고정", "공격 속도", "초당 피해", "내구도", "특수 능력"], _w, [22, 8, 8, 8, 8, 9, 8, 9, 10, 9, 80])
for _r in range(2, len(_w) + 2):
    if _w[_r - 2][7]: _ws.cell(_r, 9, f"=(SUM(C{_r}:D{_r})+SUM(F{_r}:G{_r}))*H{_r}").number_format = "0.0"
_ws.cell(len(_w) + 3, 1, "초당 피해 = (물리 + 마법 + 속성 + 고정) × 공격 속도. 힘을 다 채워 때릴 때이고, 상대의 방어·저항·상성과 마법부여는 넣지 않았습니다. 주작 활은 화살 피해 1.5배에 불 12를 더합니다.").font = Font(name=F, italic=True)
# ---- 방어구
_SETN = {}
_a = []
_PART = {"helmet": "투구", "chestplate": "갑옷", "leggings": "각반", "boots": "신발", "hat": "투구", "coat": "갑옷", "pants": "각반", "shirt": "갑옷", "headscarf": "투구"}
_SLOTN = {"HEAD": "투구", "CHEST": "갑옷", "LEGS": "각반", "FEET": "신발"}
for _i, _v in _F.ITEMS.items():
    _at = [x.split("|") for x in _v.get("attributes", []) if x.startswith("armor|")]
    if not _at or _at[0][3] not in _SLOTN: continue
    _slot = _SLOTN[_at[0][3]]; _base = _re2.sub(r"_(helmet|chestplate|leggings|boots)$", "", _i)
    _four = all(f"{_base}_{p}" in _F.ITEMS for p in ("helmet", "chestplate", "leggings", "boots")) and _base != "qilin"
    _nmx = _iname.get(_i, _i)
    _set = _re2.sub(r"\s*(투구|두건|갑옷|흉갑|상의|각반|바지|레깅스|장화|신발|부츠|두루마기|머리쓰개)$", "", _iname.get(_base + "_leggings", _base)) if _four else "진화 갑옷" if _inum(_i, r"마법부여 최대 단계 \+(\d+)") else "-"
    _e = _inum(_i, r"(불|물|바람|쇠|황금) 속성 \+(\d+).*"); _m = _inum(_i, r"마법 방어 \+(\d+)%"); _p = _inum(_i, r"독 저항 \+(\d+)%")
    _spec = [t for t in _F.tips(_i) if not _re2.fullmatch(r"(불|물|바람|쇠|황금) 속성 \+\d+.*|마법 방어 \+\d+%|독 저항 \+\d+%|밀치기 저항 \+\d+%", t)]
    _a.append([_nmx, _set, _slot, _F.attr(_i, "armor"), round(_F.attr(_i, "armor_toughness"), 2), round(_F.attr(_i, "knockback_resistance"), 3), _e[1] if _e else "-", int(_e[2]) if _e else 0,
               int(_m[1]) / 100 if _m else 0, int(_p[1]) / 100 if _p else 0, _v["durability"], "\n".join(_spec)])
_so = {"투구": 0, "갑옷": 1, "각반": 2, "신발": 3}
_tot = {}
for _x in _a: _tot[_x[1]] = _tot.get(_x[1], 0) + _x[3] + _x[4]
_a.sort(key=lambda x: (x[1] == "-", x[1] == "진화 갑옷", -_tot[x[1]] if x[1] not in ("-", "진화 갑옷") else 0, x[1], _so[x[2]], x[3] + x[4]))
_ws = sheet("방어구", ["방어구", "세트", "부위", "방어", "강도", "밀치기 저항", "속성", "속성치", "마법 방어", "독 저항", "내구도", "특수 능력"], _a, [28, 22, 7, 7, 7, 10, 7, 8, 9, 8, 9, 70])
for _row in _ws.iter_rows(min_row=2, max_row=len(_a) + 1):
    for _c in (5, 8, 9): _row[_c].number_format = "0%"
_n = len(_a) + 1
_sets = list(dict.fromkeys(x[1] for x in _a if x[1] not in ("-", "진화 갑옷")))
_lang = __import__("json").load(open(__import__("os").path.join(__import__("os").path.dirname(__import__("os").path.abspath(__file__)), "../../src/main/resources/assets/animalfolklore/lang/ko_kr.json"), encoding="utf-8"))
_bon = {}
for _k, _v in _lang.items():
    if _k.startswith("set_bonus.animalfolklore."):
        _hn = _lang["item.animalfolklore." + _k.split(".")[2] + "_helmet"]; _bon[next(y[1] for y in _a if y[0] == _hn)] = _v
_bon["이무기 가죽"] = "두 벌: " + _lang["set_bonus_two.animalfolklore.imugi"] + " / 네 벌: " + _bon["이무기 가죽"] + ", 독에 걸리지 않음"
_bon.update({"요르문간드의 맹독": "용암에 다치지 않고, 독에 걸리지 않음"})
_rowsS = [[x] + [None] * 7 + [_bon.get(x, "")] for x in _sets]
_ws = sheet("방어구 세트", ["세트", "속성", "방어 합", "강도 합", "밀치기 저항 합", "속성치 합", "마법 방어 합", "내구도 합", "세트 효과 (네 부위)"], _rowsS, [24, 8, 9, 9, 13, 10, 12, 11, 60])
for _r, _x in enumerate(_sets, 2):
    _ws.cell(_r, 2, next(y[6] for y in _a if y[1] == _x))
    for _c, _col, _fmt in ((3, "D", "0"), (4, "E", "0.0"), (5, "F", "0%"), (6, "H", "0"), (7, "I", "0%"), (8, "K", "#,##0")):
        _ws.cell(_r, _c, f"=SUMIFS(방어구!${_col}$2:${_col}${_n},방어구!$B$2:$B${_n},$A{_r})").number_format = _fmt
_ws.cell(len(_sets) + 3, 1, "비교 기준 (바닐라): 다이아몬드 방어 20 · 강도 8 / 네더라이트 방어 20 · 강도 12").font = Font(name=F, italic=True)
# ---- 진화 갑옷
sheet("진화 갑옷", ["단계", "투구 (물)", "갑옷 (불)", "각반 (바람)", "신발 (쇠)", "상태 면역 확률", "그 속성 피해 감소", "이동·공격 속도", "마법부여 최대 단계", "속성치", "마법 방어", "밀치기 저항"], [
    [_t, _iname[_h], _iname[_c], _iname[_l], _iname[_b], *_v] for _t, _h, _c, _l, _b, _v in (
        ("1 하위신수", "flowing_frost_helmet", "heatproof_scale_chestplate", "storm_feather_leggings", "bristle_fur_boots", ("10%", "5%", "-", "+1", "18", "5%", "5%")),
        ("2 중간보스", "earth_turtle_flowing_frost_helmet", "blazing_heatproof_scale_chestplate", "thunder_storm_feather_leggings", "luwu_bristle_fur_boots", ("20%", "10%", "+5%", "+2", "26", "10%", "10%")),
        ("3 사방신", "black_tortoise_helmet", "vermilion_chestplate", "azure_dragon_leggings", "white_tiger_boots", ("40%", "20%", "+15%", "+3", "32", "15%", "15%")),
        ("4 기린", "qilin_helmet", "qilin_chestplate", "qilin_leggings", "qilin_boots", ("60%", "30%", "+20%", "+5", "황금 15", "15%", "20%")))] + [
    ["막는 상태", "둔화·빙결", "불붙음·시듦", "기절·마비", "출혈·속박"] + [""] * 7, ["속도가 오르는 때", "물속", "불붙음·네더", "비·뇌우", "달릴 때"] + [""] * 7], [14, 24, 24, 24, 24, 12, 13, 13, 13, 9, 9, 10])
# ---- 피해·속성 규칙
sheet("피해·속성 규칙", ["분류", "이름", "내용", "비고"], [
    ["피해 종류", "물리", "방어력으로 줄인다", "베기, 화살, 총, 출혈(방어력 절반)"], ["피해 종류", "마법", "마법 방어(%)로 줄인다", "독, 주술, 지팡이·완드·부채"],
    ["피해 종류", "속성", "속성 저항(%)으로 줄인다. 상성이 맞으면 1.15배. 방어력은 듣지 않는다", "불·물·바람·쇠·황금"], ["피해 종류", "고정", "무엇으로도 줄지 않는다", "시듦, 궁니르, 보스 즉사기"],
    ["상성", "불 < 물 < 바람 < 쇠 < 불", "이기는 속성으로 때리면 1.15배, 지는 속성은 그대로", "황금은 네 속성을 모두 이긴다"],
    ["등급별 속성 저항", "일반", "-20%", "마법 방어 0%"], ["등급별 속성 저항", "엘리트", "0%", "마법 방어 10%"], ["등급별 속성 저항", "상급 엘리트", "10%", "마법 방어 20%"], ["등급별 속성 저항", "중간보스", "20%", "마법 방어 40%"],
    ["등급별 속성 저항", "사방신", "35% (자기 속성 90%)", "마법 방어 40~70%"], ["등급별 속성 저항", "기린", "60% (황금 70%)", "마법 방어 65%. 몹마다 다른 값은 몬스터 시트에 있음"],
    ["방어구 속성치", "이기는 속성의 피해", "속성치만큼 % 감소", "한 벌 합: 1단계 30, 2단계 45, 사방신 60"], ["전용 규칙", "보호 마법부여", "적의 속성 공격에는 절반만 듣는다", "용암처럼 주인 없는 피해는 그대로"], ["방어구 속성치", "같은 속성의 피해", "속성치의 절반만큼 % 감소", ""], ["장신구", "속성 피해 +5%", "필방의 부리 반지(불), 검은 물결비단 망토(물), 번개 구슬 목걸이(바람), 가벼운 흰 범 허리띠(쇠)", ""],
    ["전용 마법부여", "갑옷 꿰뚫기", "단계마다 상대의 방어력·마법 방어가 줄여 주는 몫을 3% 무시 (최대 30%)", ""], ["전용 마법부여", "신수 사냥", "신수에게 단계마다 피해 +1.5", ""], ["전용 마법부여", "마력 증폭", "마법 무기의 마법 피해 단계마다 +6%", "날카로움 대신 붙음"]], [18, 26, 60, 44])
# ---- 날씨·환경
sheet("날씨·환경", ["분류", "이름", "효과", "막는 법 / 두 배 조건"], [
    ["날씨", "비", "이동 속도 -5%, 공격 속도 -5%", "지붕, 물 속성 방어구"], ["날씨", "비바람 (뇌우)", "이동 속도 -8%, 공격 속도 -8%", "지붕, 바람·물 속성 방어구"],
    ["날씨", "눈", "이동 속도 -8%, 채굴 속도 -10%", "지붕, 불 붙은 모닥불(4블록), 가죽옷, 쇠·불 속성 방어구"], ["날씨", "사막·악지의 한낮", "공격 속도 -5%, 채굴 속도 -10%", "그늘, 물속, 화염 저항, 불·물 속성 방어구"],
    ["날씨", "방어구로 막기", "1부위 = 절반, 2부위 = 완전히", "황금 속성(기린)은 모든 날씨를 막음. 하늘 아래에서만 걸리고 체력은 깎이지 않음"],
    ["환경", "숲·타이가", "이동 속도 +5%", "쇠 속성 방어구 2부위면 두 배"], ["환경", "들판", "공격 속도 +5%", "바람 속성 2부위면 두 배"], ["환경", "높은 산", "밀치기 저항 +10%", "바람 속성 2부위면 두 배"],
    ["환경", "사막·악지·사바나", "공격력 +5%", "불 속성 2부위면 두 배"], ["환경", "네더", "공격력 +5%", "불 속성 2부위면 두 배"], ["환경", "정글", "점프력 +10%", "바람 속성 2부위면 두 배"], ["환경", "엔드", "점프력 +10%", "황금 속성 2부위면 두 배"],
    ["환경", "바다·강·해변", "수영 속도 +15%", "물 속성 2부위면 두 배"], ["환경", "땅속 (Y 40 아래)", "채굴 속도 +10%", "쇠 속성 2부위면 두 배"], ["환경", "눈 덮인 땅", "방어력 +2", "쇠 속성 2부위면 두 배"], ["환경", "늪·버섯 들판", "행운 +1", "물 속성 2부위면 두 배"]], [10, 20, 36, 66])
# ---- 보스 피해 비교 (2026-12-30: 코드의 상수로 계산. 체력 절반 아래, 소환수 제외)
_dmg = [["필방", 0, 5.7, "외발 내려찍기", 27, "아니오", "0.8~1.9"], ["라이주", 20, 6.3, "번개 박치기", 30, "아니오", "1.1"], ["육오", 22, 5.1, "덮치기", 35, "예", "1.5"],
    ["혼돈", 15, 5.7, "덮쳐 내려찍기 (물리 21 + 무작위 속성 8)", 29, "물리만", "1.8"], ["궁기", 22, 4.0, "날아올라 덮치기 (물리 33 + 바람 12)", 45, "물리만", "1.5"], ["도올", 31, 9.5, "들이받기 (물리 38.4 + 불 12)", 50.4, "물리만", "1.2"], ["도철", 22, 7.2, "뿔 들이받기 (물리 30.8 + 쇠 12)", 42.8, "물리만", "1.1"],
    ["훔바바", 20, 7.3, "홍수 같은 외침 (물리 26 + 물 10)", 36, "물리만", "1.3"], ["아스피도켈론", 10.7, 3.9, "물기둥 분수 (물리 22.4 + 물 8)", 30.4, "물리만", "1"], ["파프니르", 24, 5.8, "몸통 돌진 (물리 36 + 쇠 12)", 48, "물리만", "1.2"], ["요르문간드", 22, 6.4, "용암 해일", 30.8, "아니오", "1.4"],
    ["수르트", 25, 4.2, "내려치기", 37.5, "아니오", "1.3"], ["펜리르", 24, 3.1, "덮침 (물리 33.6 + 쇠 14)", 47.6, "물리만", "1.6"], ["헬", 20, 3.2, "반쪽 저주 (물리 28 + 물 10)", 38, "물리만", "1.2"],
    ["주작", 0, 10.6, "급강하", 45, "아니오", "1.8"], ["현무", 0, 8.0, "돌진", 36, "예", "2.2"], ["백호", 0, 11.0, "덮치기", 57, "예", "1.5"], ["청룡", 0, 9.6, "낙뢰 (바람 41.6 + 마법 12)", 53.6, "아니오", "1.5"], ["이무기", 0, 9.3, "꼬리 내려치기 + 기절 3초", 45, "예", "0.75"],
    ["니드호그", 0, 8.2, "돌진 물기 (물리 50.4 + 물 12)", 62.4, "물리만", "1.6"], ["로키", 30, 2.5, "매 내리꽂기", 42, "예", "0.7"], ["토르", 24, 8.2, "천둥 내려찍기 (물리 30 + 번개 30)", 60, "물리만", "3"],
    ["기린", 22.7, 9.0, "번개 방출 (금신 폭발은 받은 피해의 절반)", 55, "아니오", "1.1"], ["용왕", 24, 9.2, "용왕의 노여움", 62, "아니오", "1.5"], ["오딘", 32, 34.7, "말 돌진", 62, "예", "0.8"]]
_MIX = {"토르": 30, "궁기": 12, "도올": 12, "도철": 12, "펜리르": 14, "혼돈": 8, "훔바바": 10, "아스피도켈론": 8, "파프니르": 12, "헬": 10, "니드호그": 12}   # 속성 몫
_rows = []
for _i, (_b, _m, _s, _k, _d, _ok, _t) in enumerate(_dmg, 2):
    _get = lambda c: f"=INDEX(몬스터!${c}:${c},MATCH($A{_i},몬스터!$B:$B,0))"
    _one = f"L{_i}*(1-MAX(20/5,20-L{_i}/4)/25)"
    _dia = f"=L{_i}" if _ok == "아니오" else f"={_d - _MIX[_b]}*(1-MAX(20/5,20-{_d - _MIX[_b]}/4)/25)+{_MIX[_b]}" if _b in _MIX else "=" + _one
    _rows.append([_b, _get("C"), _get("H"), _get("I"), _get("J"), _m, _s, f"=F{_i}+G{_i}", f"=C{_i}/20", None, _k, _d, _ok, _dia, _t])
for _r in _rows: del _r[8:10]
for _i, _r in enumerate(_rows, 2):
    _r[9] = _r[9]; _r[11] = _r[11].replace("L%d" % _i, "J%d" % _i)
_ws = sheet("보스 피해 비교", ["보스", "등급", "체력", "방어", "강도", "평타 (초당)", "기술 (초당)", "합 (초당)", "가장 센 한 방", "그 피해", "방어력이 통하나", "다이아 한 벌로 맞으면", "예고 (초)"], _rows, [14, 12, 9, 8, 8, 11, 11, 11, 42, 10, 14, 18, 12])
for _i in range(2, len(_rows) + 2):
    for _c in (6, 7, 8, 10, 12): _ws.cell(_i, _c).number_format = "0.0"
for _i, _t in enumerate(["맨몸으로 피하지 않고 계속 맞을 때의 계산값입니다. 체력 절반 아래의 센 상태 기준이고, 소환수는 뺐습니다.", "평타는 1초에 한 번(기린·용왕·아스피도켈론은 제 주기)으로 셌습니다. 주작·현무·백호는 몸에 닿아 있으면 초당 19~30이 더 들어옵니다.", "다이아 한 벌 = 방어 20, 강도 8, 인챈트 없음. 난이도 보통."]):
    _ws.cell(len(_rows) + 3 + _i, 1, _t).font = Font(name=F, italic=True)
# ---- 보스 발악·장치
sheet("보스 발악·장치", ["보스", "싸움터", "파훼 장치", "키 × 길이 (블록)", "비고"], [
    ["주작", "주작 화산", "물웅덩이 6, 돌 지붕 3", "몸길이 46 (꼬리깃 포함)", "발악 두 번"], ["필방", "주작 화산 / 필방 둥지", "물웅덩이", "8 × 8", ""], ["현무", "현무 물 돔", "화로 4, 높은 돌단 2, 돌 지붕 2", "18 × 34", "발악 두 번"],
    ["청룡", "청룡 고원", "피뢰침 기둥 6 (두 번째 발악은 발판 셋을 밟아 켬)", "몸길이 77", "발악 두 번"], ["라이주", "청룡 고원 / 라이주 신사 / 들판", "피뢰침 기둥 (들판이나 신사 밖에서는 발악 때 둘레에 4개 솟음, 직접 세운 피뢰침도 됨)", "늑대 모습 약 5", "발악 예고 8초, 시작할 때 마비·기절이 풀림"], ["백호", "백호 공동", "발악 때 솟는 바위 6", "15 × 35", "발악 한 번"],
    ["육오", "백호 공동 / 옥 정원", "-", "8 × 10", ""], ["토르", "콜로세움", "피뢰침 기둥 4, 지하 구덩이 4", "-", "발악 두 번"], ["수르트", "위그드라실 서쪽 홀", "지하 구덩이 3", "키 약 9", ""], ["요르문간드", "위그드라실 동쪽 홀", "깊은 물 우물 3", "-", ""],
    ["니드호그", "위그드라실 뿌리 방", "돌단 4", "-", ""], ["이무기", "이무기의 소", "물가 돌단 최대 4", "-", "두 번째 발악"], ["궁기", "궁기의 동굴", "발악 때 솟는 바위 4", "8 × 16", ""], ["훔바바", "숲 (싸움터 없음)", "발악 때 둘레 돌 지붕 4", "약 5", "끝나면 원래 지형으로"],
    ["도철", "도철의 보금자리", "-", "8 × 9", ""], ["도올", "도올의 보금자리", "-", "6 × 18", ""], ["혼돈", "혼돈의 보금자리", "-", "키 약 8", ""], ["펜리르", "나글파르 항구 광장", "-", "7 × 15", ""], ["헬", "나글파르 갑판", "-", "키 약 8", ""],
    ["기린", "기린의 신전", "-", "7 × 11", "발악 없음"], ["용왕·오딘·순임금", "-", "-", "-", "발악 없음"]], [16, 26, 44, 18, 24])
for _c in ("A",): wb["보스 발악·장치"].cell(24, 1, "발판: 밟으면 파랑. 발악 때 써야 할 장치는 초록 빛기둥으로 표시됩니다.").font = Font(name=F, italic=True)
# ---- 발전과제
_ad = os.path.join(_ROOT_REPO, "src/main/resources/data/animalfolklore/advancement"); _ar = []
for _tab in ("gear", "guardian", "norse", "craft"):
    _all = {os.path.basename(p)[:-5]: json.load(open(p, encoding="utf-8")) for p in glob.glob(f"{_ad}/{_tab}/*.json")}
    _tt = _F.text(_all["root"]["display"]["title"]); _kids = {}
    _seq = [l for l in open(os.path.join(_ROOT_REPO, "tools/advancement_gen.py"), encoding="utf-8")]
    _ord = {k: i for i, k in enumerate(k[len(f"advancements.animalfolklore.{_tab}."):-6] for k in _F.KO if k.startswith(f"advancements.animalfolklore.{_tab}.") and k.endswith(".title"))}
    for _k, _v in _all.items():
        if "parent" in _v: _kids.setdefault(_v["parent"].split("/")[-1], []).append(_k)
    def _walk(k, d):
        if k != "root":
            _ds = _all[k]["display"]; _ar.append([_tt, d, "　" * (d - 1) + _F.text(_ds["title"]), _F.text(_all[_all[k]["parent"].split("/")[-1]]["display"]["title"]) if d > 1 else "", {"task": "과제", "goal": "목표", "challenge": "도전"}[_ds.get("frame", "task")], _F.text(_ds["description"])])
        for c in sorted(_kids.get(k, []), key=lambda x: _ord.get(x, 999)): _walk(c, d + 1)
    _walk("root", 0)
sheet("발전과제", ["탭", "단계", "발전과제", "앞 단계", "종류", "설명 (재료·얻는 곳)"], _ar, [22, 7, 34, 24, 8, 80])
