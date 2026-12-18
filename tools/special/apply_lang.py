# desp_lang.py 의 발악 이름·힌트를 lang 파일에 넣는다
import json, os
here = os.path.dirname(os.path.abspath(__file__))
exec(open(os.path.join(here, 'desp_lang.py'), encoding='utf-8').read())
base = os.path.join(here, '../../src/main/resources/assets/animalfolklore/lang/')
for f, idx in (('ko_kr', 0), ('en_us', 2)):
    p = base + f + '.json'
    data = json.load(open(p, encoding='utf-8'))
    for k, v in L.items():
        data['desperation.animalfolklore.' + k] = v[idx]
        data['desperation.animalfolklore.' + k + '.hint'] = v[idx + 1]
    open(p, 'w', encoding='utf-8').write(json.dumps(data, ensure_ascii=False, indent=2) + '\n')
print(len(L))
