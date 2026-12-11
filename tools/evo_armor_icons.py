# 사신수 소재 진화 갑옷 아이콘 (사용자 그림 2026-12-11): 현무 등딱지 투구 · 주작 깃털 망토(날개 달린 것 포함) · 청룡 비늘 치마갑옷 · 백호 털가죽 신발 덮개.
# 다른 생성기(divine_gear_gen 등)를 다시 돌린 뒤에는 이것을 마지막에 돌릴 것.
import os
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/main/resources/assets/animalfolklore/textures/item")
def C(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
COL = {"G": C("26301f"), "L": C("6a9a48"), "R": C("5a8a40"), "N": C("3a3440"), "W": C("e8e4ee"),
       "F": C("d0302a"), "D": C("8c1a1c"), "O": C("ff8a2a"), "Y": C("ffb030"), "A": C("e8a838"),
       "B": C("1f5fc0"), "C": C("3fc8e8"), "K": C("1c1c22"), "S": C("f2f0ea"), "T": C("dedad2")}
ICONS = {
    "black_tortoise_helmet": ["................", "................", "......GGGG......", "....GGLGGLGG....", "...GLGGLGGLGG...", "...GGLGGLGGLG...",
                              "..GLGGLGGLGGLG..", "..RRRRRRRRRRRR..", ".RRRRRRRRRRRRRR.", "..NNNNNNNNNNNN..", "..NWWNNNNNNWWN..", "..NN........NN..",
                              "................", "................", "................", "................"],
    "vermilion_chestplate": ["................", "...DFFA..AFFD...", "..DFFFFDDFFFFD..", ".FFFFFFDDFFFFFF.", "FFOFFFFDDFFFFOFF", "FOFFDFFDDFFDFFOF",
                             "OFFFDFFDDFFDFFFO", "FFOFDFFDDFFDFOFF", ".OFFDFFDDFFDFFO.", "..OFFDFDDFDFFO..", "..OFOFFDDFFOFO..", "...O.OFDDFO.O...",
                             "......OFFO......", ".......OO.......", "................", "................"],
    "azure_dragon_leggings": ["................", "..KKKKKKKKKKKK..", "..BBBBBBBBBBBB..", ".BBCBBBCBBBCBBB.", ".BCCBBCCBBCCBBC.", ".BBBBBBBBBBBBBB.",
                              "BBCBBBCBBBCBBBCB", "BCCBBCCBBCCBBCCB", ".C.CC.CC.CC.CC..", "..NNNN..NNNN....", "..NNNN..NNNN....", "................",
                              "................", "................", "................", "................"],
    "white_tiger_boots": ["................", "................", "................", "..TSTS....TSTS..", "..SSSS....SSSS..", "..SKKS....SKKS..",
                          "..SSSS....SSSS..", "..KKSS....KKSS..", ".SSSSS...SSSSS..", "SSKSSS..SSKSSS..", "SSSSSS..SSSSSS..", "KSKSKT..KSKSKT..",
                          "................", "................", "................", "................"],
}

def draw(rows):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in COL: img.putpixel((x, y), COL[ch])
    src = img.copy()
    for y in range(16):
        for x in range(16):
            if src.getpixel((x, y))[3]: continue
            if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                img.putpixel((x, y), C("141018"))
    return img

if __name__ == "__main__":
    for name, rows in ICONS.items():
        draw(rows).save(os.path.join(A, name + ".png"))
    # 날개 달린 주작의 갑옷: 같은 망토 + 양옆 금빛 날개 끝
    w = [r for r in ICONS["vermilion_chestplate"]]
    w[2] = "Y" + w[2][1:-1] + "Y"; w[3] = "Y" + w[3][1:-1] + "Y"
    draw(w).save(os.path.join(A, "vermilion_winged_chestplate.png"))
