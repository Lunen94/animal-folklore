#!/usr/bin/env python3
"""백택의 도감 힌트를 만든다: 몹마다 '사는 곳' 한 줄 (ko_kr, en_us 의 bestiary.animalfolklore.hint.<id>).

- 자연 생성 몹: data/animalfolklore/neoforge/biome_modifier/*_spawns.json 의 바이옴을 지역 이름으로 묶는다.
- 엘리트 만남 몹: entity/EliteEncounters.java 의 biomes(...) 와 밤·동굴·물 같은 조건을 읽는다.
- 그 밖(구조물·보스·부름·분신): 아래 MANUAL 에 직접 적는다.
다시 돌리면 기존 힌트 키를 지우고 새로 넣는다. 사용: python3 tools/bestiary_hints.py
"""
import glob
import json
import os
import re
from collections import OrderedDict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources")
LANG = os.path.join(RES, "assets/animalfolklore/lang")
PREFIX = "bestiary.animalfolklore.hint."

# 바이옴 → (한국어 지역, 영어 지역). 같은 지역끼리 묶인다.
GROUP = [
    (("forest", "flower_forest", "birch_forest", "old_growth_birch_forest"), ("숲", "forests")),
    (("dark_forest",), ("어두운 숲", "dark forests")),
    (("taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga", "snowy_taiga"), ("타이가", "taigas")),
    (("plains", "sunflower_plains"), ("평원", "plains")),
    (("meadow", "cherry_grove"), ("높은 풀밭", "meadows")),
    (("savanna", "savanna_plateau", "windswept_savanna"), ("사바나", "savannas")),
    (("desert",), ("사막", "deserts")),
    (("badlands", "eroded_badlands", "wooded_badlands"), ("악지", "badlands")),
    (("jungle", "sparse_jungle", "bamboo_jungle"), ("정글", "jungles")),
    (("swamp", "mangrove_swamp"), ("늪", "swamps")),
    (("river", "frozen_river"), ("강", "rivers")),
    (("beach", "stony_shore", "snowy_beach"), ("바닷가", "shores")),
    (("ocean", "lukewarm_ocean", "warm_ocean"), ("따뜻하거나 얕은 바다", "warm or shallow seas")),
    (("deep_ocean", "deep_lukewarm_ocean"), ("깊은 바다", "deep seas")),
    (("cold_ocean", "deep_cold_ocean", "frozen_ocean", "deep_frozen_ocean"), ("차가운 바다", "cold seas")),
    (("snowy_plains", "ice_spikes", "snowy_slopes", "grove"), ("눈 덮인 땅", "snowy lands")),
    (("jagged_peaks", "frozen_peaks", "stony_peaks"), ("높은 봉우리", "high peaks")),
    (("windswept_hills", "windswept_gravelly_hills", "windswept_forest"), ("바람 부는 언덕", "windswept hills")),
    (("lush_caves", "dripstone_caves", "deep_dark"), ("동굴", "caves")),
    (("mushroom_fields",), ("버섯 들판", "mushroom fields")),
    (("nether_wastes", "crimson_forest", "warped_forest", "soul_sand_valley", "basalt_deltas"), ("네더", "the Nether")),
]
B2G = {b: g for bs, g in GROUP for b in bs}

