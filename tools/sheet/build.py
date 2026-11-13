# 정리 엑셀 만들기 (설명 문구는 이 파일 안의 표에서 고친다). python3 extract.py && python3 build.py
import json
from openpyxl import Workbook
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter

D = json.load(open(__import__("os").path.join(__import__("os").path.dirname(__import__("os").path.abspath(__file__)), "data.json")))
VAN = {"diamond_helmet": "다이아몬드 투구", "diamond_chestplate": "다이아몬드 흉갑", "diamond_leggings": "다이아몬드 레깅스", "diamond_boots": "다이아몬드 부츠", "white_wool": "흰색 양털", "lightning_rod": "피뢰침", "lapis_block": "청금석 블록", "diamond_block": "다이아몬드 블록",
       "bamboo": "대나무", "nautilus_shell": "앵무조개 껍데기", "prismarine_crystals": "프리즈머린 수정", "turtle_scute": "거북 인갑",
       "heart_of_the_sea": "바다의 심장", "blue_ice": "푸른 얼음", "iron_ingot": "철 주괴", "stick": "막대기", "string": "실",
       "iron_sword": "철 검", "glowstone": "발광석", "sunflower": "해바라기", "blue_dye": "파란색 염료", "pink_dye": "분홍색 염료",
       "gold_ingot": "금 주괴", "honey_bottle": "꿀이 든 병", "golden_apple": "황금 사과", "blaze_powder": "블레이즈 가루",
       "brick": "벽돌", "sweet_berries": "달콤한 열매", "glow_berries": "발광 열매", "elytra": "겉날개", "black_wool": "검은색 양털",
       "soul_lantern": "영혼 랜턴", "soul_torch": "영혼 횃불", "wheat": "밀", "paper": "종이", "yellow_dye": "노란색 염료",
       "redstone": "레드스톤 가루", "ink_sac": "먹물 주머니", "glow_ink_sac": "발광 먹물 주머니", "magma_block": "마그마 블록",
       "blaze_rod": "블레이즈 막대", "iron_block": "철 블록", "cooked_beef": "스테이크", "bone_block": "뼈 블록"}


def nm(s):
    return VAN.get(s.replace("minecraft:", ""), s) if s.startswith("minecraft:") else s


