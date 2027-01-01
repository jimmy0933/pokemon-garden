# 天空和合成
import numpy as np
from PIL import Image, ImageFilter
from scipy.ndimage import map_coordinates, gaussian_filter
fg=Image.open('nt/day.png').convert('RGBA'); W,H=fg.size; k=W/1380; f=np.asarray(fg).astype(float)/255; d=np.asarray(Image.open('nt/dd.png').convert('RGB')).astype(float)[...,0]/255
L=np.random.default_rng(5).random((256,256)); Y,X=np.mgrid[0:H,0:W]/k
def nz(x,y): return map_coordinates(L,[y%256,x%256],order=1,mode='grid-wrap')
def fbm(x,y,n=6): return sum(nz(x*2**i+i*17,y*2**i+i*31)*.5**i for i in range(n))/2
def h(c): return np.array([c>>16&255,c>>8&255,c&255])/255
def ss(a,b,x): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
def grad(st):
    o=np.zeros((H,W,3))
    for i in range(3): o[...,i]=np.interp(Y/600,[s[0] for s in st],[h(s[1])[i] for s in st])
    return o
S=grad([(0,0x4E9AE0),(.45,0x9CD0F4),(.72,0xFBE8C8),(1,0xFBE8C8)]); D=ss(.47,.7,fbm(X/170,Y/62,7)); lt=ss(.75,.4,fbm(X/170-.05,Y/62+.12,7)); S=S*(1-D[...,None]*.9)+(h(0xC4D4EC)*(1-lt[...,None])+np.ones(3)*lt[...,None])*D[...,None]*.9
a=f[...,3:]; c=f[...,:3]; fog=(1-np.exp(-np.clip(d*460-62,0,999)/190))*.85; c=c*(1-fog[...,None])+h(0xD4E4EC)*fog[...,None]; O=S*(1-a)+c*a
def bl(z,s): return np.stack([gaussian_filter(z[...,i],s) for i in range(3)],-1)
Image.fromarray((O.clip(0,1)*255).astype('uint8')).save('nt/day_.png')