# 구조물·보스·부름·분신 (자연 생성이 아닌 몹)
MANUAL = {
    "aspidochelone": ("따뜻한 바다의 잠든 섬, 현무의 물 돔 가운데 방", "sleeping islands in warm seas; the Black Tortoise's water dome"),
    "bifang": ("악지·사바나 고원의 화산 둥지, 주작 화산 문 마당", "volcano nests in badlands; the Vermilion Bird's volcano gate"),
    "luwu": ("높은 봉우리의 산신각 마당, 백호 바위산 밑 공동", "mountain shrine yards on high peaks; the White Tiger's cavern"),
    "raiju": ("강·늪의 하늘섬, 청룡 회오리 산 꼭대기 입구, 뇌우 치는 밤의 들판", "sky islands over rivers; the Azure Dragon's peak; stormy nights"),
    "vermilion_bird": ("악지·사막의 거대 화산 분화구 (필방을 쓰러뜨린 뒤)", "the great volcano crater (after Bifang)"),
    "black_tortoise": ("바닷가에 반쯤 잠긴 물 돔 (아스피도켈론을 쓰러뜨린 뒤)", "the half-sunken water dome (after Aspidochelone)"),
    "white_tiger": ("침엽수 숲의 바위산 속 산신각 (육오를 쓰러뜨린 뒤)", "the shrine deep in the rock mountain (after Luwu)"),
    "azure_dragon": ("들판의 거꾸로 선 회오리 산 꼭대기 (라이주를 쓰러뜨린 뒤)", "atop the inverted whirlwind mountain (after Raiju)"),
    "qilin": ("엔드의 떠 있는 신전 (사방신의 진기 넷)", "the floating temple in the End (four guardian essences)"),
    "hundun": ("늪의 봉인 사당 아래", "beneath a sealed shrine in swamps"),
    "qiongqi": ("바람 부는 언덕의 봉인 사당 아래", "beneath a sealed shrine on windswept hills"),
    "taowu": ("악지의 봉인 사당 아래", "beneath a sealed shrine in badlands"),
    "taotie": ("사바나·평원의 봉인 사당 아래", "beneath a sealed shrine in savannas and plains"),
    "stand_in": ("시험용 대타 (체력 30, 보호 IV 다이아 풀셋, 날카 V 검, 무한 힘 V 활, 방패, 무한 황금사과): 서바이벌 플레이어처럼 중간보스·사방신 등장 판정을 낸다", "Test stand-in (30 HP, Protection IV diamond set, Sharpness V sword, Infinity Power V bow, shield, infinite golden apples): counts as a survival player for boss triggers"),
    "humbaba": ("오래된 타이가·어두운 숲을 지키며 돌아다님", "roams and guards old taigas and dark forests"),
    "garuda": ("정글의 보금자리", "a den in jungles"),
    "shun": ("사흉의 증표 넷을 지니고 하늘 아래 서면", "comes down when you carry all four tokens of the Four Perils"),
    "imugi": ("산골 폭포 아래 이무기의 소", "the Imugi's pool under a mountain waterfall"),
    "divine_dragon": ("승천한 이무기, 그 소 하늘 위", "the ascended Imugi, circling above its pool"),
    "dragon_king": ("깊은 바다 밑 용궁", "the undersea Dragon Palace"),
    "catfish_minister": ("깊은 바다 밑 용궁", "the undersea Dragon Palace"),
    "mermaid": ("바다 위 인어 섬 둘레", "around mermaid isles at sea"),
    "pincoya": ("새벽·해 질 녘의 바닷가", "shores at dawn and dusk"),
    "umibozu": ("밤의 깊은 바다, 현무의 물 돔", "deep seas at night; the Black Tortoise's water dome"),
    "caleuche": ("밤바다에서 배를 몰 때", "while sailing at night"),
    "dead_captain": ("칼레우체 유령선 위", "aboard the Caleuche"),
    "ghost_sailor": ("칼레우체 유령선 위", "aboard the Caleuche"),
    "kraken": ("깊은 바다에서 배를 몰 때", "while sailing deep seas"),
    "haetae": ("한옥 마을 대문 앞 석단", "on the stone plinth at hanok village gates"),
    "poludnitsa": ("한낮의 밭 근처", "near farmland at noon"),
    "tsar_gorokh": ("버섯 들판의 완두콩 전쟁", "the pea war in mushroom fields"),
    "pea_soldier": ("완두콩 차르를 따라", "with Tsar Gorokh"),
    "jiha_yeojanggun": ("마을 어귀 장승 (천하대장군의 짝)", "village-entrance totem poles (partner of Cheonha Daejanggun)"),
    "salamander": ("네더의 용암 둘레, 주작 화산 길목", "Nether lava; the Vermilion Bird's volcano path"),
    "fire_rat": ("네더, 주작 화산 길목", "the Nether; the Vermilion Bird's volcano path"),
    "bulgasari": ("어느 지역이든 깊은 동굴", "deep caves anywhere"),
    "jangsanbeom": ("높은 산·눈 덮인 비탈, 백호 바위산 깊은 곳", "mountains and snowy slopes; deep in the White Tiger's mountain"),
    "draugr": ("언 바닷가·눈 덮인 땅", "frozen shores and snowy lands"),
    "water_ghost": ("강·늪·바다의 물속, 현무의 물 돔", "underwater in rivers, swamps and seas; the water dome"),
    "harpy": ("바람 부는 언덕, 청룡 회오리 산 길", "windswept hills; the whirlwind mountain path"),
    "roc": ("낮 하늘의 사막·악지·언덕, 청룡 회오리 산 길", "daytime skies over deserts and hills; the whirlwind mountain"),
    "wyvern": ("바람 부는 언덕·봉우리, 청룡 회오리 산 길", "windswept hills and peaks; the whirlwind mountain"),
    "nue": ("밤의 숲, 백호 바위산", "forests at night; the White Tiger's mountain"),
    "troll": ("바람 부는 언덕·봉우리, 백호 바위산", "windswept hills and peaks; the White Tiger's mountain"),
    "werewolf": ("밤의 숲·타이가 (보름달에 잦다), 백호 바위산", "forests and taigas at night (more at full moon)"),
    "ningen": ("차가운 바다, 현무의 물 돔", "cold seas; the Black Tortoise's water dome"),
    "anansi": ("사바나·정글", "savannas and jungles"),
    "kelpie": ("강·늪·바닷가", "rivers, swamps and shores"),
    "basilisk": ("밤의 사막·악지", "deserts and badlands at night"),
    "cockatrice": ("밤의 평원·숲", "plains and forests at night"),
    "mokele_mbembe": ("늪·정글의 물가", "swamp and jungle waters"),
    "dvergr": ("네더 지하의 드베르그 대장장이 마을 (가끔 현무암 삼각주·네더 황무지)", "the dvergr smith villages under the Nether (sometimes basalt deltas, nether wastes)"),
    "fafnir": ("드베르그 마을 뒤 통로 끝의 보물 굴", "the hoard cave behind a dvergr village"),
    "fenrir": ("네더 용암 바다의 나글파르 항구 광장", "the Naglfar harbour plaza on the Nether lava sea"),
    "hel": ("나글파르 갑판", "the deck of Naglfar"),
    "loki": ("나글파르 배 안 창고", "the hold of Naglfar"),
    "hrymr": ("나글파르 둘레", "around Naglfar"),
    "modgudr": ("헬헤임으로 가는 다리 둘레", "by the bridge to Helheim"),
    "ganglot": ("헬의 곁 (헬의 하녀)", "at Hel's side (her maid)"),
    "ganglati": ("헬의 곁 (헬의 하인)", "at Hel's side (her servant)"),
    "hel_warrior": ("헬이 불러내는 망자", "the dead Hel calls forth"),
    "hel_demon": ("헬헤임의 작은 악마", "small demons of Helheim"),
    "surtr": ("네더 위그드라실의 서쪽 홀", "the west hall of Yggdrasil in the Nether"),
    "nidhogg": ("네더 세계수 뿌리의 제단", "the altar at the Nether world tree's roots"),
    "goinn": ("세계수 뿌리, 니드호그의 뱀", "the world tree's roots; Nidhogg's serpents"),
    "moinn": ("세계수 뿌리, 니드호그의 뱀", "the world tree's roots; Nidhogg's serpents"),
    "grabakr": ("세계수 뿌리, 니드호그의 뱀", "the world tree's roots; Nidhogg's serpents"),
    "grafvitnir": ("세계수 뿌리, 니드호그의 뱀", "the world tree's roots; Nidhogg's serpents"),
    "grafvolludr": ("세계수 뿌리, 니드호그의 뱀", "the world tree's roots; Nidhogg's serpents"),
    "ofnir": ("세계수 뿌리, 니드호그의 뱀", "the world tree's roots; Nidhogg's serpents"),
    "svafnir": ("세계수 뿌리, 니드호그의 뱀", "the world tree's roots; Nidhogg's serpents"),
    "jormungandr": ("네더 위그드라실의 동쪽 홀", "the east hall of Yggdrasil in the Nether"),
    "odin": ("네더 신전의 왕좌", "the throne of a Nether temple"),
    "sleipnir": ("네더 신전, 오딘 곁", "beside Odin in his Nether temple"),
    "thor": ("네더의 콜로세움", "the Nether colosseum"),
    "svadilfari": ("로키가 암말 모습일 때 불러낸다", "called by Loki in mare form"),
    "gumiho_clone": ("구미호의 분신", "the Gumiho's clone"),
    "simurgh_totem": ("시무르그의 깃털로 세운다", "raised with a Simurgh feather"),
}
SPIRIT = ("영혼 노리개에 깃드는 영물", "a spirit dwelling in a soul charm")