# ------------------------------------------------------------------ 몬스터 정보 (README·코드에서 정리)
# id: (등급, 성향, 기원, 출현, 면역·저항, 주요 능력·공격, 거는 상태 효과, 약점·공략, 경험치)
M = {
 "vermilion_bird": ("사방신급", "적대", "한국·고구려 사신도 (남쪽·불)",
    "화산 둥지(악지·사막) 제단에 주작의 공물을 바치면 남쪽 하늘에서 날아옴",
    "불·용암·낙하·익사 피해 무시, 넉백 100%, 신수의 저항(움직임·이로운 효과 막음, 해로운 효과 시간 절반)",
    "불꽃 숨결 0.5초마다 8+불(2.5초) / 급강하 반경 6 폭발 최대 30 / 깃털 뿌리기 16장 착지 1.5초 뒤 폭발 12 / 몸통 접촉 10 / "
    "2단계(50%↓): 불비(불기둥 8개, 20), 타오르는 열기(반경 36, 1초마다 2, 방어 무시) / 불사: 처음 쓰러지면 체력 40%로 부활(3초 무적) / "
    "쉬기: 상대 없으면 내려앉아 1초마다 1% 회복, 받는 피해 1/20", "불(화염), 열기 피해",
    "머리 1.5배 약점. 2단계 전 화염 저항 물약 필수(화완포 두루마기·살라만더 장갑 둘 다 차면 열기 차단). 공중이라 원거리 무기", 500),
 "black_tortoise": ("사방신급", "적대", "한국·고구려 사신도 (북쪽·물)",
    "깊은 바다 해저 신전 제단에 현무의 공물 → 북쪽 연못에서 솟아오름",
    "넉백 100%, 신수의 저항, 2단계 침수 중(약 6초) 무적",
    "등딱지 숨기 3.5초(피해 1/10, 직접 때린 상대에게 절반 반사, 투사체 제외, 나오며 충격파 10) / 해일 구르기 물결 고리 14+느림 / "
    "얼음 가시 16+느림 II / 뱀의 독니 12+독 II / 냉기 숨결 사거리 26, 0.25초마다 4+느림 II+얼어붙음 / 접촉 8 / "
    "2단계: 신전 침수 → 수중전, 소용돌이 18, 돌진 18, 혹한(1초마다 냉기 2, 방어 무시) / 쉬기: 등딱지에 숨어 피해 1/20",
    "느림 II, 독 II, 얼어붙음, 냉기 피해",
    "머리 1.5배·뱀 머리 1.25배 약점. 가장 단단함(방어 30). 2단계는 수중 호흡 필요(갓파의 접시 등). 해일은 점프로 피함", 500),
 "white_tiger": ("사방신급", "적대", "한국·고구려 사신도 (서쪽·쇠)",
    "높은 산봉우리 산신각 제단에 백호의 공물 → 서쪽 굴에서 뛰쳐나옴",
    "낙하·끼임 피해 무시, 넉백 100%, 신수의 저항, 출혈 면역(쇠의 영역)",
    "덮치기 반경 5.5, 18+출혈 / 발톱 연타 3회 10+출혈 / 꼬리 휘두르기(뒤쪽) 12+크게 밀침 / 포효 1.5초 굳힘+어둠, 4 / 접촉 6 / "
    "2단계: 쇠칼날 비 14+출혈, 쇠창살 12+띄움+출혈, 칼바람(1초마다 2, 방어 무시) / 쉬기: 엎드려 1초마다 1% 회복",
    "출혈, 어둠, 칼바람 피해",
    "머리 1.5배 약점. 덮치기 예고(몸 낮추기) 때 옆으로. 쇠바늘 팔찌·흰 털 망토 둘 다 차면 칼바람·출혈 차단", 500),
 "azure_dragon": ("사방신급", "적대", "한국·고구려 사신도 (동쪽·하늘·날씨)",
    "강·늪 위 약 120블록 하늘섬 제단에 청룡의 공물 → 동쪽 구름이 걷히며 나타남",
    "낙하·번개·끼임·익사 피해 무시, 넉백 100%, 신수의 저항, 마비·기절 면역(번개의 영역), 등장·폭풍 전환 연출 중 무적",
    "1단계(맑음): 번개 숨결 사거리 44, 0.25초마다 4+마비 / 바람의 칼날 3개 10+밀침 / "
    "2단계(뇌우): 번개 두르기(1초마다 2, 3초마다 마비 1겹), 낙뢰 5곳 14+마비 2겹, 바람 칼날 5개 / 쉬기: 구름 속 1초마다 1% 회복 / "
    "날씨를 월드 전체로 바꿈", "마비(5겹이면 기절 2초), 번개 피해",
    "머리 1.5배 약점. 땅에 내려오지 않아 활·쇠뇌·총 등 원거리 필수", 500),
 "haetae": ("중간보스급", "중립", "한국 설화 (시비·선악을 가리는 수호수)",
    "한옥 마을 석상: 중간 마을 남문 2마리, 큰 마을 남문·북문 4마리, 작은 마을 없음",
    "석상일 때 모든 공격 무효, 불 면역, 넉백 100%",
    "마을 주민·가축·골렘이 공격당하거나 석상을 때리면 각성 / 8초마다 0.75초 예고 뒤 등 뒤로 순간이동 기습 24 → 뿔에 꿰어 3초간 0.5초마다 할퀴기 7 / "
    "앞발 18 / 4칸 벽 도약 / 5초마다 주변 12블록 불 끄기 / 마을 몬스터 선제공격 / 위협이 사라지면 10초 뒤 석상으로 돌아가 회복",
    "", "붙잡힌 동안 40 이상 피해를 주면 놓침. 포효(예고)가 들리면 움직이기", 0),
 "bulgasari": ("상급 엘리트급", "중립", "한국 설화 (고려 말, 쇠를 먹는 괴물)",
    "동굴 깊은 곳(높이 40 아래) 드물게",
    "넉백 저항 80%",
    "쇠를 먹고 자람(맨눈에 보이는 철광석·떨어진 쇠붙이): 최대 2배, 체력 160→240, 방어 12→18, 공격 14→21 / 맞으면 쇠·사슬 장비 내구도 3배 소모",
    "", "쇠 근접 무기 피해 절반(무기 내구도 3배 소모), 불 피해 3배. 총·투사체는 그대로", 40),
 "jangsanbeom": ("상급 엘리트급", "적대", "한국 도시 괴담",
    "산(초원·숲 고지·눈 비탈·봉우리·바람 부는 언덕·벚꽃 숲)의 어두운 밤, 드물게 혼자", "",
    "아주 빠른 네 발 질주·덮치기 16+출혈 3초 / 눈을 마주치면 0.3배 속도로 멈칫 / 안 보일 때 사람 흐느낌·신음·발소리·문소리 흉내",
    "출혈", "똑바로 바라보며 상대하기", 50),
 "phoenix": ("엘리트급", "우호", "서양 설화 (재에서 다시 태어나는 불새)",
    "사바나 고원·바람 부는 사바나·악지 드물게 1마리",
    "불·용암·낙하 피해 무시",
    "불사의 환단으로 길들이기(1/3) / 주인 따라다니며 할퀴기+불 4초 / 환생: 쓰러지면 그 자리에서 완전 회복(5분 대기) / "
    "주인 부활(24블록 안, 불사의 토템처럼) / 길들이면 5~10분마다 불사조 깃털 / 진 각성(불의 정수): 체력 80, 공격 10, 방어 6, 불꽃 숨결 6+불, 환생 2분, 주인 화염 저항 오라, 탈것",
    "불붙음", "환생 대기 중 쓰러지면 불사조의 재를 남김(땅에 쓰면 부활)", "1~3"),
 "chupacabra": ("일반급", "적대", "중남미 설화", "밤, 사막·사바나·악지·평원·초원·숲 1~2마리", "",
    "가축을 먼저 노림 / 3~20블록에서 지그재그 돌진 / 물 때마다 체력 2 회복 / 2칸 담 넘기", "", "가까이 오면 샷건 유리", 5),
 "jiangshi": ("일반급", "적대", "중국 설화", "밤, 대나무 정글·정글·벚나무 숲·어두운 숲·거대 소나무 타이가 1~3마리", "넉백 저항 10%",
    "뛰어서만 이동(약 3블록씩) / 숨소리로 추적(웅크리면 못 찾음) / 물면 허기 5초+느려짐, 체력 1 회복 / 부적을 붙이면 굳음",
    "허기, 느려짐", "햇빛에 탐, 닭을 무서워함, 언데드라 강타 마법부여가 잘 들음, 달리면 따돌림", 7),
 "redcap": ("일반급", "적대", "스코틀랜드·잉글랜드 국경 설화", "밤, 바람 부는 언덕·초원·거대 가문비나무 타이가·돌 해안 2~4마리", "",
    "무리로 덤빔 / 핏빛 모자: 때리면 체력 2 회복+신속 2초 / 모자가 마르면(30초) 30% 느려지고 공격 -1, 2초마다 체력 1 감소", "",
    "물·비에서 모자가 4배 빨리 마름", 5),
 "dokkaebi_fire": ("일반급", "적대", "한국 설화", "밤, 늪·맹그로브 늪·강·어두운 숲·자작나무 숲 3~5개", "불 면역",
    "떼로 날아와 닿으면 2+불 3초+멀미 4초, 닿은 뒤 물러났다 다시 돌진", "불붙음, 멀미", "물에 닿으면 바로 꺼짐, 비 맞으면 2초마다 체력 1 감소", 3),
 "kappa": ("일반급", "적대", "일본 설화", "밤, 강·늪·맹그로브 늪·해변 1~2마리", "물속 호흡",
    "물속에서도 땅처럼 빠름 / 붙잡으면 느려짐 2초+끌어당김", "느려짐",
    "갓파를 보며 5칸 안에서 웅크리면(절) 접시 물을 쏟아 20초간 공격 불가·느려짐·받는 피해 1.5배", 5),
 "eodukshini": ("일반급", "적대", "한국 설화", "밤, 평원·숲·자작나무 숲·어두운 숲·타이가·초원·사바나·눈 덮인 평원 드물게 1마리", "",
    "올려다보면 커짐(최대 3배, 공격 2×크기), 2배가 넘으면 어둠", "어둠",
    "내려다보면 작아지고 0.5배가 되면 그림자 조각을 남기고 사라짐, 날이 밝아도 줄어듦", 5),
 "jackalope": ("일반급", "적대", "미국 서부 설화", "밤, 평원·해바라기 평원·사바나·사막·악지·초원 1~3마리", "",
    "0.5초 발 구르기 예고 뒤 들이받기 5+크게 밀침, 이후 3초 도망", "", "예고 때 옆으로 비키기", 4),
 "fire_rat": ("상급 엘리트급", "중립", "중국 설화 (화완포의 쥐)", "네더(진홍 숲·네더 황무지·현무암 삼각주), 주작의 화산 둥지, 드물게 1마리", "불·용암 면역",
    "건드리면 덤빔, 물면 12+불 3초 / 체력 절반 아래면 불길을 남기며 도망", "불붙음", "물·비·투척용 물병에 다침", 40),
 "salamander": ("상급 엘리트급", "적대", "서양 연금술 설화", "네더(네더 황무지·현무암 삼각주), 주작의 화산 둥지, 드물게 1마리", "불·용암 면역",
    "용암 위를 걷고 1초마다 체력 1 회복 / 4~16블록에서 0.5초 예고 뒤 작은 불덩이 3발 부채꼴(2.5초마다) / 물면 14+불 3초", "불붙음", "물·비에 약함", 40),
}
ORDER = ["vermilion_bird", "black_tortoise", "white_tiger", "azure_dragon", "haetae", "bulgasari", "jangsanbeom", "fire_rat", "salamander",
         "phoenix", "chupacabra", "jiangshi", "redcap", "dokkaebi_fire", "kappa", "eodukshini", "jackalope"]
