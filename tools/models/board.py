import sys, os, time
from env import *
H = hx
# 底：種類 顏色；格子：種類 顏色；邊：種類 顏色；草色；散落物
T = dict(
 town=('grass', 0x7FA84E, 'grass', 0x94C45A, 'soil', 0x6E4A2C, 0, 'fl pb'),
 brick=('brick', 0x9A4A38, 'slab', 0xC0A890, 'brick', 0x8A4434, 0, 'pb lf'),
 park=('grass', 0x5E9C78, 'grass', 0x74B88A, 'stone', 0x7A8278, 0, 'fl pb'),
 plaza=('stone', 0x777EA6, 'slab', 0xB4B8D0, 'stone', 0x8C90AC, 0, 'pb'),
 market=('stone', 0x6A4E84, 'wood', 0xA06A4A, 'wood', 0x5A3A30, 0, 'pb cf'),
 dock=('water', 0x1E6A86, 'wood', 0xA87848, 'wood', 0x6A4626, 0, 'pd'),
 maple=('grass', 0xCC9040, 'grass', 0xE0AA54, 'soil', 0x6E4426, 0, 'ml pb'),
 snow=('snow', 0xC4D6EA, 'snow', 0xDCE8F4, 'wood', 0x7A5640, 0, 'pb'),
 star=('grass', 0x5470B4, 'grass', 0x6C8CD0, 'rock', 0x46507E, 0, 'sf pb'),
 dream=('grass', 0xE08CAE, 'grass', 0xF0A8C4, 'soil', 0x8A5068, 0, 'fl pt'),
 bamboo=('moss', 0x7A8468, 'grass', 0x76A850, 'wood', 0x9A9048, 0, 'bl pb'),
 beach=('sand', 0xD8B878, 'sand', 0xE8CE98, 'wood', 0xB08E60, 0, 'sh pb'),
 cave=('rock', 0x4A4470, 'slab', 0x6C66A0, 'rock', 0x3A3660, 0, 'ms cr'),
 lav=('grass', 0x8CA070, 'sand', 0xA890A8, 'soil', 0x5E4450, 0, 'lv pb'),
 pond=('water', 0x1E6A60, 'moss', 0x8A9A88, 'stone', 0x5E7068, 0, 'pd'),
 sakura=('grass', 0x94B476, 'slab', 0xC8B8BC, 'stone', 0x8E7480, 0, 'pt pb'),
 desert=('sand', 0xC8803E, 'sand', 0xDC9C58, 'rock', 0xA05E30, 0, 'pb'),
 sky=('cloud', 0x4E8AE0, 'cloud', 0xC4D8F8, 'cloud', 0xffffff, 0, ''),
 aurora=('snow', 0x9CC0D8, 'slab', 0xA8CCDC, 'rock', 0x5A86A0, 0, 'cr'),
 moon=('moon', 0x6E68A4, 'moon', 0x8E88C0, 'rock', 0x4A4480, 0, 'sf'))
def grass(n, x0, x1, y0, y1, h, c, seed, z=None, **k): a = H(c); return blades(n, x0, x1, y0, y1, h, a*.55, np.minimum(a*1.45+V(.03, .04, 0), 1), seed, z, **k)
def zfun(kind, c, seed, z0=0.0): return lambda x, y: field(kind, x, y, H(c), seed)[0]+z0
def place(mk, pts, sc, tilt=.25, z=None):
    """同一個小東西放很多份。"""
    if not len(pts): return
    e = empty('tpl'); mk(e); kids = list(e.children_recursive); R = np.random.default_rng(len(pts)); pts = np.asarray(pts, F); zz = z(pts[:, 0], pts[:, 1]) if z else pts[:, 0]*0
    from mathutils import Matrix, Euler
    for p, q in zip(pts, zz):
        m = Matrix.Translation((float(p[0]), float(p[1]), float(q))) @ Euler((R.normal(0, tilt), R.normal(0, tilt), R.uniform(0, TAU))).to_matrix().to_4x4() @ Matrix.Scale(sc*R.uniform(.7, 1.25), 4)
        for o in kids: c = o.copy(); bpy.context.scene.collection.objects.link(c); c.parent = None; c.matrix_basis = m @ o.matrix_basis
    for o in kids: bpy.data.objects.remove(o)
