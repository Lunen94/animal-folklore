# 장신구·무기·방어구 스텟 조정표 생성 (설화 속 동물들). 원본: 설화속동물들_몬스터_아이템_정리.xlsx '아이템' 시트.
import re, openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.comments import Comment

SRC = "설화속동물들_몬스터_아이템_정리.xlsx"
OUT = "장신구_무기_방어구_스텟_조정표.xlsx"
FONT = "Arial"
HEAD = PatternFill("solid", fgColor="1F3A5F")
INPUT = PatternFill("solid", fgColor="FFF2CC")
SUB = PatternFill("solid", fgColor="D9E2F3")
thin = Side(style="thin", color="BFBFBF")
BORDER = Border(left=thin, right=thin, top=thin, bottom=thin)

# 장신구: (이름, 칸, 효과 항목 목록[(항목, 현재값, 단위)])  — 원본 '효과·능력치' 문구에서 옮김
ACC = [
    ("인어의 눈물 팔찌", "팔찌", [("공기 감소 속도 감소", 50, "%"), ("물속 야간 투시", "있음", "")]),
    ("필방의 부리 반지", "반지", [("불 피해 감소", 60, "%"), ("불붙는 시간 감소", 60, "%"), ("공격 속도 증가", 10, "%")]),
    ("가벼운 흰 범 허리띠", "허리", [("출혈 버팀", 60, "%"), ("낙하 피해 감소", 30, "%"), ("이동 속도 증가", 10, "%")]),
    ("검은 물결비단 망토", "등", [("냉기 피해 감소", 60, "%"), ("수중 호흡 단계", 1, "단계"), ("물속 이동 증가", 10, "%")]),
    ("번개구슬 목걸이", "목", [("번개 피해 감소", 60, "%"), ("마비 버팀 확률", 60, "%"), ("밀치기 저항 증가", 10, "%")]),
    ("검붉은 흰 털옷", "몸", [("냉기 피해 감소", 30, "%"), ("방어 증가", 1, ""), ("방어 강도 증가", 1, ""), ("출혈 버팀 확률", 30, "%")]),
    ("매머드 뼈 갑옷", "몸", [("냉기 피해 감소", 60, "%"), ("방어 증가", 2, ""), ("방어 강도 증가", 1, "")]),
    ("합성 버섯 모자", "머리(Curios)", [("효과 주기", 30, "초"), ("효과 지속", 10, "초"), ("재생 단계", 2, "단계"), ("힘 단계", 1, "단계"), ("신속 단계", 1, "단계")]),
    ("영혼 노리개", "부적(Curios)", [("혼 쌓기 (영물 되살아남)", "있음", "")]),
    ("추파카브라 송곳니 목걸이", "목걸이", [("근접 피해 시 체력 회복", 1, "칸"), ("회복 간격", 0.5, "초")]),
    ("레드캡의 쇠장화", "발", [("신속 단계", 1, "단계")]),
    ("갓파의 접시", "부적", [("물속 호흡 단계", 1, "단계"), ("숨 되돌림 비율", 50, "%")]),
    ("그림자 망토", "등", [("알아채는 거리 감소", 50, "%"), ("적용 밝기 기준 (이하)", 7, "밝기")]),
    ("행운의 뿔 부적", "부적", [("행운 단계", 1, "단계")]),
    ("네잎클로버 반지", "반지", [("행운 단계", 1, "단계"), ("약탈 추가", 1, "단계")]),
    ("포포바와 날개 장식", "기타(외형)", [("성능 없음 (외형)", "없음", "")]),
    ("천상천하 유아독존", "기타(외형)", [("성능 없음 (외형)", "없음", "")]),
]

def rows_from_items():
    wb = openpyxl.load_workbook(SRC)
    ws = wb["아이템"]
    weapons, armors = [], []
    for r in ws.iter_rows(min_row=2, values_only=True):
        name, iid, cat, slot, how, _, eff = (list(r) + [None] * 7)[:7]
        if not name or not cat:
            continue
        cat = str(cat)
        eff = str(eff or "")
        status = "삭제됨 (조합법 없음)" if "조합법 삭제됨" in eff or "지금은 얻을 수 없음" in str(how or "") else ""
        if cat.startswith("무기"):
            items = []
            for key, unit in [("피해", ""), ("공격 속도", ""), ("내구도", ""), ("마법부여 상한", "")]:
                m = re.search(key + r" (\d+(?:\.\d+)?)", eff)
                if m:
                    items.append((key, float(m.group(1)) if "." in m.group(1) else int(m.group(1)), unit))
            weapons.append((name, str(iid), cat, status, how or "", items, eff))
        elif cat.startswith("방어구"):
            items = []
            m = re.search(r"방어 (\d+(?:\.\d+)?)", eff)
            if m: items.append(("방어", float(m.group(1)) if "." in m.group(1) else int(m.group(1)), ""))
            m = re.search(r"강도 (\d+(?:\.\d+)?)", eff)
            if m: items.append(("방어 강도", float(m.group(1)) if "." in m.group(1) else int(m.group(1)), ""))
            if not items:
                items.append(("방어", "표 참조", ""))
            armors.append((name, str(iid), cat, status, how or "", items, eff))
    return weapons, armors