EN = {"vermilion_bird": "Vermilion Bird", "black_tortoise": "Black Tortoise", "white_tiger": "White Tiger", "azure_dragon": "Azure Dragon",
      "haetae": "Haetae", "bulgasari": "Bulgasari", "jangsanbeom": "Jangsanbeom", "phoenix": "Phoenix", "chupacabra": "Chupacabra",
      "jiangshi": "Jiangshi", "redcap": "Redcap", "dokkaebi_fire": "Dokkaebi Fire", "kappa": "Kappa", "eodukshini": "Eodukshini",
      "jackalope": "Jackalope", "fire_rat": "Fire Rat", "salamander": "Salamander"}
# 루트 테이블 밖의 드롭
EXTRA_DROPS = [
    ("phoenix", "불사조 깃털", "1", "", "길들인 불사조가 5~10분마다 떨어뜨림 (시간당 약 8개)", ""),
    ("bulgasari", "철 원석 (추가)", "먹은 쇠 ×1.5", "", "먹은 쇠를 철 원석으로 돌려줌", "100%"),
    ("eodukshini", "그림자 조각 (사라질 때)", "1", "", "내려다봐서 0.5배로 줄여 사라지게 하면", "100%"),
]

NOTES = {("phoenix", "animalfolklore:phoenix_ashes"): "환생 대기 중에 다시 쓰러질 때만 (평소엔 그 자리에서 환생)",
         ("bulgasari", "animalfolklore:iron_bristle"): "쇠바늘 팔찌·바늘 철퇴 재료",
         ("vermilion_bird", "animalfolklore:vermilion_spirit"): "한 사람에 한 번 먹을 수 있음 (최대 체력 +3칸)"}

