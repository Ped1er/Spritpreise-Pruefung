import os
os.makedirs('img', exist_ok=True)
from PIL import Image, ImageDraw, ImageFont
import glob
def f(n,b=False):
    c=[x for x in glob.glob('/usr/share/fonts/**/*.ttf',recursive=True) if ('DejaVuSansMono' in x or 'LiberationMono' in x) and (('Bold' in x)==b) and 'Oblique' not in x and 'Italic' not in x]
    return ImageFont.truetype(sorted(c)[0],n) if c else ImageFont.load_default(n)
def bon(title,street,date,l,p,total,fuel,mode='RGB',bg=(250,248,240)):
    w,h=900,1500; im=Image.new(mode,(w,h),bg); d=ImageDraw.Draw(im); y=60
    ink=(30,30,30) if mode=='RGB' else (30,30,30,255); red=(190,30,30) if mode=='RGB' else (190,30,30,255)
    def c(t,s,b=False,col=ink):
        nonlocal y; ft=f(s,b); d.text(((w-d.textlength(t,font=ft))/2,y),t,font=ft,fill=col); y+=int(s*1.5)
    def r(a,b,s=36,bo=False):
        nonlocal y; ft=f(s,bo); d.text((70,y),a,font=ft,fill=ink); d.text((w-70-d.textlength(b,font=ft),y),b,font=ft,fill=ink); y+=int(s*1.7)
    c('MUSTER - ERFUNDEN',50,True,red); y+=30; c(title,54,True); c(street,32); c('12345 Musterstadt',32); y+=40
    r('Datum',date); r('Zapfsäule','3'); d.line((70,y,w-70,y),fill=ink,width=3); y+=30
    r(fuel,''); r('Menge',l+' l'); r('Preis/l',p+' EUR'); y+=20; d.line((70,y,w-70,y),fill=ink,width=3); y+=30
    r('SUMME',total+' EUR',52,True); y+=60; c('Kein echter Beleg.',36); c('Nur zum Testen der App',36); c('Spritpreise.',36); y+=40; c('MUSTER - ERFUNDEN',50,True,red); return im
for i,(d,l,p,t) in enumerate([('07.12.2026','43,36','1,715','74,36'),('23.11.2026','39,55','1,693','66,97'),('09.11.2026','46,51','1,674','77,85')],1):
    bon('TESTTANK %d'%i,'Beispielweg %d'%i,d,l,p,t,'Super E10').save(f'img/s{i}.jpg',quality=80)
b=bon('KAMERABILD','Beispielweg 7','15.12.2026','38,40','1,719','66,01','Super E10')
ex=Image.Exif(); ex[0x0112]=6; b.rotate(90,expand=True).save('img/Kassenbon-Foto.jpg',quality=85,exif=ex)
b=bon('DURCHSICHTIG','Beispielweg 8','16.12.2026','30,00','1,700','51,00','Super E10','RGBA',(0,0,0,0)); b.save('img/Kassenbon-durchsichtig.png')
bon('PDF-BELEG','Beispielweg 9','17.12.2026','25,00','1,800','45,00','Super E10').save('img/Kassenbon.pdf',resolution=150)
open('img/kein-Bild.jpg','w').write('Das ist absichtlich kein Bild, nur Text.\n')