def rnd(n, B, seed): R = np.random.default_rng(seed); return np.stack([R.uniform(B[0], B[1], n), R.uniform(B[2], B[3], n)], 1)
def pebble(c): return lambda e: sculpt(lambda p: ell(p, (0, 0, .12), (.5, .4, .3))-.12*fbm(p, 1.4), (-.8, -.8, -.4), (.8, .8, .8), .08, lambda p: H(c)*(1+.35*fbm(p, 2))[:, None], 'clay', e)
def daisy(c1, cen=0xE8B030, n=9, L=.42, W=.13, st=.6):
    def f(e): tube([(0, 0, 0), (.04, 0, st)], .035, H(0x4C7A30), 'leaf', e, 6, 2); [leaf(L, W, H(c1)*.8, H(c1), e, rz(i*TAU/n)@rx(-.25), (.04, 0, st), 'petal', .2, .2, 1.1, 0, False, 8, 5, .015) for i in range(n)]; ball((.04, 0, st+.04), (.13, .13, .09), H(cen), 'petal', e, 12)
    return f
def fallen(c, kind='leaf', L=.9, W=.36): return lambda e: leaf(L, W, H(c)*.7, H(c), e, None, (0, 0, .12), kind, .35, .3, 1.3, .15, True, 14, 9, .02)
def maple(c):
    def f(e): [leaf(1.0-.16*abs(i), .24, H(c)*.7, H(c), e, rz(i*.62)@rx(.1), (0, 0, .15), 'leaf', .25, .2, 1.2, .1, True, 12, 7, .02) for i in range(-2, 3)]; tube([(0, 0, .15), (0, .6, .2)], .03, H(c)*.5, 'leaf', e, 6, 1)
    return f
def pad(e):
    def f(u, v): a = .22+u*(TAU-.44); r = v*1.9; return r*np.sin(a), -r*np.cos(a), .06+.1*v**6+.03*np.sin(a*9)*v
    surf(f, 50, 10, lambda u, v: mixc(mixc(H(0x2E6A2A), H(0x6FA84A), v), H(0xA8C878), (np.abs(np.sin(u*26)) > .97)*.6), 'leaf', e, .04)
def lily_(e): pad(e); [leaf(.95-.12*k, .26, H(0xF2B8D0), H(0xFFF0F6), e, rz(i*TAU/8+k*.4)@rx(-.35-.4*k), (0, 0, .2), 'petal', .5, .4, 1.3, 0, False, 10, 7, .02) for k in range(3) for i in range(8)]; ball((0, 0, .45), .17, H(0xF0C040), 'petal', e, 12)
def shell(e): surf(lambda u, v: ((u-.5)*1.5*np.sin(v*pi*.5)**.7, -v*.95*np.cos((u-.5)*2.2), .12+.3*np.sin(v*pi*.55)*np.cos((u-.5)*2.6)+.035*np.cos(u*50)*v), 50, 14, lambda u, v: mixc(H(0xE8A890), H(0xFBEBDC), .5+.5*np.sin(v*22)), 'gloss', e, .04)
def starf(c): return lambda e: sculpt(lambda p: np.minimum.reduce([cap(p, (0, 0, .15), (sin(a)*.75, cos(a)*.75, .1), .24, .07) for a in np.arange(5)*TAU/5])-.03*fbm(p, 5), (-1, -1, -.2), (1, 1, .6), .05, lambda p: H(c)*(1+.3*fbm(p, 4))[:, None], 'clay', e)
def shroom(c):
    def f(e): tube([(0, 0, 0), (.05, 0, .5), (0, 0, .95)], [.17, .13, .12], H(0xD8D0E8), 'petal', e, 12); sculpt(lambda p: smax(ell(p, (0, 0, .85), (.68, .68, .55)), .8-p[:, 2], .08), (-.8, -.8, .6), (.8, .8, 1.6), .05, H(c), 'glow', e)
    return f