# ------------------------------------------------------------------ 아이템 정보
# id: (분류, 착용 칸/쓰임, 얻는 곳, 효과·능력치)
IT = {
 "chupacabra_fang": ("몹 재료", "", "추파카브라", "추파카브라 송곳니 목걸이 재료. Scrapfire: 분쇄 → 송곳니 가루 4 → 출혈 소총탄"),
 "jiangshi_claw": ("몹 재료", "", "강시", "저주받은 손톱 칼 재료, 모루 수리 재료. 실명탄 재료 예정(구상)"),
 "blue_ember": ("몹 재료", "", "도깨비불", "영혼 횃불·영혼 랜턴 재료. 불에 타지 않음"),
 "shadow_fragment": ("몹 재료", "", "어둑시니", "그림자 망토 재료"),
 "jackalope_antler": ("몹 재료", "", "잭알로프", "행운의 뿔 부적 재료"),
 "iron_bristle": ("몹 재료", "", "불가사리", "쇠바늘 흰털 방어구(모서리)·바늘 철퇴 재료, 둘 다 수리"),
 "wild_ginseng": ("음식 (영구 강화)", "먹기", "타이가·어두운 숲·거대 자작나무 숲 땅에 무리 지어 자람 (블록)",
    "먹으면 최대 체력 +1칸 (최대 6개 → 16칸). 배불러도 먹을 수 있음. 영양 3"),
 "peach_of_immortality": ("음식 (영구 강화)", "먹기", "농부 장인 에메랄드 24, 떠돌이 상인 에메랄드 32",
    "먹으면 최대 체력 +1칸 (최대 6개 → 22칸). 영양 6"),
 "elixir_of_life": ("음식 (영구 강화)", "마시기", "조합", "마시면 최대 체력 +1칸 (최대 6개 → 28칸). 유리병이 남음"),
 "vermilion_offering": ("공물", "주작의 제단에 우클릭", "조합", "주작 소환"),
 "vermilion_spirit": ("보스 드랍 (영구 강화)", "먹기", "주작", "최대 체력 +3칸 (한 사람에 한 번)"),
 "vermilion_plume": ("보스 재료", "", "주작", "주작 흉갑 재료 예정 (미구현)"),
 "vermilion_altar": ("구조물 블록", "", "화산 둥지 (부서지지 않음)", "주작의 공물을 바치는 제단"),
 "black_tortoise_offering": ("공물", "현무의 제단에 우클릭", "조합", "현무 소환"),
 "black_tortoise_spirit": ("보스 드랍 (영구 강화)", "먹기", "현무", "최대 체력 +3칸 (한 사람에 한 번)"),
 "black_tortoise_shell": ("보스 재료", "", "현무", "현무 투구 재료 예정 (미구현)"),
 "black_tortoise_altar": ("구조물 블록", "", "해저 신전", "현무의 공물을 바치는 제단"),
 "white_tiger_offering": ("공물", "백호의 제단에 우클릭", "조합", "백호 소환"),
 "white_tiger_spirit": ("보스 드랍 (영구 강화)", "먹기", "백호", "최대 체력 +3칸 (한 사람에 한 번)"),
 "white_tiger_claw": ("보스 재료", "", "백호", "백호 부츠 재료 예정 (미구현)"),
 "white_tiger_altar": ("구조물 블록", "", "산신각", "백호의 공물을 바치는 제단"),
 "azure_dragon_offering": ("공물", "청룡의 제단에 우클릭", "조합", "청룡 소환"),
 "azure_dragon_spirit": ("보스 드랍 (영구 강화)", "먹기", "청룡", "최대 체력 +3칸 (한 사람에 한 번)"),
 "azure_dragon_scale": ("보스 재료", "", "청룡", "청룡 각반 재료 예정 (미구현)"),
 "azure_dragon_altar": ("구조물 블록", "", "하늘섬", "청룡의 공물을 바치는 제단"),
 "chupacabra_necklace": ("장신구", "목걸이 칸", "조합", "근접 공격으로 피해를 주면 체력 1 회복 (0.5초 간격). 원거리 공격 제외"),
 "haetae_mane": ("몹 재료", "", "해태 (플레이어가 잡을 때)", "해태의 목걸이 재료. 불에 타지 않음"),
 "haetae_necklace": ("동반자 소환", "우클릭", "조합",
    "길들여진 해태를 불러내고 되돌림. 따라다니며 싸움, 타기(초당 약 13블록, 4칸 자동 점프). 쓰러지면 5분 휴식"),
 "redcap_boots": ("장신구", "발 칸", "레드캡 (플레이어가 잡을 때)", "늘 신속 I"),
 "kappa_dish": ("장신구", "부적 칸", "갓파 (플레이어가 잡을 때)", "물속에서 물속 호흡 + 돌고래의 가호"),
 "shadow_cloak": ("장신구", "등 칸", "조합", "밤이나 어두운 곳(밝기 7 이하)에서 몬스터가 알아채는 거리 절반"),
 "fire_rat_fur": ("몹 재료", "", "화서", "불타는 내열 비늘 방어구 재료(가장자리). 불에 타지 않음"),
 "salamander_scale": ("몹 재료", "", "살라만더", "불타는 내열 비늘 방어구 재료(모서리)·수리. 불에 타지 않음"),
 "jangsanbeom_fur": ("몹 재료", "", "장산범 (플레이어가 잡을 때)", "쇠바늘 흰털 방어구 재료(가장자리)"),
 "heatproof_scale_helmet": ("방어구 (보스 막이)", "머리", "조합", "방어 3, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급, 불에 타지 않음. 부위마다 주작의 열기 -25%·불 피해 -12.5% (네 부위: 열기 차단, 불 -50%)"),
 "heatproof_scale_chestplate": ("방어구 (보스 막이)", "가슴", "조합", "방어 8, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급, 불에 타지 않음. 부위마다 주작의 열기 -25%·불 피해 -12.5% (네 부위: 열기 차단, 불 -50%)"),
 "heatproof_scale_leggings": ("방어구 (보스 막이)", "다리", "조합", "방어 6, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급, 불에 타지 않음. 부위마다 주작의 열기 -25%·불 피해 -12.5% (네 부위: 열기 차단, 불 -50%)"),
 "heatproof_scale_boots": ("방어구 (보스 막이)", "발", "조합", "방어 3, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급, 불에 타지 않음. 부위마다 주작의 열기 -25%·불 피해 -12.5% (네 부위: 열기 차단, 불 -50%)"),
 "bristle_fur_helmet": ("방어구 (보스 막이)", "머리", "조합", "방어 3, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급. 부위마다 백호의 칼바람·출혈 -25% (네 부위: 차단, Scrapfire 출혈탄 포함)"),
 "bristle_fur_chestplate": ("방어구 (보스 막이)", "가슴", "조합", "방어 8, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급. 부위마다 백호의 칼바람·출혈 -25% (네 부위: 차단, Scrapfire 출혈탄 포함)"),
 "bristle_fur_leggings": ("방어구 (보스 막이)", "다리", "조합", "방어 6, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급. 부위마다 백호의 칼바람·출혈 -25% (네 부위: 차단, Scrapfire 출혈탄 포함)"),
 "bristle_fur_boots": ("방어구 (보스 막이)", "발", "조합", "방어 3, 강도 3, 밀치기 저항 10%, 내구도 네더라이트급. 부위마다 백호의 칼바람·출혈 -25% (네 부위: 차단, Scrapfire 출혈탄 포함)"),
 "lucky_antler_charm": ("장신구", "부적 칸", "조합", "늘 행운 I"),
 "bristle_mace": ("무기", "손", "조합",
    "피해 8, 공격 속도 1.1, 내구도 400, 맞히면 출혈 3초 (최대 3겹). 쇠바늘·철 주괴로 수리. 불가사리에게 제대로 들어감"),
 "cursed_claw_blade": ("무기", "손", "조합",
    "피해 7, 내구도 320. 밤에 벤 상대를 0.3초 느려짐+실명 (발동할 때 휘두른 사람 허기). 강시 손톱으로 수리"),
 "straw": ("건축 재료", "", "조합", "초가 재료"),
 "phoenix_feather": ("몹 재료", "", "길들인 불사조 (5~10분마다)",
    "화로 연료(120초), 불사조 날개·주작의 공물·불로장생 영약 재료, 불사조 날개 수리"),
 "phoenix_treat": ("음식 / 먹이", "먹기, 불사조에게 먹이기", "조합",
    "불사조 길들이기(1/3)·회복 10. 사람이 먹으면 재생 II 8초 (배불러도 먹음)"),
 "morning_dew": ("채집 재료", "", "맑은 날 새벽에 빈 병으로 하늘이 보이는 풀·잎·꽃 우클릭", "새벽의 정수 재료"),
 "dawn_essence": ("중간 재료", "", "조합", "불의 정수 재료"),
 "fire_essence": ("중간 재료 / 먹이", "길들인 불사조에게 먹이기", "조합",
    "불사조 진 각성 (이미 각성했으면 완전 회복+환생 초기화). 주작의 공물 재료"),
 "phoenix_wings": ("겉날개", "가슴 칸", "조합",
    "내구도 864, 용암에 타지 않음, 활공 중 불꽃 자취+화염 저항, 스페이스로 날갯짓 가속(3초마다, 내구도 2). 불사조 깃털로 수리"),
 "phoenix_ashes": ("특수", "땅에 쓰기", "불사조 (환생 대기 중 쓰러질 때)", "불사조 부활 (원래 주인이 쓰면 길들여진 채로)"),
 "talisman": ("도구", "강시에게 우클릭", "조합", "강시를 그 자리에 굳힘. 웅크린 채 맨손 우클릭으로 떼어 돌려받음"),
 "giwa_tiles": ("건축 블록", "", "조합", "곡괭이 필요, 심층암 타일처럼 단단함"),
 "giwa_tile_stairs": ("건축 블록", "", "조합·석재 절단기", ""),
 "giwa_tile_slab": ("건축 블록", "", "조합·석재 절단기", ""),
 "thatch": ("건축 블록", "", "조합", "괭이로 빨리 캠, 불이 잘 붙음"),
 "thatch_stairs": ("건축 블록", "", "조합", ""),
 "thatch_slab": ("건축 블록", "", "조합", ""),
}

