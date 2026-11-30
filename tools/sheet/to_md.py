# 정리 엑셀을 프로젝트 공유용 마크다운으로 바꾼다: python3 to_md.py <출력 폴더> <빌드 해시>
import os, sys
from openpyxl import load_workbook

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "md")
BUILD = sys.argv[2] if len(sys.argv) > 2 else "?"
DATE = sys.argv[3] if len(sys.argv) > 3 else ""
os.makedirs(OUT, exist_ok=True)
wb = load_workbook(os.path.join(HERE, "설화속동물들_몬스터_아이템_정리.xlsx"))


def rows(name):
    r = list(wb[name].iter_rows(values_only=True))
    head = ["" if x is None else str(x) for x in r[0]]
    body = [["" if v is None else str(v) for v in row] for row in r[1:] if any(v is not None for v in row)]
    return head, body


def cell(v):
    return v.replace("|", "\\|").replace("\n", "<br>")


def table(h, rs):
    out = "| " + " | ".join(h) + " |\n|" + "---|" * len(h) + "\n"
    for r in rs:
        out += "| " + " | ".join(cell(x) for x in r) + " |\n"
    return out


HDR = (f"> 설화 속 동물들(Animal Folklore, 모드 ID `animalfolklore`) 1.0.0 · Minecraft 1.21.11 / NeoForge 21.11.48 · 갱신 {DATE} (빌드 {BUILD})\n"
       "> 코드·데이터에서 뽑은 정리표(`tools/sheet`, 엑셀과 같은 내용). 게임 안 테스트는 아직 없음.\n\n")

h, rs = rows("몬스터")
md = f"# 설화 속 동물들 — 몬스터 {len(rs)}종\n\n" + HDR
md += "| # | 이름 | 등급 | 성향 | ID | 체력 | 방어 | 공격 |\n|---|---|---|---|---|---|---|---|\n"
for r in rs:
    md += f"| {r[0]} | {r[1]} | {r[2]} | {r[3]} | `animalfolklore:{r[5].split(':')[-1]}` | {r[7]} | {r[8]} | {r[10]} |\n"
md += "\n"
for r in rs:
    md += f"## {r[0]}. {r[1]} ({r[4]}) — {r[2]} · {r[3]}\n\n"
    for i, k in enumerate(h):
        if i in (0, 1, 2, 3, 4) or not r[i] or r[i] == "-":
            continue
        md += f"- **{k}**: {cell(r[i])}\n"
    md += "\n"
h, rs = rows("기술")
rs = [r for r in rs if r[2] or r[4]]
md += "# 사방신 기술\n\n" + table(h, rs)
open(os.path.join(OUT, "AnimalFolklore_01_몬스터.md"), "w").write(md)

for sheet, fn, title in [("보상 및 드랍", "AnimalFolklore_02_드랍.md", "몬스터별 보상 및 드랍"), ("아이템", "AnimalFolklore_03_아이템.md", "아이템·블록"),
                         ("제작법", "AnimalFolklore_04_제작법.md", "제작법"), ("상태 효과", "AnimalFolklore_05_상태효과.md", "상태 효과")]:
    h, rs = rows(sheet)
    md = f"# 설화 속 동물들 — {title}\n\n" + HDR + table(h, rs)
    if sheet == "제작법":
        h2, rs2 = rows("재료별 제작")
        md += "\n# 재료별 제작 (이 재료로 무엇을 만드나)\n\n" + table(h2, rs2)
    open(os.path.join(OUT, fn), "w").write(md)
print(OUT)