def crystal(c):
    def f(e):
        for x, y, h, r, a in ((0, 0, 1.5, .28, 0), (.4, .1, .9, .2, .35), (-.35, .1, 1.05, .2, -.3)):
            m = ry(a); sculpt(lambda p: np.max(np.stack([np.cos(k*TAU/6)*((p-V(x, y, 0))@m)[:, 0]+np.sin(k*TAU/6)*((p-V(x, y, 0))@m)[:, 1]+np.maximum(0, ((p-V(x, y, 0))@m)[:, 2]-h*.7)*.6-r for k in range(6)], 0), 0), (-1.1, -.6, -.1), (1.2, .7, 2), .045, H(c), 'gloss', e)
    return f
def lavender_(e): [(tube([(0, 0, 0), (sin(a)*.3, cos(a)*.3, 1.3)], .03, H(0x5A7A48), 'leaf', e, 6, 1), [ball((sin(a)*(.22+.1*t), cos(a)*(.22+.1*t), .95+t*.6), .1-.04*t, H(0x8A62C8), 'petal', e, 8) for t in np.linspace(0, 1, 6)]) for a in np.arange(5)*TAU/5]
def extras(names, B, seed, z, k=1.0):
    for s in names.split():
        N = lambda n: rnd(int(n*k), B, seed+len(s)+ord(s[0]))
        if s == 'pb': [place(pebble(c), rnd(int(n*k), B, seed+i), q, .2, z) for i, (c, n, q) in enumerate([(0x9A94A0, 110, .8), (0x7A7480, 70, 1.3), (0xB8AFA4, 60, .6)])]
        if s == 'fl': [place(daisy(c, y), rnd(int(60*k), B, seed+20+i), 1.5, .15, z) for i, (c, y) in enumerate([(0xF6F2EA, 0xE8B030), (0xF0A8C0, 0xF0D870), (0xF0D050, 0xC87820), (0xB8A0E8, 0xF0E080)])]
        if s in ('lf', 'bl'): place(fallen(0x9AA84A if s == 'bl' else 0xB8783A, L=1.3, W=.2 if s == 'bl' else .4), N(130), 1.3, .3, z)
        if s == 'ml': [place(maple(c), rnd(int(110*k), B, seed+30+i), 1.35, .25, lambda x, y: z(x, y)+.45) for i, c in enumerate((0xC8401E, 0xE07A20, 0xE0A830))]
        if s == 'pt': place(fallen(0xF8C0D0, 'petal', .55, .3), N(700), 1.5, .3, lambda x, y: z(x, y)+.62)
        if s == 'cf': [place(fallen(c, 'petal', .4, .2), rnd(int(70*k), B, seed+40+i), 1.1, .4, z) for i, c in enumerate((0xF0C040, 0xE86080, 0x60B8E0))]
        if s == 'pd': place(pad, N(50), 1.5, .03, z); place(lily_, rnd(int(16*k), B, seed+50), 1.5, .03, z)
        if s == 'sh': place(shell, N(50), 1.2, .25, z); [place(starf(c), rnd(int(18*k), B, seed+60+i), 1.3, .12, z) for i, c in enumerate((0xD86A48, 0xE8A050))]
        if s == 'ms': [place(shroom(c), rnd(int(34*k), B, seed+70+i), 1.3, .15, z) for i, c in enumerate((0x4AA0F0, 0xA070F0, 0x40D0B8))]
        if s == 'cr': [place(crystal(c), rnd(int(22*k), B, seed+80+i), 1.25, .15, z) for i, c in enumerate((0x6A8AF0, 0xA884F0, 0x80D8F0))]
        if s == 'sf': [place(daisy(c, 0xFFF0A0, 5, .34, .14, .5), rnd(int(70*k), B, seed+90+i), 1.3, .15, z) for i, c in enumerate((0xF0E8A0, 0xA8C0FF))]
        if s == 'lv': place(lavender_, N(420), 2.3, .12, z)