# ------------------------------------------------------------------ 사방신 기술
SK = [
 ("주작", "1", "불꽃 숨결", "0.5초마다 8 (2.5초)", "불", "1초 동안 숨을 들이켬"),
 ("주작", "1", "급강하", "반경 6, 최대 30", "위로 튕김, 불", "머리 위로 솟구치며 울음"),
 ("주작", "1", "깃털 뿌리기", "깃털 16장, 각 반경 2.5, 12", "불", "꽂힌 깃털 1.5초 뒤 폭발"),
 ("주작", "1", "몸통 접촉", "10", "", ""),
 ("주작", "2", "불비", "불기둥 8개, 20", "", "땅의 불티 1.5초"),
 ("주작", "2", "타오르는 열기 (오라)", "1초마다 2, 방어 무시", "", "반경 36·높이 48, 화염 저항/화염 막이 장비로 막음"),
 ("주작", "-", "불사", "", "", "처음 쓰러지면 체력 40%로 부활, 3초 무적"),
 ("현무", "1", "등딱지 숨기", "나오며 충격파 반경 10, 10", "", "3.5초 피해 1/10, 직접 때린 상대에게 절반 반사(투사체 제외)"),
 ("현무", "1", "해일 구르기", "14", "밀침, 느려짐", "앞발 1초 들었다 내리찍기, 점프로 회피"),
 ("현무", "1", "얼음 가시", "16", "느려짐 II, 위로 튕김", "발밑 서리 1.5초"),
 ("현무", "1", "뱀의 독니", "12", "독 II", "뱀이 1초 고개를 쳐듦"),
 ("현무", "1·2", "냉기 숨결", "사거리 26, 0.25초마다 4 (2.5초)", "느려짐 II, 얼어붙음", "1초 동안 입에 서리"),
 ("현무", "1", "몸통 접촉", "8", "", ""),
 ("현무", "2", "침수", "", "", "약 6초 동안 신전이 물로 차며 무적, 이후 수중전"),
 ("현무", "2", "소용돌이", "18", "끌어당김", "4.5초 끌어당긴 뒤 물어뜯기"),
 ("현무", "2", "돌진", "18", "", "0.75초 겨눔"),
 ("현무", "2", "혹한 (오라)", "1초마다 냉기 2, 방어 무시", "", "신전 안 전체, 방한 장비(예정)로 막음"),
 ("백호", "1", "덮치기", "반경 5.5, 18", "출혈", "0.9초 몸 낮추기"),
 ("백호", "1", "발톱 연타", "10 × 3회", "출혈", "앞발 치켜들기"),
 ("백호", "1", "꼬리 휘두르기", "12", "크게 밀침", "뒤쪽 반원"),
 ("백호", "1", "포효", "4", "1.5초 굳힘, 어둠", "약 20초에 한 번"),
 ("백호", "1", "몸통 접촉", "6", "", ""),
 ("백호", "2", "쇠칼날 비", "14", "출혈", "쇳빛 번득임 1.2초"),
 ("백호", "2", "쇠창살", "12", "띄움, 출혈", "두 앞발로 땅 내리치기"),
 ("백호", "2", "칼바람 (오라)", "1초마다 2, 방어 무시", "", "마당 전체, 쇠바늘 팔찌·흰 털 망토로 막음"),
 ("청룡", "1", "번개 숨결", "사거리 44, 0.25초마다 4 (2초)", "마비 1겹", "1초 동안 입에 번개"),
 ("청룡", "1·2", "바람의 칼날", "10 (1단계 3개, 2단계 5개)", "밀침", "여의주를 내밂, 블록으로 막힘"),
 ("청룡", "2", "번개 두르기 (오라)", "1초마다 2, 방어 무시", "3초마다 마비 1겹", "섬 둘레 전체"),
 ("청룡", "2", "낙뢰", "5곳, 14", "마비 2겹", "먹구름 1.5초"),
 ("청룡", "-", "날씨 조종", "", "", "1단계 맑음, 2단계 뇌우 (월드 전체)"),
]

