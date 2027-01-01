# 天空和合成
import numpy as np
from PIL import Image, ImageFilter
from scipy.ndimage import map_coordinates, gaussian_filter
fg=Image.open('nt/fg.png').convert('RGBA'); W,H=fg.size; k=W/1380; f=np.asarray(fg).astype(float)/255; d=np.asarray(Image.open('nt/d.png').convert('RGB')).astype(float)[...,0]/255
L=np.random.default_rng(5).random((256,256)); Y,X=np.mgrid[0:H,0:W]/k
def nz(x,y): return map_coordinates(L,[y%256,x%256],order=1,mode='grid-wrap')
def fbm(x,y,n=6): return sum(nz(x*2**i+i*17,y*2**i+i*31)*.5**i for i in range(n))/2
def h(c): return np.array([c>>16&255,c>>8&255,c&255])/255
def ss(a,b,x): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
def grad(st):
    o=np.zeros((H,W,3))
    for i in range(3): o[...,i]=np.interp(Y/600,[s[0] for s in st],[h(s[1])[i] for s in st])
    return o
S=grad([(0,0x0E1038),(.3,0x232660),(.5,0x4A3F86),(.63,0x8A5E96),(.72,0xC88A96),(1,0xC88A96)])
mx,my,mr=1250,112,50; r=np.hypot(X-mx,Y-my); S+=h(0xFFE2B0)*(.42*np.exp(-r/75)+.16*np.exp(-r/260))[...,None]
b=(Y-(60+.16*X+30*np.sin(X/260)))/(85+.02*X); mw=np.exp(-b*b)*(.35+1.1*fbm(X/90,Y/60)**1.5)*(1-.8*ss(.5,.68,fbm(X/70+9,Y/34+4))); S+=(h(0xB0A0FF)*.34)*(mw*ss(420,150,Y))[...,None]+h(0xFFB0D8)*.1*(mw**3)[...,None]
R=np.random.default_rng(2); st=np.zeros((H,W)); n=2300; xs=R.uniform(0,W-2,n).astype(int); ys=(R.random(n)**1.3*.62*H).astype(int); st[ys,xs]=R.random(n)**9*3+.12; st*=(1-ys.mean()*0); tint=np.where(R.random((1,))>2,1,1)
sm=gaussian_filter(st,.55*k**.5)*2.2; big=np.zeros((H,W)); q=st>1.6; big[q]=st[q]; gl=gaussian_filter(big,2.2*k)*5*k; S+=(sm*(1-Y/480).clip(.1,1))[...,None]*h(0xFFF6E8)+(gl*(1-Y/460).clip(0,1))[...,None]*h(0xC8D8FF)
# 月亮：球面打光、坑洞
u=(X-mx)/mr; v=(Y-my)/mr; rr=np.hypot(u,v); z=np.sqrt(np.clip(1-rr*rr,0,1)); ma=.5*fbm(u*1.6+3,v*1.6+8)+.5*fbm(u*3+1,v*3+5); alb=.72+.4*(1-ss(.42,.62,ma))-.05; hm=fbm(u*9+4,v*9+2,5)*.05
C=np.random.default_rng(8)
for _ in range(70): a,rd=C.uniform(0,6.28),C.random()**.5*.95; cr=C.random()**4*.15+.018; dd=np.hypot(u-rd*np.cos(a),v-rd*np.sin(a))/cr; hm+=cr*.3*(np.exp(-((dd-1)/.25)**2)-.9*ss(1,.3,dd)); alb=alb+.1*np.exp(-((dd-1)/.3)**2)
gy,gx=np.gradient(hm); g=mr*k; nx=u-gx*g*.9; ny=v-gy*g*.9; l=np.clip((-.38*nx-.42*ny+.83*z),0,1.2); mc=(h(0xFFF0CC)*(alb*(.28+.92*l))[...,None]).clip(0,1); mA=ss(1.015,.985,rr)[...,None]; S=S*(1-mA)+mc*mA
# 雲：往月亮方向取樣算透光
def cloud(x,y): e=fbm(x/150,y/52,7)+.05*np.sin(x/200); return e
band=np.exp(-((Y-205-22*np.sin(X/230))/62)**2)+.6*np.exp(-((Y-330)/40)**2)+.55*np.exp(-((Y-60)/38)**2)*ss(900,200,X)
D=ss(.44,.72,cloud(X+40,Y)*(.55+.62*band)); dx=(mx-X)/(r+1); dy=(my-Y)/(r+1); T=sum(ss(.44,.72,cloud(X+40+dx*t,Y+dy*t)*(.55+.62*band)) for t in (7,16,28))/3
lt=np.exp(-1.7*T)*(.3+1.15*np.exp(-r/330)); cc=h(0x5A4A8E)*.75+h(0xFFD8C8)*lt[...,None]*.95; a=(D*.82*ss(0,40,Y+10))[...,None]; S=S*(1-a)+cc.clip(0,1)*a
S=S.clip(0,1)
a=f[...,3:]; c=f[...,:3]; fog=(1-np.exp(-np.clip(d*460-62,0,999)/170))*.9; fc=grad([(0,0x6A5A9A),(.55,0x7A5E9C),(.68,0xB07E9E),(1,0x8A6A98)]); c=c*(1-fog[...,None])+fc*fog[...,None]
mist=np.exp(-((Y-418)/17)**2)*.34*fbm(X/120,Y/30)*ss(60,110,d*460); c=c*(1-mist[...,None])+h(0xE8B8C8)*mist[...,None]
O=S*(1-a)+c*a
w=np.clip(O-.72,0,1)*np.array([1,.8,.5]); O=O+np.stack([gaussian_filter(w[...,i],14*k) for i in range(3)],-1)*1.5   # 光暈
O=np.clip(O,0,1); Image.fromarray((O*255+R.random(O.shape)*.9).clip(0,255).astype('uint8')).save('nt/night.png')
