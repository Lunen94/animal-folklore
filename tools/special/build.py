import json, openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter
d=json.load(open('/tmp/special_out.json'))
wb=openpyxl.Workbook()
F='맑은 고딕'
hf=Font(name=F,bold=True,color='FFFFFF'); hfill=PatternFill('solid',fgColor='34495E')
thin=Side(style='thin',color='BBBBBB'); bd=Border(left=thin,right=thin,top=thin,bottom=thin)
col={'약':'E8F4E8','큰':'FFF1D6','발악':'F9D6D6'}
def style_header(ws,row=1):
    for c in ws[row]:
        c.font=hf; c.fill=hfill; c.alignment=Alignment(horizontal='center',vertical='center',wrap_text=True); c.border=bd
# 1 기준
ws=wb.active; ws.title='기준'
rules=[
 ('구분','약패턴','큰 패턴','발악 패턴'),
 ('성격','자잘하고 자주 나오는 귀찮게 하는 용도. CC(속박·느림·기절 등)가 많음','중간중간 나오는 큰 패턴. 빈사의 위협','페이즈 변경쯤에 나오는 마지막 발악. 전조가 길고 동작이 커서 보고 피할 수 있음'),
 ('피해','기본 공격력의 절반(0.5배)','기본 공격력의 1.2~1.7배','반칸형: 체력 반칸만 남김 / 전멸형: 방어 무시 즉사급 (둘 다 기믹으로 피하면 0)'),
 ('쿨타임','기술마다 정함. 따로 정하지 않은 것은 엘리트 6초·상급 5초·중간보스 4초·사방신 3초','최소 쿨타임(상급 20초·중간보스 18초·사방신 15초)이 지나고 약패턴을 5~10번 쓴 뒤','체력 구간 도달 시 1회, 재사용 없음'),
 ('엘리트','보유 (몹당 1~2개)','없음','없음'),
 ('상급 엘리트','보유 (몹당 1~3개)','몇몇만 보유 (이번 안은 8종: 장산범·드라우그·하피·로크·와이번·가루다·저승사자·미노타우로스)','없음'),
 ('중간보스','보유','보유 (1~3개)','1개 (슬레이프니르는 탈것이라 해당 없음)'),
 ('사방신','보유','보유 (2~3개)','2개 (체력 60% 안팎에 1개, 25% 안팎에 1개)'),
 ('기준 수치','기본 공격력 = 이번에 정한 몹별 기본 공격력(체력·방어 재산정표)','','발악의 "전조"는 최소 5초, 사방신은 8~10초. 안전지대·차단·취소 같은 기믹이 반드시 하나 있어야 함'),
]
for r in rules: ws.append(r)
style_header(ws)
for row in ws.iter_rows(min_row=2):
    for c in row: c.alignment=Alignment(wrap_text=True,vertical='top'); c.font=Font(name=F); c.border=bd
    row[0].font=Font(name=F,bold=True)
for i,w in enumerate((14,46,46,56),1): ws.column_dimensions[get_column_letter(i)].width=w
# 2 설계표
ws2=wb.create_sheet('설계표')
heads=['등급','몹','기본 공격력','구분','기술','기존/신규','피해','부가 효과·CC','전조·예고','쿨타임·발동','발악 유형','생존 기믹']
ws2.append(heads); style_header(ws2)
for r in d['rows']: ws2.append(r)
for row in ws2.iter_rows(min_row=2):
    kind=row[3].value
    for c in row:
        c.font=Font(name=F); c.alignment=Alignment(wrap_text=True,vertical='top'); c.border=bd
        if kind in col: c.fill=PatternFill('solid',fgColor=col[kind])
    row[3].font=Font(name=F,bold=True)
for i,w in enumerate((11,14,9,7,24,10,26,38,30,20,9,46),1): ws2.column_dimensions[get_column_letter(i)].width=w
ws2.freeze_panes='C2'; ws2.auto_filter.ref=f'A1:L{ws2.max_row}'
# 3 요약
ws3=wb.create_sheet('요약')
ws3.append(['등급','몹','기본 공격력','약패턴 수','큰 패턴 수','발악 패턴 수']); style_header(ws3)
for r in d['summ']: ws3.append(r)
n=ws3.max_row
for row in ws3.iter_rows(min_row=2):
    for c in row: c.font=Font(name=F); c.border=bd; c.alignment=Alignment(horizontal='center' if c.column>2 else 'left')
ws3.append(['합계','','',f'=SUM(D2:D{n})',f'=SUM(E2:E{n})',f'=SUM(F2:F{n})'])
for c in ws3[ws3.max_row]: c.font=Font(name=F,bold=True)
for i,w in enumerate((12,16,12,10,10,12),1): ws3.column_dimensions[get_column_letter(i)].width=w
ws3.freeze_panes='A2'
wb.save('/home/claude/animal-folklore/특수공격_설계안.xlsx')
