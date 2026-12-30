import re,html,sys,os
os.chdir(os.path.dirname(os.path.abspath(__file__)))
e=html.escape
secs=[]
for ln in open('schritte.txt',encoding='utf8'):
    ln=ln.rstrip('\n')
    if ln.startswith('# '): k,t=ln[2:].split(' ',1); secs.append(dict(k=k,t=t,intro='',warn=[],s=[]))
    elif ln.startswith('## '):
        t=ln[3:]; kern=t.endswith(' [kern]'); secs[-1]['s'].append(dict(t=t.replace(' [kern]',''),kern=kern,do=[],ex=[],w=[]))
    elif ln.startswith('> '): secs[-1]['intro']+=ln[2:]
    elif ln.startswith('- '): secs[-1]['s'][-1]['do'].append(ln[2:])
    elif ln.startswith('= '): secs[-1]['s'][-1]['ex'].append(ln[2:])
    elif ln.startswith('! '): (secs[-1]['s'][-1]['w'] if secs[-1]['s'] else secs[-1]['warn']).append(ln[2:])
    elif ln.strip(): sys.exit('? '+ln)
nav=''.join(f'<a href="#{s["k"]}"><b>{s["k"]}</b><span>{e(s["t"])}</span><i data-n="{s["k"]}"></i></a>' for s in secs)
body=''
for s in secs:
    body+=f'<section id="{s["k"]}" class="ab"><h2><span>{s["k"]}</span> {e(s["t"])}</h2><p class="intro">{e(s["intro"])}</p>'+''.join(f'<p class="warn">{e(w)}</p>' for w in s['warn'])
    for i,x in enumerate(s['s'],1):
        d=f'{s["k"]}{i}'; assert x['do'] and x['ex'],d
        body+=f'''<article id="{d}" class="st{' kern' if x['kern'] else ''}" data-t="{e(x['t'],True)}"><header><h3><span>{d}</span> {e(x['t'])}{'<em>Kernpunkt</em>' if x['kern'] else ''}</h3><div class="wahl" role="radiogroup" aria-label="Ergebnis {d}">{''.join(f'<label class="{c}"><input type="radio" name="{d}" value="{c}"><span>{l}</span></label>' for c,l in (('ok','OK'),('fehler','Fehler'),('aus','Ausgelassen')))}</div></header><div class="zwei"><div><h4>Das tust du</h4>{''.join(f'<p>{e(z)}</p>' for z in x['do'])}</div><div><h4>Das soll passieren</h4>{''.join(f'<p>{e(z)}</p>' for z in x['ex'])}</div></div>{''.join(f'<p class="warn">{e(w)}</p>' for w in x['w'])}<div class="form" hidden></div></article>'''
    body+='</section>'
t=open('vorlage.html',encoding='utf8').read()
for a,b in (('@@KOPF@@',open('kopf.html',encoding='utf8').read()),('@@PROT@@',open('protokoll.html',encoding='utf8').read()),('@@NAV@@',nav),('@@BODY@@',body)): t=t.replace(a,b)
open('../../Anleitung.html','w',encoding='utf8').write(t); print(sum(len(s['s']) for s in secs),'Schritte',sum(x['kern'] for s in secs for x in s['s']),'Kern')