EFF = [
 ("출혈", "animalfolklore:bleeding", "해로움", "1초마다 겹 수만큼 피해 (방어 무시, 무적 시간 무시, 넉백 없음), 맞은 1초 뒤부터",
  "최대 3겹, 다시 걸리면 +1겹·시간 다시 채움", "백호, 장산범, 바늘 철퇴, Scrapfire 출혈탄", "쇠바늘 흰털 방어구: 부위마다 -25%, 네 부위 차단"),
 ("마비", "animalfolklore:paralysis", "해로움", "겹마다 이동 속도 -10%", "5겹이면 기절 2초, 6초 동안 안 쌓이면 사라짐",
  "청룡의 번개", ""),
 ("기절", "animalfolklore:stun", "해로움", "걷지도 뛰지도 못함 (보스는 하던 일을 멈춤)", "바닐라 규칙", "마비 5겹", "보스: 1초, 풀린 뒤 10초 면역"),
 ("신수의 저항 (사방신 규칙)", "-", "-", "움직임·이로운 효과 막음, 마비·기절은 걸림(청룡 제외), 자기 영역 막음, 나머지 해로운 효과 시간 절반",
  "", "", "약화: 보스가 주는 피해 단계마다 -7% (최대 21%)"),
]

# ------------------------------------------------------------------ 시트 만들기
F = "Arial"
HEAD = PatternFill("solid", fgColor="1F3A5F")
TIER_FILL = {"사방신급": "F8D7DA", "중간보스급": "FFE5CC", "상급 엘리트급": "FFEFB0", "엘리트급": "FFF8DA", "일반급": "FFFFFF"}
thin = Side(style="thin", color="C8C8C8")
BORDER = Border(left=thin, right=thin, top=thin, bottom=thin)
wb = Workbook()


def sheet(title, headers, rows, widths, fill_col=None):
    ws = wb.create_sheet(title)
    ws.append(headers)
    for c in ws[1]:
        c.font = Font(name=F, bold=True, color="FFFFFF")
        c.fill = HEAD
        c.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        c.border = BORDER
    for r in rows:
        ws.append(list(r))
    for row in ws.iter_rows(min_row=2):
        fill = None
        if fill_col is not None:
            fill = PatternFill("solid", fgColor=TIER_FILL.get(row[fill_col].value, "FFFFFF"))
        for c in row:
            c.font = Font(name=F)
            c.alignment = Alignment(vertical="top", wrap_text=True)
            c.border = BORDER
            if fill:
                c.fill = fill
    for i, w in enumerate(widths, 1):
        ws.column_dimensions[get_column_letter(i)].width = w
    ws.freeze_panes = "C2" if len(headers) > 6 else "B2"
    ws.auto_filter.ref = ws.dimensions
    return ws


ents = {e["id"]: e for e in D["entities"]}
loot = D["loot"]


