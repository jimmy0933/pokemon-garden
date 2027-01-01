import sys,os,time
from plant import *
import foes
from zombie import pose
OUT='out'; os.makedirs(OUT,exist_ok=True); w,n=int(sys.argv[1]),int(sys.argv[2])
J=[('p',k,l) for l in (1,2,3) for k in PL]+[('f',k,0) for k in foes.Z]; J=J[w::n]; only=sys.argv[3:]
def R1(name,px,spp,fn):
    p=f'{OUT}/{name}.png'
    if os.path.exists(p): return
    fn(); render(p+'.tmp.png',px,spp); os.rename(p+'.tmp.png',p)
for t,k,l in J:
    if only and k not in only: continue
    t0=time.time()
    if t=='p':
        if os.path.exists(f'{OUT}/{k}{l}h1.png'): continue
        R=plant(k,l)
        for i in range(8): R1(f'{k}{l}i{i}',416,22,lambda: ppose(R,i/8,'idle'))
        for m,c in (('hit','m'),('sad','s'),('low','l')): R1(f'{k}{l}{c}0',416,22,lambda: ppose(R,.1,m))
        R1(f'{k}{l}h0',820,26,lambda: ppose(R,0,'idle')); R1(f'{k}{l}h1',820,26,lambda: ppose(R,0,'hit'))
    else:
        if os.path.exists(f'{OUT}/f{k}h0.png'): continue
        R=foes.build(k)
        for i in range(12): R1(f'f{k}i{i}',416,22,lambda: pose(R,i/12))
        for i in range(6): R1(f'f{k}e{i}',416,22,lambda: pose(R,i/6,True))
        R1(f'f{k}h0',820,26,lambda: pose(R,.1))
    print('DONE',t,k,l,round(time.time()-t0,1),flush=True)