def groups(biomes):
    ko, en = OrderedDict(), OrderedDict()
    for b in biomes:
        b = b.split(":")[-1]
        if b == "#minecraft:is_overworld" or b == "is_overworld":
            ko["오버월드 어디든"] = 1
            en["anywhere in the Overworld"] = 1
            continue
        g = B2G.get(b)
        if g:
            ko[g[0]] = 1
            en[g[1]] = 1
    return list(ko), list(en)


def main():
    spawn = {}
    for f in glob.glob(os.path.join(RES, "data/animalfolklore/neoforge/biome_modifier/*.json")):
        d = json.load(open(f, encoding="utf-8"))
        b = d.get("biomes")
        sp = d.get("spawners") or d.get("spawner")
        if isinstance(sp, dict):
            sp = [sp]
        bl = b if isinstance(b, list) else [b] if isinstance(b, str) else []
        for s in sp or []:
            spawn.setdefault(s["type"].split(":")[1], []).extend(bl)
    ko_lang = json.load(open(os.path.join(LANG, "ko_kr.json"), encoding="utf-8"), object_pairs_hook=OrderedDict)
    en_lang = json.load(open(os.path.join(LANG, "en_us.json"), encoding="utf-8"), object_pairs_hook=OrderedDict)
    ents = [k.split(".")[-1] for k in ko_lang if k.startswith("entity.animalfolklore.")]
    hints = {}
    for e in ents:
        if e in MANUAL:
            hints[e] = MANUAL[e]
        elif e.startswith("spirit_"):
            hints[e] = SPIRIT
        elif e in spawn:
            k, n = groups(spawn[e])
            if k:
                hints[e] = ("·".join(k[:4]) + (" 등" if len(k) > 4 else ""), ", ".join(n[:4]) + (" and more" if len(n) > 4 else ""))
    for lang, idx in ((ko_lang, 0), (en_lang, 1)):
        for k in [k for k in lang if k.startswith(PREFIX)]:
            del lang[k]
        for e in ents:
            if e in hints:
                lang[PREFIX + e] = hints[e][idx]
    for name, lang in (("ko_kr.json", ko_lang), ("en_us.json", en_lang)):
        with open(os.path.join(LANG, name), "w", encoding="utf-8") as f:
            json.dump(lang, f, ensure_ascii=False, indent=2)
            f.write("\n")
    missing = [e for e in ents if e not in hints]
    print(f"힌트 {len(hints)} / {len(ents)}, 없음: {' '.join(missing)}")


if __name__ == "__main__":
    main()
