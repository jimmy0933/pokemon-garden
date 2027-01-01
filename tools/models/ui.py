# 介面材質：高度圖 → 法線 → 月光、高光、環境光，輸出九宮格圖。
import numpy as np, os
from PIL import Image
from scipy.ndimage import gaussian_filter, map_coordinates
O=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../app/src/main/assets/u'); os.makedirs(O,exist_ok=True); Q=4
L=np.random.default_rng(3).random((128,128))
def nz(x,y): return map_coordinates(L,[y%128,x%128],order=1,mode='grid-wrap')*2-1
def fbm(x,y,n=4): return sum(nz(x*2**i+i*17,y*2**i+i*31)*.5**i for i in range(n))
def ss(a,b,x): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
def h(c): return np.array([c>>16&255,c>>8&255,c&255])/255
def rr(w,hh,m,r):
    """到圓角方框邊緣的距離（裡面是正的），單位是遊戲單位。"""
    Y,X=(np.mgrid[0:hh*Q,0:w*Q]+.5)/Q; ax=np.abs(X-w/2)-(w/2-m-r); ay=np.abs(Y-hh/2)-(hh/2-m-r); return r-np.hypot(np.maximum(ax,0),np.maximum(ay,0))-np.minimum(np.maximum(ax,ay),0),X,Y
def light(z,g=1.0):
    gy,gx=np.gradient(z*Q); n=np.stack([-gx*g,-gy*g,np.ones_like(z)],-1); n/=np.linalg.norm(n,axis=-1,keepdims=True); l=np.array([-.42,-.62,.66]); l/=np.linalg.norm(l); v=l+[0,0,1]; v/=np.linalg.norm(v); return n,np.clip(n@l,0,1),np.clip(n@v,0,1)
def save(n,c,a): a=np.broadcast_to(a,c.shape[:2]); Image.fromarray((np.dstack([c,a]).clip(0,1)*255+.5).astype('uint8'),'RGBA').save(f'{O}/{n}.webp',lossless=True)
def grain(t,s): return .5*fbm(s*.05+3*nz(s*.01,t*.15),t*.9)+.5*np.sin(t*2.6+2.2*fbm(s*.03,t*.25))
def wood(d,X,Y,w,hh,c1,c2):
    """木紋沿著框走。"""
    side=np.minimum(X,w-X)<np.minimum(Y,hh-Y); t=np.where(side,np.minimum(X,w-X)+7*(X>w/2),np.minimum(Y,hh-Y)+20+7*(Y>hh/2)); s=np.where(side,Y,X); g=grain(t,s); return h(c1)+(h(c2)-h(c1))*ss(-.9,.9,g)[...,None],g
def over(c1,a1,c2,a2): a=a1+a2*(1-a1); return (c1*a1[...,None]+c2*(a2*(1-a1))[...,None])/np.maximum(a,1e-4)[...,None],a
def shadow(d,dy,bl,op): s=np.roll(d>0,int(dy*Q),0).astype(float); return gaussian_filter(s,bl*Q)*op
def framed(name,w,hh,m,r,rim,pillow,c1,c2,sh=(3.5,2.6,.55),gloss=1.0,deep=1.6):
    """木框＋可染色的中心。name_d 乘上顏色，name_o 疊在上面。"""
    d,X,Y=rr(w,hh,m,r); q=np.clip(d/rim,0,1); z=rim*.62*np.sqrt(np.clip(1-(2*q-1)**2,0,1))*(d<rim)
    wc,g=wood(d,X,Y,w,hh,c1,c2); z2=z+.1*g*(d<rim); n,df,sp=light(z2,1.0); o=wc*(.34+.95*df)[...,None]+(sp**38*.5)[...,None]*h(0xFFF0D0); oa=ss(-.13,.13,d)*ss(rim+.13,rim-.13,d); o*=(.55+.45*ss(0,.9,d)*ss(rim,rim-.9,d))[...,None]
    e=d-rim; p=np.clip(e/pillow,0,1); zi=deep*np.sqrt(np.clip(1-(1-p)**2,0,1)); n,df,sp=light(zi); ao=.62+.38*ss(0,2.6,e); v=(Y-hh/2)/(hh/2-m-rim); D=(.40+.80*df)*ao*(1.05-.10*v); da=ss(-.5,.1,e); save(name+'_d',np.repeat(np.clip(D,0,1)[...,None],3,-1),da)
    # 中心高光：上緣一條亮帶、邊緣高光、底部反光
    top=ss(.9,2.6,e)*ss(-.02,-.3,v+.12)*ss(-1.3,-.35,v)*(np.abs(v)<1); H_=(sp**60*.75*(e>0)+gloss*.30*top*(e>0)+.12*gloss*ss(.72,.95,v)*(e>.6)); c,a=over(o,oa,np.ones_like(o),np.clip(H_,0,1)); c,a=over(c,a,np.zeros_like(o)+h(0x10061C),shadow(d,sh[0],sh[1],sh[2])*(d<=.1)); save(name+'_o',c,a)