def bg(k, path, px=1.6, spp=20, W=1380, HH=600):
    bk, bc, *_, ex = T[k]; seed = len(k)*7+ord(k[0]); setup(W, HH, px); X = W/20+2; Y = HH/20/SP+4; B = (-X, X, -Y, Y); grid(bk, *B, 7 if bk not in ('moon', 'cloud') else 6, H(bc), seed); z = zfun(bk, bc, seed)
    if bk == 'grass': [grass(150000, *B, .95, bc, seed+i, z, r=.055) for i in range(3)]
    if bk == 'moss': grass(60000, *B, .5, 0x5E8A38, seed, z, r=.05)
    extras(ex, B, seed, z); shot(path, spp)
TOP = 1.5
def strip(k, path, px=2.2, spp=24, v=0):
    """一整排：九格，前緣看得到厚度。畫布是 x -60..804、y -8..92。"""
    _, _, tk, tc, ek, ec, _, ex = T[k]; seed = len(k)*5+ord(k[1])+v*37; setup(864, 100, px); cx = lambda u: (u-372)/10; x0, x1, y0, y1 = cx(-48), cx(792), -4.55, 3.55
    def inside(x, y, r=1.3): q = np.maximum(np.abs(x)-(x1-x0)/2+r, 0); w = np.maximum(np.abs(y-(y0+y1)/2)-(y1-y0)/2+r, 0); return np.hypot(q, w)-r
    def tint(x, y, q, z):
        u = (x*10+372)/84; c = np.floor(u); f = (u-c-.5)*8.4; inb = (c >= 0) & (c < 9); d = np.where(inb, 4.2-np.abs(f), 9); g = ss(.05, .3, d); alt = np.where(inb, np.where(c % 2 == 0, 1.14, .84), .7); soft = tk in ('grass', 'snow', 'sand', 'cloud', 'moon'); amp = {'snow': .45, 'cloud': .6}.get(tk, 1)
        return np.minimum(q*(1+(alt-1)*amp)[:, None]*(1-(.35 if soft else .6)*(1-g))[:, None], 1), z*(.35 if tk in ('sand', 'snow', 'moon') else .2 if tk == 'cloud' else 1)-(.18 if soft else .35)*(1-g)
    def shape(x, y, z): s = inside(x, y); return (z+TOP)*ss(.05, -.28, s)-.3*ss(-.1, .1, s)
    o = grid(tk, x0-.3, x1+.3, y0-.3, y1+.3, 14, H(tc), seed, 0, shape, tint)
    e = H(ec)
    def body(p):
        q = V(0, 0, 0); s = inside(p[:, 0], p[:, 1]); d = smax(s-.32, p[:, 2]-TOP-.02+.35*ss(-.25, -.6, s), .14)
        if ek == 'stone': u = (p[:, 0]/2.6) % 1; d = d+.14*ss(.1, .02, np.minimum(u, 1-u))-.05*fbm(p, 1.2)
        elif ek == 'brick': r = np.floor(p[:, 2]/.55); u = (p[:, 0]/1.7+.5*(r % 2)) % 1; v = (p[:, 2]/.55) % 1; d = d+.1*ss(.09, .02, np.minimum(np.minimum(u, 1-u), np.minimum(v, 1-v)*.35))-.02*fbm(p, 2)
        elif ek == 'wood': u = (p[:, 0]/7.3+.2) % 1; d = d+.12*ss(.025, .008, np.minimum(u, 1-u))+.06*ss(.1, .02, np.abs(p[:, 2]-.8))-.02*fbm(p*V(.3, 1, 6), 1)
        elif ek == 'cloud': d = d-.5*(1-np.abs(nz(p, .55)))+.2-.2*fbm(p, 1.3)
        else: d = d-.14*fbm(p, 1.0)-.05*fbm(p, 3)
        return d
    def bc(p): n = fbm(p, 1.3); g = np.sin(p[:, 2]*16+3*fbm(p*V(.15, 1, 1), 1)) if ek == 'wood' else 0*n; q = e*(1.05+.4*n+.15*g)[:, None]; return q if ek != 'cloud' else mixc(H(0xA8BCE8), H(0xffffff), ss(-.2, 1.3, p[:, 2]))
    for a, b in zip(np.linspace(-43.4, 43.4, 5)[:-1], np.linspace(-43.4, 43.4, 5)[1:]): # 分段雕，省記憶體
        sculptopen(body, (a-.05, -5.7, -.2), (b+.05, 4.6, 2.2 if ek != 'cloud' else 2.6), .085, bc, 'cloud' if ek == 'cloud' else 'clay')
    z = lambda x, y: field(tk, x, y, H(tc), seed)[0]*(.35 if tk in ('sand', 'snow', 'moon') else 1)+TOP
    if ek == 'soil': place(pebble(0xB0A498), np.stack([np.random.default_rng(2+v).uniform(-42, 42, 90), np.full(90, y0-.28)], 1), .62, .5, lambda x, y: .35+.8*np.abs(np.sin(x*7.7)))
    if tk == 'grass':
        for c in range(-1, 10):
            a, b = max(x0+.15, cx(c*84)+.08), min(x1-.15, cx((c+1)*84)-.08); w = (b-a)/8.4; k2 = 1.22 if c % 2 == 0 else .74; g = H(tc)*k2; q = blades(int(5200*w), a, b, y0+.1, y1-.1, .62, g*.55, np.minimum(g*1.5+V(.03, .04, 0), 1), seed+c, z, r=.045, lean=(.35 if c % 2 else -.35, 0))
        blades(4200, x0, x1, y0-.12, y0+.14, .75, H(tc)*.5, H(tc)*1.5, 99, z, r=.05, lean=(0, -.8)); blades(2200, x0, x1, y1-.1, y1+.1, .7, H(tc)*.5, H(tc)*1.5, 98, z, r=.05)
    if tk == 'moss': blades(5000, x0, x1, y0, y1, .35, H(0x3E6A28), H(0x8ABA50), 97, z, r=.045)
    RNG.bit_generator.state = np.random.default_rng(v+5).bit_generator.state; extras(' '.join(q for q in ex.split() if q not in ('pd', 'lv', 'cr', 'ms')), (x0+.5, x1-.5, y0+.4, y1-.4), seed+3, z, .085); shot(path, spp)
def sculptopen(fn, lo, hi, h, col, kind):
    lo = V(*lo); hi = V(*hi); n = np.ceil((hi-lo)/h).astype(int)+1; g = np.stack(np.meshgrid(*[lo[i]+np.arange(n[i])*h for i in range(3)], indexing='ij'), -1).reshape(-1, 3).astype(F); d = np.concatenate([fn(q) for q in np.array_split(g, max(1, len(g)//400000))]).reshape(n); v, f, _, _ = measure.marching_cubes(d, 0.0); v = (v*h+lo).astype(F); return obj(v, f[:, ::-1], col(v), kind)
if __name__ == '__main__':
    for a in sys.argv[3:]:
        m, k = a.split(':'); t = time.time()
        try: p = f'{sys.argv[1]}/{m}_{k}.png'; q = float(sys.argv[2]); (os.path.exists(p) and q == 1) or (bg(k, p, 1.6*q, 20) if m == 'bg' else strip(k, p, 2.2*q, 24, int(m[2:] or 0))); print('OK', a, round(time.time()-t, 1), flush=True)
        except Exception:
            import traceback; print('BAD', a, traceback.format_exc()[-700:], flush=True)