def drop_summary(mid):
    parts = []
    for r in loot.get(mid, []):
        q = f"{r['lo']}~{r['hi']}" if r["lo"] != r["hi"] else f"{r['lo']}"
        parts.append(f"{nm(r['name'])} {q}" + (" (확률)" if r["chance"] else ""))
    for m, n, q, *_ in EXTRA_DROPS:
        if m == mid:
            parts.append(f"{n} {q}")
    return ", ".join(parts)


# 몬스터
rows = []
for i, mid in enumerate(ORDER, 1):
    e = ents[mid]; a = e["attrs"]; t = M[mid]
    rows.append([i, e["name"], t[0], t[1], EN[mid], f"animalfolklore:{mid}", t[2],
                 a.get("MAX_HEALTH"), a.get("ARMOR", 0), a.get("ARMOR_TOUGHNESS", 0), a.get("ATTACK_DAMAGE", "-"),
                 a.get("MOVEMENT_SPEED", "-"), a.get("FLYING_SPEED", "-"), a.get("KNOCKBACK_RESISTANCE", 0), a.get("FOLLOW_RANGE"),
                 f"{e['w']} × {e['h']}", t[8], t[3], t[4] + (", 불 면역" if e["fire"] and "불" not in t[4] else ""), t[5], t[6], t[7],
                 drop_summary(mid)])
ws_m = sheet("몬스터", ["번호", "이름", "등급", "성향", "영어 이름", "ID", "기원", "체력", "방어", "방어 강도", "기본 공격력",
                      "이동 속도", "비행 속도", "넉백 저항", "추적 거리", "크기 (폭×높이, 블록)", "경험치", "출현·만나는 법",
                      "면역·저항", "주요 능력·공격", "거는 상태 효과", "약점·공략", "드랍 요약"], rows,
             [6, 12, 11, 8, 15, 28, 24, 8, 7, 9, 10, 9, 9, 9, 9, 14, 8, 40, 36, 70, 22, 44, 40], fill_col=2)
for row in ws_m.iter_rows(min_row=2, min_col=14, max_col=14):
    for c in row:
        c.number_format = "0%"

# 사방신 기술
sheet("사방신 기술", ["보스", "단계", "기술", "피해", "부가 효과", "예고·비고"], SK, [8, 7, 20, 30, 22, 50])

# 드랍
drows = []
for mid in ORDER:
    for r in loot.get(mid, []):
        q = f"{r['lo']}~{r['hi']}" if r["lo"] != r["hi"] else f"{r['lo']}"
        lt = f"+{r['loot'][0]}~{r['loot'][1]}/단계" if r["loot"] else ""
        if r["chance"]:
            ch = r["chance"]
            if r["cb"]:
                base, per = r["cb"]["base"], r["cb"]["per_level_above_first"]
                chs = f"{ch:.0%} (약탈 I {base:.0%}, II {base+per:.0%}, III {base+2*per:.0%})"
            else:
                chs = f"{ch:.0%}"
        else:
            chs = "100%" if r["lo"] > 0 else f"{r['hi'] / (r['hi'] + 1):.1%} (1개 이상, 약탈 없을 때)"
        note = NOTES.get((mid, r["item"]), "")
        drows.append([ents[mid]["name"], M[mid][0], nm(r["name"]), r["item"], q, lt, "예" if r["player"] else "", chs, note])
    for m, n, q, lt, note, ch in EXTRA_DROPS:
        if m == mid:
            drows.append([ents[mid]["name"], M[mid][0], n, "", q, lt, "", ch, note])
sheet("드랍", ["몬스터", "등급", "아이템", "아이템 ID", "수량", "약탈 추가", "플레이어가 잡을 때만", "확률", "비고"], drows,
      [12, 11, 22, 34, 10, 14, 12, 34, 40], fill_col=1)

# 제작법
rec = D["recipes"]
TYPE = {"crafting_shaped": "조합대 (모양)", "crafting_shapeless": "조합대 (모양 없음)", "stonecutting": "석재 절단기"}
rrows = []
for r in rec:
    ings = ", ".join(f"{nm(k)} ×{v}" for k, v in r["ings"].items())
    keys = r["keys"]
    for k in sorted(VAN, key=len, reverse=True):
        keys = keys.replace("minecraft:" + k, VAN[k])
    rrows.append([nm(r["rname"]), r["count"], TYPE.get(r["type"], r["type"]), ings, r["pattern"], keys])
rrows.sort(key=lambda x: x[0])
sheet("제작법", ["결과물", "개수", "방식", "재료 (개수)", "배치 (윗줄 / 가운데 / 아랫줄)", "기호"], rrows, [24, 7, 18, 60, 26, 60])

# 재료 → 만들 수 있는 것
uses = {}
for r in rec:
    for k, v in r["ings"].items():
        uses.setdefault(nm(k), []).append((nm(r["rname"]), r["count"], v, TYPE.get(r["type"], r["type"])))
urows = []
for ing in sorted(uses):
    seen = set()
    for res, n, v, how in uses[ing]:
        urows.append([ing, "동물설화" if any(ing == x["name"] for x in D["items"]) else "바닐라", res, n, v, how])
# Scrapfire 연동
urows.append(["추파카브라 송곳니", "동물설화", "Scrapfire 송곳니 가루 (가루 1 + 소총탄 4 → 출혈 소총탄 4)", 4, 1, "Scrapfire 분쇄기 (Scrapfire 있을 때)"])
urows.sort(key=lambda x: x[0])
sheet("재료별 제작", ["재료", "출처", "만들 수 있는 것", "만들어지는 개수", "필요 개수", "방식"], urows, [24, 10, 46, 14, 10, 30])