framed('btn',68,68,10,14,3.6,6.5,0x6A3C1E,0xB87840)
framed('btnp',68,68,10,14,3.6,4,0x5A3018,0x9A6030,(1.2,1.2,.5),.45,.7)
framed('card',126,126,18,21,8,3,0x5E341A,0xB07440,(6,4.5,.6),0,.5)
framed('slot',60,60,7,12,2.8,3.5,0x6A3C1E,0xB87840,(2.2,1.8,.5),.55,.9)
framed('slotp',68,68,11,12,2.8,3.5,0xC88A20,0xFFE890,(3.5,3.2,.6),.55,.9)
def plaque(name,w,m,r,deep,sh,inset=False):
    """沒有框的小牌子；inset 是凹槽。"""
    d,X,Y=rr(w,w,m,r); p=np.clip(d/(r*.8),0,1); z=deep*np.sqrt(1-(1-p)**2)*(-1 if inset else 1); n,df,sp=light(z); v=(Y-w/2)/(w/2-m); D=(.36+.84*df)*(.72+.28*ss(0,1.1,d))*(1.06-.1*v); a=ss(-.13,.13,d); save(name+'_d',np.repeat(D.clip(0,1)[...,None],3,-1),a); H_=sp**50*.7*(d>0)+(0 if inset else .26*ss(.5,1.6,d)*ss(0,-.35,v+.1)); c,a2=over(np.ones((w*Q,w*Q,3)),np.clip(H_,0,1),np.zeros((w*Q,w*Q,3))+h(0x10061C),shadow(d,sh[0],sh[1],sh[2])*(d<=.1)); save(name+'_o',c,a2)
plaque('plaq',38,5,8,1.5,(1.6,1.3,.5)); plaque('tiny',14,2,3,.8,(.7,.6,.4)); plaque('disc',54,7,20,4.2,(2,1.8,.5)); plaque('well',36,2,8,1.5,(0,.1,0),True)
# 羊皮紙紋理（可平鋪）、木板卡片列
N=256; Y,X=np.mgrid[0:N,0:N]; 
def tile(s,o,n=4): return sum(map_coordinates(np.random.default_rng(o+i).random((s*2**i,s*2**i)),[Y*s*2**i/N,X*s*2**i/N],order=1,mode='grid-wrap')*.55**i for i in range(n))/2.1
g=tile(40,9,3)*.25; n,df,sp=light(g); al=np.clip((.66-df)*.9+.16*(tile(4,20)-.38)+.03,0,.2); save('paper',np.zeros((N,N,3))+h(0x7A4A20),al)
W,HH=512,176; Y,X=np.mgrid[0:HH*2,0:W*2]/2.; row=np.floor((Y-12)/41); yy=(Y-12)%41; k=2*np.pi/W; gr=sum(np.sin(k*(i+1)*X+row*i*3+yy*.35*(1+i*.3))*.5/(i+1) for i in range(4)); gg=np.sin(yy*1.05+gr*2.2+row*9)+.5*np.sin(yy*2.7+gr*3+row*5)
c=h(0x5A321A)+(h(0xA4683A)-h(0x5A321A))*(.5+.3*gg+.12*np.sin(row*2.3))[...,None]; z=.10*gg+1.2*np.sqrt(np.clip(1-(1-np.clip(np.minimum(yy,41-yy)/3,0,1))**2,0,1)); rail=Y<12; z=np.where(rail,4*np.sqrt(np.clip(1-((Y-6)/6)**2,0,1))+.06*gg,z)
Q=2; n,df,sp=light(z); o=c*(.3+.95*df)[...,None]+(sp**30*.3)[...,None]*h(0xFFE0B0); o=np.where(rail[...,None],o*1.25,o*(.55+.45*ss(12,24,Y))[...,None]); Image.fromarray((o.clip(0,1)*255).astype('uint8')).save(f'{O}/tray.webp',quality=90); print(sum(os.path.getsize(f'{O}/{f}') for f in os.listdir(O))/1e3,'KB',os.listdir(O))
