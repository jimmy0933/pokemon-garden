import sys,os
from plant import *
import foes
from zombie import pose
from tree import tree
w,n=int(sys.argv[1]),int(sys.argv[2])
J=[('f',k) for k in foes.Z]+[('t',i) for i in range(11)]
def R1(name,fn):
    p=f'out/{name}.png'
    if os.path.exists(p): return
    fn(); render(p+'.tmp.png',416,22); os.rename(p+'.tmp.png',p)
for t,k in J[w::n]:
    if t=='t':
        if not os.path.exists(f'out/tree{k}x0.png'): R=tree(k); R1(f'tree{k}x0',lambda: ppose(R,0))
    elif not os.path.exists(f'out/f{k}o11.png'):
        R=foes.build(k)
        for i in range(12): R1(f'f{k}o{i}',lambda: pose(R,(i+.5)/12))
    print('DONE',t,k,flush=True)