# 아이템
craftable = {}
for ing, lst in uses.items():
    craftable[ing] = ", ".join(sorted({x[0] for x in lst}))
irows = []
for it in D["items"]:
    if "spawn_egg" in it["id"]:
        continue
    cat, slot, src, eff = IT.get(it["id"], ("", "", "", ""))
    made = "예" if any(r["result"] == "animalfolklore:" + it["id"] for r in rec) else ""
    irows.append([it["name"], f"animalfolklore:{it['id']}", cat, slot, src, made, eff, craftable.get(it["name"], "")])
ws_i = sheet("아이템", ["이름", "ID", "분류", "착용 칸·쓰는 법", "얻는 곳", "조합 가능", "효과·능력치", "이 아이템으로 만들 수 있는 것"], irows,
             [24, 36, 18, 22, 34, 9, 70, 40])

# 상태 효과
sheet("상태 효과", ["이름", "ID", "분류", "효과", "겹침 규칙", "거는 것", "막는 법·비고"], EFF, [22, 26, 9, 50, 34, 30, 40])

# 개요 (수식으로 집계)
ws = wb["Sheet"]
ws.title = "개요"
ws["A1"] = "동물설화 (Animal Folklore) 몬스터·아이템 정리"
ws["A1"].font = Font(name=F, bold=True, size=14)
ws["A2"] = "기준: 동물설화 커밋 9d21dbf (상급 엘리트·해태 강화, 보스 막이 방어구, 한옥 마을 사방 대문). 체력 2 = 하트 1칸."
ws["A3"] = "등급·성향은 분류용 값입니다 (코드에는 없는 값). 몬스터 시트에서 바꾸면 아래 집계가 따라 바뀝니다."
for c in ("A2", "A3"):
    ws[c].font = Font(name=F, italic=True, color="555555")
ws["A5"] = "등급 \\ 성향"
tiers = ["사방신급", "중간보스급", "상급 엘리트급", "엘리트급", "일반급"]
disp = ["우호", "중립", "적대"]
for j, d in enumerate(disp):
    ws.cell(5, 2 + j, d)
ws.cell(5, 5, "합계")
n = len(ORDER) + 1
for i, t in enumerate(tiers):
    r = 6 + i
    ws.cell(r, 1, t).fill = PatternFill("solid", fgColor=TIER_FILL[t])
    for j, d in enumerate(disp):
        col = get_column_letter(2 + j)
        ws.cell(r, 2 + j, f'=COUNTIFS(몬스터!$C$2:$C${n},$A{r},몬스터!$D$2:$D${n},{col}$5)')
    ws.cell(r, 5, f"=SUM(B{r}:D{r})")
ws.cell(11, 1, "합계")
for j in range(4):
    col = get_column_letter(2 + j)
    ws.cell(11, 2 + j, f"=SUM({col}6:{col}10)")
for row in ws.iter_rows(min_row=5, max_row=11, max_col=5):
    for c in row:
        c.border = BORDER
        c.font = Font(name=F, bold=c.row in (5, 11) or c.column == 1)
        c.alignment = Alignment(horizontal="center")
for c in ws[5][:5]:
    c.fill = HEAD
    c.font = Font(name=F, bold=True, color="FFFFFF")
ws["A13"] = "시트 안내"
ws["A13"].font = Font(name=F, bold=True)
guide = [("몬스터", "몬스터 17종: 등급·성향·능력치·출현·면역·능력·상태 효과·약점·드랍 요약"),
         ("사방신 기술", "사방신 넷의 기술별 피해·부가 효과·예고"),
         ("드랍", "몬스터별 드랍 아이템, 수량, 약탈, 조건, 확률"),
         ("아이템", "아이템·블록 60종 (생성 알 제외): 분류·얻는 곳·효과·만들 수 있는 것"),
         ("제작법", "조합법 35개: 재료와 배치"),
         ("재료별 제작", "재료 하나로 무엇을 만들 수 있는지 (바닐라 재료 포함, Scrapfire 연동 포함)"),
         ("상태 효과", "출혈·마비·기절, 사방신 효과 규칙")]
for i, (a, b) in enumerate(guide):
    ws.cell(14 + i, 1, a).font = Font(name=F, bold=True)
    ws.cell(14 + i, 2, b).font = Font(name=F)
ws["A22"] = "등급 기준"
ws["A22"].font = Font(name=F, bold=True)
for i, (t, d) in enumerate([("사방신급", "제단 소환 거대 보스, 체력 1000~1500, 보스 체력바"),
                            ("중간보스급", "체력 300 이상 (해태 320)"),
                            ("상급 엘리트급", "보스 막이 방어구 재료를 주는 몹, 해태보다 조금 셈 (체력 160~240), 드물게 한 마리씩"),
                            ("엘리트급", "드물거나 특수 능력이 강한 몹 (불사조 30~80)"),
                            ("일반급", "자주 나오는 몹 (체력 6~22)")]):
    ws.cell(23 + i, 1, t).fill = PatternFill("solid", fgColor=TIER_FILL[t])
    ws.cell(23 + i, 1).font = Font(name=F)
    ws.cell(23 + i, 2, d).font = Font(name=F)
ws.column_dimensions["A"].width = 16
for col in "BCDE":
    ws.column_dimensions[col].width = 12
ws.column_dimensions["B"].width = 14

out = __import__("os").path.join(__import__("os").path.dirname(__import__("os").path.abspath(__file__)), "동물설화_몬스터_아이템_정리.xlsx")
wb.save(out)
print(out)