def header(ws, cols, widths):
    for i, (c, w) in enumerate(zip(cols, widths), 1):
        cell = ws.cell(row=1, column=i, value=c)
        cell.font = Font(name=FONT, bold=True, color="FFFFFF")
        cell.fill = HEAD
        cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        cell.border = BORDER
        ws.column_dimensions[openpyxl.utils.get_column_letter(i)].width = w
    ws.row_dimensions[1].height = 30
    ws.freeze_panes = "A2"

COLS = ["이름", "ID", "칸·분류", "상태", "얻는 법", "항목", "현재 값", "단위", "조정 값 (입력)", "변화", "비고"]
WID = [24, 30, 16, 16, 34, 22, 12, 8, 16, 12, 40]

def write_block(ws, r, name, iid, slot, status, how, items, note=""):
    ws.cell(row=r, column=1, value=name).font = Font(name=FONT, bold=True)
    ws.cell(row=r, column=2, value=iid).font = Font(name=FONT, size=9, color="666666")
    ws.cell(row=r, column=3, value=slot).font = Font(name=FONT)
    ws.cell(row=r, column=4, value=status).font = Font(name=FONT, color="C00000" if status else "000000")
    ws.cell(row=r, column=5, value=how).font = Font(name=FONT, size=9)
    ws.cell(row=r, column=5).alignment = Alignment(wrap_text=True, vertical="top")
    for c in range(1, 12):
        ws.cell(row=r, column=c).border = BORDER
    r_first = r
    for label, val, unit in items:
        ws.cell(row=r, column=6, value=label).font = Font(name=FONT)
        cv = ws.cell(row=r, column=7, value=val)
        cv.font = Font(name=FONT)
        ws.cell(row=r, column=8, value=unit).font = Font(name=FONT, size=9)
        inp = ws.cell(row=r, column=9)
        inp.fill = INPUT
        inp.font = Font(name=FONT, color="0000FF")
        if isinstance(val, (int, float)):
            ws.cell(row=r, column=10, value=f'=IF(I{r}="","",I{r}-G{r})').font = Font(name=FONT)
        for c in range(6, 12):
            ws.cell(row=r, column=c).border = BORDER
        r += 1
    ws.cell(row=r_first, column=11, value=note).font = Font(name=FONT, size=9)
    ws.cell(row=r_first, column=11).alignment = Alignment(wrap_text=True, vertical="top")
    return r

def main():
    wb = openpyxl.Workbook()
    guide = wb.active
    guide.title = "안내"
    guide["A1"] = "장신구·무기·방어구 스텟 조정표 (설화 속 동물들)"
    guide["A1"].font = Font(name=FONT, bold=True, size=14)
    lines = [
        "1. 노란 칸(조정 값)에만 새 수치를 넣으세요. '변화'는 자동 계산됩니다 (조정 값 − 현재 값).",
        "2. '현재 값'은 원본 '아이템' 시트의 효과 문구에서 옮긴 것입니다. 문구에 없는 값은 '있음'·'없음'으로 적었습니다.",
        "3. 장신구는 효과마다 한 줄씩 나눠 두었습니다. 같은 아이템 안에서 항목을 빼거나 더해도 됩니다.",
        "4. 상태가 '삭제됨'이면 지금은 얻을 수 없는 아이템입니다 (조합법 정리로 삭제, 다시 설계 예정).",
        "5. 방어구의 '등급 (3·8·6·3)' 표기는 문구에 방어 수치가 따로 없어서 강도만 숫자로 두었습니다.",
        "6. 조정 값을 넣었다고 게임에 바로 반영되지 않습니다. 확정하면 값을 코드에 옮기고 빌드합니다.",
        "7. 원본: 설화속동물들_몬스터_아이템_정리.xlsx '아이템' 시트 (생성 스크립트 tuning_build.py).",
    ]
    for i, t in enumerate(lines, 3):
        guide.cell(row=i, column=1, value=t).font = Font(name=FONT)
    guide.column_dimensions["A"].width = 110

    # 장신구
    ws = wb.create_sheet("장신구")
    header(ws, COLS, WID)
    src = openpyxl.load_workbook(SRC)["아이템"]
    info = {}
    for r in src.iter_rows(min_row=2, values_only=True):
        if r[0] and r[2] and str(r[2]).startswith("장신구"):
            info[r[0]] = (str(r[1]), str(r[3] or ""), str(r[4] or ""), str(r[6] or ""))
    r = 2
    for name, slot, items in ACC:
        iid, _, how, eff = info.get(name, ("", slot, "", ""))
        note = eff
        r = write_block(ws, r, name, iid, slot, "", how, items, note)
    ws.auto_filter.ref = f"A1:K{r-1}"

    weapons, armors = rows_from_items()
    for title, data in [("무기", weapons), ("방어구", armors)]:
        ws = wb.create_sheet(title)
        header(ws, COLS, WID)
        r = 2
        for name, iid, cat, status, how, items, eff in data:
            if not items:
                continue
            r = write_block(ws, r, name, iid, cat, status, how, items, eff)
        ws.auto_filter.ref = f"A1:K{r-1}"

    wb.save(OUT)
    print("saved", OUT, "acc", len(ACC), "weapons", len(weapons), "armors", len(armors))

if __name__ == "__main__":
    main()
