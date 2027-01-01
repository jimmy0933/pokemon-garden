import os,sys,glob,re
import numpy as np
from concurrent.futures import ThreadPoolExecutor
from PIL import Image, ImageEnhance
D=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../app/src/main/assets/c'); os.makedirs(D,exist_ok=True)
def grp(f):
    b=os.path.basename(f)[:-4]; return re.sub(r'(h\d|[a-z]\d+)$','',b)
BOT={}
def bottom(f):
    im=Image.open(f).convert('RGBA'); a=np.array(im.getchannel('A')); r=np.where((a>150).sum(1)>=3*im.width/416)[0]; return grp(f),(r.max()+1)/(im.width/130)-85
SCL={'taro':.88} # 個別縮放
FLOAT=('fbubble','fcloud')
def one(f):
    n=os.path.basename(f)[:-4]; n=re.sub(r'^(f(?!oxtail)\w+?)i(\d+)$',lambda m:f'{m[1]}w{int(m[2])*2}',n); n=re.sub(r'^(f(?!oxtail)\w+?)o(\d+)$',lambda m:f'{m[1]}w{int(m[2])*2+1}',n)
    im=Image.open(f).convert('RGBA'); al=im.getchannel('A'); im=ImageEnhance.Color(ImageEnhance.Brightness(im).enhance(1.1)).enhance(1.14); im.putalpha(al); S=im.width; k=S/130; a=np.array(im.getchannel('A')).astype(float)/255
    ys,xs=np.where(a>.02); g=grp(f); bt=27.5 if g in FLOAT else min(36,max(20,BOT[g])); gy=int((85+bt)*k); dy=27.5-bt   # 腳底對齊地面
    w=a[int(S*.45):gy+4].max(0); xx=np.where(w>.5)[0]
    if len(xx):
        low=np.where(a[gy-int(9*k):gy+6].max(0)>.4)[0]; fl=g in FLOAT or len(low)==0; 
        if fl: low=xx
        cx=(low.min()+low.max())/2; hw=max((low.max()-low.min())/2*(.8 if fl else 1.12), 11*k); Y,X=np.mgrid[0:S,0:S]
        if n.startswith('fbubble'): hw=24*k
        r=np.hypot((X-cx)/hw,(Y-(gy-.5*k))/(hw*.24+1.5*k)); sh=np.clip(1.15-r,0,1)**1.1*(.38 if fl else .6)
        big=Image.fromarray(np.dstack([np.full((S,S),26),np.full((S,S),14),np.full((S,S),38),(sh*255)]).astype('uint8'),'RGBA'); big.alpha_composite(im); im=big
    al=np.array(im); al[al[...,3]<4]=0; im=Image.fromarray(al); x0,y0,x1,y1=im.getbbox(); x0=max(0,x0-1); y0=max(0,y0-1); x1=min(S,x1+1); y1=min(S,y1+1)
    c=im.crop((x0,y0,x1,y1)); c.save(f'{D}/{n}.webp',quality=84,alpha_quality=88,method=5)
    z=SCL.get(re.sub(r'\d','',g),1); return f'{n} {(x0/k-65)*z:.2f} {(y0/k-85+dy-27.5)*z+27.5:.2f} {(x1-x0)/k*z:.2f} {(y1-y0)/k*z:.2f}'
F=sorted(f for f in glob.glob('out/*.png') if not f.endswith('.tmp.png'))
with ThreadPoolExecutor(3) as e:
    for g,b in e.map(bottom,F): BOT[g]=max(BOT.get(g,-99),b)
    print({k:round(v,1) for k,v in BOT.items()})
    L=list(e.map(one,F))
open(D+'/index.txt','w').write('\n'.join(L)+'\n'); print(len(L), sum(os.path.getsize(f) for f in glob.glob(D+'/*'))/1e6,'MB')
