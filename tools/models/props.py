# 場邊道具、障礙石、介面圖示、投射物。用法：props.py 輸出夾 倍率 名稱...
import sys, time
from board import *
def wood(c): a = H(c); return lambda p: mixc(a*.6, a*1.25, .5+.5*np.sin(p[:, 0]*7+5*fbm(p*V(1, 1, .2), 1.1)))*(1+.15*fbm(p, 4))[:, None]
def sb(c, h, col, kind='clay', r=.06, m=None, res=None, par=None, warp=0.0):
    q = float(np.linalg.norm(h))+.15; c_ = V(*c); e = np.abs(m)@V(*h) if m is not None else V(*h); return sculpt(lambda p: box(p, c, h, r, m)-(warp*fbm(p, 2) if warp else 0), c_-e-.15, c_+e+.15, res or max(.035, q/55), col, kind, par)
def lit(loc, e, col, r=.3): l = bpy.data.lights.new('p', 'POINT'); l.energy = e; l.color = col; l.shadow_soft_size = r; o = bpy.data.objects.new('p', l); bpy.context.scene.collection.objects.link(o); o.location = loc
def lathe(pts, col, kind='clay', n=40, z=0.0, at_=(0, 0)):
    from scipy.interpolate import interp1d
    P = np.array(pts, F); t = np.linspace(0, 1, len(P)); f = interp1d(t, P, axis=0)
    def g(u, v): q = f(u).astype(F); return q[:, 0]*np.cos(v*TAU)+at_[0], q[:, 0]*np.sin(v*TAU)+at_[1], q[:, 1]+z
    return surf(g, 60, n+1, (lambda u, v: np.tile(col, (len(u), 1))*(1+.3*nz(np.stack([u*9, np.cos(v*TAU)*3, np.sin(v*TAU)*3], 1)))[:, None]) if not callable(col) else col, kind, None, 0)
def canopy(C, R, cols, n, L, W, kind='leaf', seed=3, core=None, lo=-.5):
    """樹冠：一個暗核心加上朝外的葉片；葉片共用幾個網格。"""
    from mathutils import Matrix, Vector
    R3 = np.random.default_rng(seed); C = np.array(C, F); R = np.array(R, F); [ball(c, r*.86, core if core is not None else H(cols[0])*.25, 'clay') for c, r in zip(C, R)]; T_ = [leaf(L, W, H(c)*.65, H(c)*1.15, None, None, kind=kind, curl=.35, cup=.3, nu=10, nv=7, thick=0) for c in cols]
    Vs, Fs, Cs, off = [], [], [], 0; G = []
    for o in T_: me = o.data; v = np.empty(len(me.vertices)*3, F); me.vertices.foreach_get('co', v); f = np.empty(len(me.loops), np.int32); me.loops.foreach_get('vertex_index', f); c = np.empty(len(me.vertices)*4, F); me.color_attributes['Col'].data.foreach_get('color', c); G.append((v.reshape(-1, 3), f.reshape(-1, len(me.loops)//len(me.polygons)), c.reshape(-1, 4)[:, :3]))
    for _ in range(n):
        i = R3.integers(len(C)); d = R3.normal(size=3); d /= np.linalg.norm(d)
        if d[2] < lo: continue
        p = C[i]+d*R[i]*R3.uniform(.82, 1.06)
        if any(np.linalg.norm((p-c)/r) < .8 for j, (c, r) in enumerate(zip(C, R)) if j != i): continue
        v, f, c = G[R3.integers(len(G))]; q = np.array((Vector(-(d*.55+R3.normal(size=3)*.45+V(0, 0, -.45))).to_track_quat('Y', 'Z').to_matrix() @ Matrix.Rotation(R3.uniform(-.8, .8), 3, 'Y')))*R3.uniform(.7, 1.3); Vs.append(v@q.T+p); Fs.append(f+off); Cs.append(c*R3.uniform(.8, 1.2)); off += len(v)
    for o in T_: bpy.data.objects.remove(o)
    obj(np.concatenate(Vs), np.concatenate(Fs), np.concatenate(Cs), kind)
def trunk(h, r, c, bend=.3, br=()):
    def d(p): a = np.arctan2(p[:, 1], p[:, 0]); q = chain(p, [((0, 0, 0), r*1.1), ((bend*.5, 0, h*.5), r*.8), ((bend, 0, h), r*.6)], .2); q = smin(q, cap(p, (0, 0, 0), (0, 0, .7), r*1.7, r*.9)-.12*np.sin(a*5), .5); [q := smin(q, cap(p, a_, b_, r*.5, r*.25), .2) for a_, b_ in br]; return smax(q-.05*fbm(p*V(3, 3, .6), 1.2), -p[:, 2], .05)
    sculpt(d, (-2.6, -1.5, -.05), (2.6, 1.5, h+1.6), .06, lambda p: mixc(H(c)*.55, H(c)*1.4, .5+.6*fbm(p*V(3, 3, .5), 1.2)), 'bark')
def tuftg(x, y, n=26, h=1.0, c=0x5E8E3A, w=.5, seed=1): R = np.random.default_rng(seed); grassobj(np.stack([np.stack([x+R.uniform(-w, w, n)+(R.normal(0, .35, n)*h)*k**1.6, y+R.uniform(-w*.4, w*.4, n)+(R.normal(0, .2, n)*h)*k**1.6, (h*R.uniform(.5, 1.1, n))*(k-.18*k*k)], 1) for k in np.linspace(0, 1, 5)], 1), np.full(n, .05), H(c)*.5, H(c)*1.4, None)
P = {}
def prop(f): P[f.__name__.strip('_')] = f; return f
IRON = H(0x3A4048)
@prop
def lamp():
    lathe([(0, 0), (1.05, 0), (1.05, .3), (.7, .45), (.55, .9), (.3, 1.1), (.22, 2), (.3, 2.1), (.2, 2.25), (.17, 4.9), (.3, 5.0), (.3, 5.2), (.55, 5.45), (.62, 5.6), (0, 5.6)], IRON, 'metal')
    for a in np.arange(6)*TAU/6+.3: tube([(.55*cos(a), .55*sin(a), 5.6), (.85*cos(a), .85*sin(a), 7.2)], .06, IRON, 'metal', None, 8, 1)
    lathe([(1.15, 7.15), (1.15, 7.3), (.8, 7.65), (.35, 7.95), (.16, 8.1), (.2, 8.3), (0, 8.5)], IRON, 'metal'); ball((0, 0, 6.35), (.5, .5, .68), H(0xFFD070), 'glow'); lit((0, -.3, 6.4), 260, (1, .72, .35)); tuftg(-.8, -.6, 20, .9); tuftg(.9, -.5, 16, .8, seed=2)
    place(daisy(0xF6F2EA), [(-1.2, -.7), (1.3, -.5), (.3, -1.1)], 1.3, .2)
@prop
def crate():
    for z0, k, rot, x in ((0, 1.75, .25, -.1), (3.3, 1.25, -.35, .15)):
        m = rz(rot); W_ = wood(0xB07E4C)
        for z in np.linspace(-.66, .66, 3): sb((x, 0, z0+k*.94+z*k), (k, k, k*.3), W_, 'bark', .05, m, .07)
        for sx, sy in ((-1, -1), (1, -1), (-1, 1), (1, 1)): sb(tuple(V(x, 0, z0+k*.94)+m@V(sx*k*.93, sy*k*.93, 0)), (.17, .17, k*.98), wood(0x8A5C34), 'bark', .04, m, .055)
    canopy([(.15, 0, 6.1)], [(1.25, 1.1, .7)], (0x5E9A38, 0x8ABA4A), 130, .8, .28, lo=-.1); [ball((.15+.85*cos(a), -.45+.55*sin(a), 6.25+.25*(a % 1.3)), .36, lambda d: mixc(H(0xC8301E), H(0xF0A030), .5+.5*d[:, 0]), 'fruit') for a in np.arange(7)*.95]; tuftg(-1.9, -1.4, 24, 1); tuftg(1.8, -1.2, 18, .8, seed=4)
@prop
def bush():
    canopy([(-1.5, 0, 1.3), (1.4, .1, 1.5), (0, -.2, 2.3)], [(1.5, 1.2, 1.3), (1.6, 1.2, 1.4), (1.7, 1.3, 1.6)], (0x3E7A2A, 0x5E9A38, 0x7AB048), 900, .75, .3); R = np.random.default_rng(3)
    for i in range(13): a = R.uniform(0, TAU); d = V(cos(a)*.8, -.75, sin(a)*.7); q = [V(-1.5, 0, 1.3), V(1.4, 0, 1.5), V(0, -.2, 2.3)][i % 3]+d*V(1.35, 1.5, 1.3); [leaf(.5, .28, H(0xE85088), H(0xFFD0DC), None, rx(-.2)@rz(0)@ry(j*TAU/6+i)@rx(-1.2), tuple(q), 'petal', .3, .3, 1.1, 0, False, 8, 6, .02) for j in range(6)]; ball(tuple(q+V(0, -.1, 0)), .11, H(0xF0C040), 'petal', None, 10)
@prop
def fountain():
    st = lambda p: H(0xB8B8C4)*(1+.3*fbm(p, 2)+.15*fbm(p, 7))[:, None]; sculpt(lambda p: np.minimum.reduce([smax(cyl(p, (0, 0, .75), 3.3, .75, .15), -cyl(p, (0, 0, 1.5), 2.85, .6, .1), .1), cyl(p, (0, 0, 2.2), .42, 2, .1)+.1*np.sin(p[:, 2]*3), smax(ell(p, (0, 0, 3.55), (1.85, 1.85, .75)), -ell(p, (0, 0, 3.95), (1.65, 1.65, .7)), .08), ell(p, (0, 0, 4.9), (.42, .42, .6))])-.03*fbm(p, 2), (-3.5, -3.5, -.05), (3.5, 3.5, 5.6), .075, st, 'clay')
    for r, z in ((2.9, 1.2), (1.62, 3.85)): ball((0, 0, z), (r, r, .05), H(0x3E9AC8), 'gloss')
    for a in np.arange(14)*TAU/14: tube([(0, 0, 5.4), (.9*cos(a), .9*sin(a), 5.6), (1.35*cos(a), 1.35*sin(a), 3.9)], [.06, .06, .035], H(0xBFE8FF), 'gloss', None, 6); tube([(1.8*cos(a), 1.8*sin(a), 3.75), (2.2*cos(a), 2.2*sin(a), 3.0), (2.35*cos(a), 2.35*sin(a), 1.25)], .05, H(0xBFE8FF), 'gloss', None, 6)
@prop
def stall():
    sb((0, 0, 1.4), (2.9, 1.2, 1.3), wood(0x8A5A3A), 'bark', .06, None, .08); sb((0, -.1, 2.85), (3.1, 1.45, .14), wood(0xC09060), 'bark', .05, None, .07); [tube([(x, y, 0), (x, y, 6)], .13, H(0x7A4E30), 'bark') for x in (-2.8, 2.8) for y in (-1, 1)]
    def g(u, v): x = (u-.5)*6.9; return x, -1.9+v*3.2, 5.5+1.5*np.sin(v*pi*.62)**.8-.12*np.abs(np.sin(u*7*pi))*(v < .12)
    surf(g, 99, 30, lambda u, v: mixc(H(0xD04058), H(0xF8EEE0), (np.floor(u*7) % 2)), 'cloth', None, .09); R = np.random.default_rng(5)
    for i in range(5): x = -2.4+i*1.2; sb((x, -.4, 3.2), (.5, .7, .24), wood(0xA87848), 'bark', .05, None, .06); c = [0xE04030, 0xF0A020, 0xA060D0, 0xF090B0, 0xF0E060][i]; [ball((x+R.uniform(-.33, .33), -.45+R.uniform(-.5, .4), 3.6+R.uniform(0, .25)), .24, H(c), 'fruit', None, 16) for _ in range(9)]
    ball((0, -1.2, 5.0), (.32, .32, .42), H(0xFFD070), 'glow'); lit((0, -1.6, 4.9), 120, (1, .75, .4))
def tree_(cols, c=0x6A4A30, kind='leaf', L=.8, W=.3, n=1500, h=3.2): trunk(h, .5, c, .2, [((.1, 0, h*.7), (1.6, 0, h+1)), ((.1, 0, h*.75), (-1.5, .1, h+1.1))]); canopy([(-1.7, 0, h+1.5), (1.8, .1, h+1.6), (0, -.2, h+2.9), (.2, .1, h+1.2)], [(1.7, 1.4, 1.35), (1.7, 1.4, 1.35), (2, 1.6, 1.6), (1.8, 1.5, 1.2)], cols, n, L, W, kind); tuftg(-.9, -.6, 22, .9, seed=6)
@prop
def maple(): tree_((0xC83A1E, 0xE0701E, 0xE8A030), L=.85, W=.42); place(fallen(0xE0701E, L=.7, W=.34), [(-1.6, -1), (1.3, -1.2), (.4, -1.5), (2, -.5)], 1.2, .3)
@prop
def sakura(): tree_((0xF4A8C4, 0xFBD0DE, 0xFFE8EE), 0x5A3E38, 'petal', .55, .32, 2600); place(fallen(0xFBD0DE, 'petal', .5, .3), [(-1.6, -1), (1.3, -1.2), (.4, -1.5), (2, -.5), (-.7, -1.3)], 1.2, .3)
@prop
def pine():
    trunk(1.6, .45, 0x5A3E2A, 0); R = np.random.default_rng(2)
    for k in range(7):
        z = 1.5+k*1.0; r = 2.7-.36*k; n = 30-k*3
        for i in range(n): a = i*TAU/n+k*.4+R.normal(0, .06); l = r*R.uniform(.85, 1.1); leaf(l, .34-.02*k, H(0x1C4A2A), H(0x3E7A44), None, rz(a)@rx(.42), (0, 0, z+.75), 'leaf', -.15, -.5, 1.1, 0, False, 10, 7, .03); leaf(l*.86, .22, H(0xD8E6F4), H(0xFFFFFF), None, rz(a)@rx(.42), (0, 0, z+.87), 'clay', -.15, -.6, 1.1, 0, False, 10, 7, .1)
    leaf(1.2, .2, H(0xE8F0FA), H(0xFFFFFF), None, rx(-1.5), (0, 0, 8.1), 'clay', .1, .3, 1.1, 0, False, 10, 7, .1); ball((0, 0, .05), (1.9, 1.3, .28), H(0xF0F6FF), 'clay')
@prop
def tulip():
    for i, (x, y, h, c) in enumerate([(-1.9, .2, 3.6, 0xF0C030), (-.8, -.4, 4.3, 0xE84860), (.5, .2, 5.0, 0xF08AB0), (1.6, -.3, 3.9, 0xE84860), (2.5, .3, 3.2, 0xB070D8), (-2.8, .1, 2.6, 0xF08AB0)]):
        tube([(x, y, 0), (x+.1, y, h*.5), (x+.05, y, h)], .09, H(0x5A9A3A), 'leaf', None, 8, 4); [leaf(1.35, .52, H(c)*.75, np.minimum(H(c)*1.3, 1), None, rz(k*TAU/6+i)@rx(-1.15-.12*(k % 2)), (x+.05, y, h-.05), 'petal', .42, .7, 1.1, 0, False, 20, 13, .03) for k in range(6)]; [leaf(h*.78, .34, H(0x3A7A30), H(0x7AB050), None, rz(s*1.1+i*.3)@rx(-1.15), (x, y, .05), 'leaf', -.25, .5) for s in (-1, 1)]
@prop
def stalk():
    for i, (x, y, h, t) in enumerate([(-1.7, .3, 8.2, -.25), (-.5, -.3, 9, .1), (.8, .2, 8.4, .2), (1.9, -.1, 7, .45)]):
        n = int(h/1.25)
        for k in range(n): z = k*1.25; f = lambda z: (x+t*z*.12, y, z); lathe([(.27, 0), (.33, .07), (.27, .16), (.255, .65), (.27, 1.12), (.33, 1.2), (.27, 1.25)], H([0x8AB048, 0x7AA040][k % 2])*(1-.06*k % .2), 'gloss', 18, z, f(z)[:2])
        for k in range(2, n): [leaf(1.9, .24, H(0x3E7A2A), H(0x8AC050), None, rz(s*1.35+k*.5)@rx(-.15), (x+t*k*.15, y, k*1.25), 'leaf', -.35, .3, 1.3) for s in (-1, 1)]
@prop
def shell():
    ball((0, 0, .1), (3, 1.5, .35), lambda d: H(0xE8CE98)*(1+.2*nz(d, 9))[:, None], 'clay')
    def g(u, v): a = (u-.5)*2.3; r = v*3.5*(1-.05*np.cos(u*26*pi)*v); return r*np.sin(a), -.7+1.0*v-.9*np.sin(v*pi*.6)-.09*np.cos(u*26*pi)*v, .5+r*np.cos(a)
    surf(g, 160, 40, lambda u, v: mixc(mixc(H(0xF0A890), H(0xFCE8DC), .5+.5*np.sin(v*24)), H(0xE08A80), .5*(1-v)), 'gloss', None, .1); m = rx(1.35)@rz(.3); e = empty('s', (-2.1, -1.1, .35)); starf(0xE87A40)(e); e.scale = (1.1,)*3; e.rotation_euler = (.5, 0, .3); ball((1.9, -1.1, .5), .36, H(0xF4ECF4), 'eye'); tuftg(2.4, .2, 16, 1.6, 0x8AA050, .3)
@prop
def shroom():
    for x, y, h, r, c in ((-.3, 0, 4.4, 2.2, 0x5AA8FF), (2, -.3, 2.4, 1.25, 0xB080FF), (-2.2, -.5, 1.9, 1.05, 0x4ADCC0)):
        tube([(x*.9, y, 0), (x*.95, y, h*.5), (x, y, h)], [r*.3, r*.2, r*.19], H(0xE8E0F4), 'petal', None, 20); sculpt(lambda p: smax(ell(p, (x, y, h-.2*r), (r, r, r*.85)), -ell(p, (x, y, h-.75*r), (r*1.05, r*1.05, r*.8)), .08), (x-r-.1, y-r-.1, h-.6*r), (x+r+.1, y+r+.1, h+r), r/26, lambda p: mixc(H(c)*.55, H(c), ss(h-.4*r, h+.5*r, p[:, 2])), 'fruit'); R = np.random.default_rng(int(h*10))
        for _ in range(16): a, t = R.uniform(0, TAU), R.uniform(.15, 1.25); d = V(sin(t)*cos(a), sin(t)*sin(a), cos(t)); ball(tuple(V(x, y, h-.2*r)+d*V(r, r, r*.85)), r*R.uniform(.05, .12), H(0xE8FFFF), 'glow', None, 12)
        lit((x, y-.3, h-.5*r), 30*r, (.5, .8, 1))
    tuftg(0, -.9, 26, .8, 0x4A7A8A, 1.4)
@prop
def lavrow():
    R = np.random.default_rng(1)
    for i in range(34):
        x, y = R.uniform(-2.9, 2.9), R.uniform(-.9, .9); h = R.uniform(3, 4.9)*(1-.06*abs(x)); dx = x*.14+R.normal(0, .15); tube([(x, y, 0), (x+dx*.4, y, h*.5), (x+dx, y, h)], .05, H(0x6A8A50), 'leaf', None, 6, 3)
        for k in range(7): t = k/7; [ball((x+dx*(.72+.3*t)+.16*(1-t*.6)*cos(a+k), y+.16*(1-t*.6)*sin(a+k), h*(.68+.34*t)), (.13, .13, .16), H([0x8A5ACC, 0xA880E8, 0x7448B8][(i+k) % 3]), 'petal', None, 8) for a in (0, 2.1, 4.2)]
    [leaf(R.uniform(1.5, 2.6), .12, H(0x5A7A48), H(0x9AB87A), None, rz(R.uniform(0, TAU))@rx(-R.uniform(.7, 1.3)), (R.uniform(-2.6, 2.6), R.uniform(-.7, .5), 0), 'leaf', -.15, .3) for _ in range(46)]
@prop
def pad():
    for x, y, s, r in ((0, 0, 1.55, .4), (-2.3, -.8, .85, 2), (2.3, -.9, 1, 4)):
        e = empty('p', (x, y, .05)); __import__('board').pad(e); e.scale = (s, s, s); e.rotation_euler = (.12, 0, r)
    [leaf(2.2-.3*k, .55, H(0xE87AA8), H(0xFFEAF2), None, rz(i*TAU/9+k*.35)@rx(-.3-.38*k), (0, 0, .35), 'petal', .6, .5, 1.3, 0, True, 22, 13, .03) for k in range(4) for i in range(9)]; ball((0, 0, 1.0), (.5, .5, .4), H(0xF0C040), 'petal')
@prop
def cactus():
    def body(x, z0, h, r, y=0):
        def d(p): a = np.arctan2(p[:, 1]-y, p[:, 0]-x); return cap(p, (x, y, z0+r), (x, y, z0+h-r), r)+.1*r*np.cos(a*11)
        sculpt(d, (x-r*1.2, y-r*1.2, z0-.1), (x+r*1.2, y+r*1.2, z0+h+.2), .05, lambda p: mixc(H(0x2E6A34), H(0x7ABA5A), .5-.5*np.cos(np.arctan2(p[:, 1]-y, p[:, 0]-x)*11)), 'leaf'); R = np.random.default_rng(1); n = int(h*44); a = R.integers(0, 11, n)*TAU/11+pi/11; z = R.uniform(z0+.3, z0+h-.4, n); q = np.stack([x+r*1.05*np.cos(a), y+r*1.05*np.sin(a), z], 1); dd = np.stack([np.cos(a), np.sin(a), R.normal(.1, .4, n)], 1); hair(np.stack([q, q+dd*.13, q+dd*.27], 1), .018, H(0xF4EAD0), None)
    body(0, 0, 7.6, 1.15); body(-2.3, 2.6, 3.2, .62); body(2.3, 3.4, 3.1, .58)
    for s, z, r in ((-1, 3.1, .5), (1, 3.9, .46)): tube([(s*.7, 0, z), (s*1.6, 0, z-.1), (s*2.3, 0, z+.5)], r, H(0x4E9044), 'leaf')
    for x, z in ((0, 7.6), (2.3, 6.5)): [leaf(.75, .25, H(0xE04080), H(0xFFB0C8), None, rz(i*TAU/8)@rx(-.7), (x, 0, z-.1), 'petal', .3, .4, 1.1, 0, False, 10, 7, .02) for i in range(8)]; ball((x, 0, z+.1), .17, H(0xF8D850), 'petal', None, 10)
    place(pebble(0xB07A4A), [(-1.5, -.9), (1.6, -.8), (.4, -1.4)], 1.1, .1); ball((0, 0, 0), (2.6, 1.3, .25), H(0xD89A58), 'clay')
def puffy(c, r, h=.07, col=None):
    C = np.array(c, F); lo = (C-np.array(r)[:, None]*1.15).min(0); hi = (C+np.array(r)[:, None]*1.15).max(0)
    def d(p):
        q = None
        for a, b in zip(C, r): e = ell(p, a, b); q = e if q is None else np.minimum(q, e)
        return q-.55*(1-np.abs(nz(p, .62))*2)-.22*(1-np.abs(nz(p, 1.5))*2)+.3
    sculpt(d, lo-.4, hi+.4, h, col or (lambda p: mixc(H(0xC8D0F0), H(0xFFFFFF), ss(lo[2], hi[2]*.8, p[:, 2]))), 'cloud')
@prop
def cloud(): puffy([(-2.3, 0, 2.2), (0, 0, 3), (2.2, .1, 2.4), (-.9, -.4, 1.7), (1.2, -.4, 1.7)], [1.4, 1.9, 1.5, 1.3, 1.3])
@prop
def moon():
    e = empty('m', (0, 0, 4.2)); m = ry(-.35); sculpt(lambda p: smax(ln(p*V(1, 1.35, 1))-2.9, 2.35-ln((p-V(1.25, 0, .5))*V(1, .8, 1)), .25)-.05*fbm(p, 1.6)-.02*fbm(p, 5), (-3.1, -2.4, -3.1), (3.1, 2.4, 3.1), .06, lambda p: H(0xF0CC70)*(1+.25*fbm(p, 1.5))[:, None], 'clay', e); tube([(0, .3, 0), (0, .3, 1.5)], [.5, .3], H(0x8078A8), 'clay'); ball((0, 0, .1), (1.6, 1.1, .4), lambda d: H(0x8078A8)*(1+.3*nz(d, 5))[:, None], 'clay')
    s = empty('s', (1.5, -.5, 4.9)); sculpt(lambda p: starsdf(p, .95, .33), (-1.1, -.5, -1.1), (1.1, .5, 1.1), .035, H(0xFFD850), 'gloss', s); lit((1.5, -1.8, 5), 40, (1, .85, .4))
def starsdf(p, R, d, n=5):
    a = np.arctan2(p[:, 0], p[:, 2]); k = np.abs(((a/TAU*n+.5) % 1)-.5)*2; r = np.hypot(p[:, 0], p[:, 2]); e = r-R*(1-.5*k**.85); return smax(e*.8, np.abs(p[:, 1])-d*np.clip(1-r/R*.85, 0, 1)-.05, .12)
@prop
def rock():
    for c, r, s in (((-1.2, .2, 1.1), (1.9, 1.3, 1.5), 1), ((1.4, .1, .9), (1.7, 1.2, 1.25), 2), ((.2, -.7, .6), (1.3, .9, .85), 3), ((2.7, -.5, .35), (.6, .5, .45), 4)):
        def d(p): q = ell(p, c, r); q = np.maximum.reduce([q]+[((p-V(*c))@v)-t for v, t in zip([V(*u)/np.linalg.norm(u) for u in np.random.default_rng(s).normal(size=(9, 3))], np.random.default_rng(s+9).uniform(.62, .95, 9)*min(r))]); return q-.12*fbm(p, .9, s)-.03*fbm(p, 4, s)
        sculpt(d, V(*c)-V(*r)-.3, V(*c)+V(*r)+.3, .05, lambda p: mixc(H(0x9A96A4)*(1+.35*fbm(p, 1.3, s)+.2*fbm(p, 6))[:, None], H(0x5E8A36), ss(c[2]+r[2]*.25, c[2]+r[2]*.8, p[:, 2]+.5*fbm(p, 1.5)-.1)*.9), 'clay')
    tuftg(-2.6, -.8, 26, 1.1); tuftg(2, -1.1, 22, .9, seed=3); place(daisy(0xF6F2EA), [(.9, -1.3), (-1.6, -1.2)], 1.5, .15)
# ---------- 圖示：置中在 z=4.7，寬約 3.4 ----------
Z = 4.7
@prop
def i_dew(): e = empty('d', (0, 0, Z-.35)); sculpt(lambda p: smin(ln(p)-1.15, cap(p, (0, 0, .5), (0, 0, 1.85), .8, .03), .35), (-1.3, -1.3, -1.3), (1.3, 1.3, 2.1), .045, lambda p: mixc(H(0x2E86E0), H(0xB0E4FF), ss(1, -1, p[:, 2])), 'eye', e); ball((-.45, -1.0, .35), (.18, .09, .3), H(0xFFFFFF), 'glow', e)
@prop
def i_fruit(): e = empty('d', (0, 0, Z-.2)); sculpt(lambda p: ell(p, (0, 0, 0), (1.4, 1.35, 1.25))+.38*np.exp(-(np.hypot(p[:, 0], p[:, 1])/.42)**2)*(p[:, 2] > 0)+.05*np.cos(np.arctan2(p[:, 1], p[:, 0])*5)*ss(0, -1, p[:, 2]), (-1.5, -1.5, -1.4), (1.5, 1.5, 1.4), .045, lambda p: mixc(H(0xC81E28), H(0xF0B040), np.clip(.35*ss(.2, 1.2, p[:, 2])+.4*fbm(p*V(3, 3, .4), 1), 0, .6)), 'fruit', e); tube([(0, 0, .8), (.1, 0, 1.3), (.3, 0, 1.75)], [.07, .07, .1], H(0x5A3820), 'bark', e); leaf(1.1, .36, H(0x3A7A2A), H(0x8AC84A), e, rz(1.3)@rx(-.4), (.15, 0, 1.3))
@prop
def i_star(): sculpt(lambda p: starsdf(p-V(0, 0, Z), 1.66, .5), (-1.8, -.8, Z-1.8), (1.8, .8, Z+1.8), .04, H(0xFFC21E), 'gloss'); lit((-.8, -3.5, Z+1.5), 90, (1, .95, .8), 1)
@prop
def i_gear(): sculpt(lambda p: smax(smax(np.hypot(p[:, 0], p[:, 2]-Z)-1.32-.28*np.clip(np.cos(np.arctan2(p[:, 0], p[:, 2]-Z)*8)*2.2, -1, 1), np.abs(p[:, 1])-.3, .12), .58-np.hypot(p[:, 0], p[:, 2]-Z), .12), (-1.8, -.5, Z-1.8), (1.8, .5, Z+1.8), .04, H(0xC8B090), 'metal')
@prop
def i_lock(): sb((0, 0, Z-.45), (1.15, .42, .9), H(0xE8B040), 'metal', .22, None, .035); tube([(-.72, 0, Z+.3), (-.72, 0, Z+.95), (0, 0, Z+1.6), (.72, 0, Z+.95), (.72, 0, Z+.3)], .19, H(0xB8BCC8), 'metal'); ball((0, -.42, Z-.3), (.24, .1, .24), H(0x281810), 'clay'); sb((0, -.42, Z-.65), (.09, .09, .3), H(0x281810), 'clay')
@prop
def i_pause(): [sb((x, 0, Z), (.33, .3, 1.15), H(0x6A4028), 'gloss', .2, None, .035) for x in (-.6, .6)]
@prop
def i_back(): sculpt(lambda p: np.minimum(cap(p, (-.6, 0, Z), (.55, 0, Z+1.1), .32), cap(p, (-.6, 0, Z), (.55, 0, Z-1.1), .32)), (-1.1, -.5, Z-1.6), (1, .5, Z+1.6), .04, H(0x6A4028), 'gloss')
def petals(n, L, W, c1, c2, z=Z, k=1, tilt=-.2, loc=(0, 0), par=None): [leaf(L*(1-.25*j), W*(1-.15*j), H(c1), H(c2), par, rx(pi/2)@rz(i*TAU/n+j*.5)@rx(tilt-.35*j), (loc[0], -.1*j-(.75 if L < 1 else 0), z+loc[1]), 'petal', .25, .35, 1.05, 0, True, 22, 13, .03) for j in range(k) for i in range(n)]
@prop
def i_flsweet(): petals(5, 1.65, .72, 0xE0508A, 0xFFB8D0); ball((0, -.25, Z), (.42, .25, .42), H(0xF0B028), 'petal')
@prop
def i_flcold(): m = rx(pi/2); serr(2.3, .8, H(0x2E9A7A), H(0xA0F0D0), None, m@rz(pi-.55), (-.1, 0, Z-1.3), 8); serr(2.1, .7, H(0x2A90B0), H(0xA0E8F8), None, m@rz(pi+.6), (.1, -.15, Z-1.3), 8); [drop((x, -.5, z), .15, None) for x, z in ((.7, Z), (-.6, Z+.2))]
@prop
def i_flsalty(): [leaf(l, .33, H(0x6A9A28), H(0xC8E060), None, rx(pi/2)@rz(pi+a), (a*.3, -.1*abs(a), Z-1.5), 'leaf', .12, .4, 1.2) for a, l in ((-.75, 2.1), (.75, 2.1), (-.38, 2.7), (.38, 2.7), (0, 3.1))]
@prop
def i_flsour(): m = ry(.6); sculpt(lambda p: smin(ell(p, (0, 0, Z), (1.5, 1.08, 1.08), m), ell(p, tuple(V(0, 0, Z)+m@V(1.45, 0, 0)), .28), .4), (-1.9, -1.3, Z-1.9), (1.9, 1.3, Z+1.9), .045, H(0xF4CC1C), 'peel'); leaf(1.1, .36, H(0x3A7A2A), H(0x8AC84A), None, rx(pi/2)@rz(pi-.9), (-1.1, -.2, Z+.75))
# 投射物
@prop
def s_pomeg(): sculpt(lambda p: ln((p-V(0, 0, Z))*V(1, 1, .92))-1-.06*fbm(p, 1.4), (-1.2, -1.2, Z-1.3), (1.2, 1.2, Z+1.3), .04, H(0xE01840), 'eye'); ball((0, 0, Z), .5, H(0xFF8090), 'glow')
@prop
def s_lavender(): puffy([(0, 0, Z), (.5, 0, Z+.1), (-.5, 0, Z)], [.95, .7, .7], .05, lambda p: mixc(H(0x9A78E0), H(0xE0D0FF), ss(Z-1, Z+1, p[:, 2]))); [ball((.8*cos(a), -.9, Z+.7*sin(a)), .15, H(0x8A5ACC), 'petal', None, 10) for a in (.4, 1.9, 3.3, 4.9)]
@prop
def s_clover(): [(leaf(1.5, .75, H(0x3E8A34), H(0x90D860), None, rx(pi/2)@rz(i*TAU/4+.78)@rx(-.15), (0, 0, Z), 'leaf', .2, .3, .75, 0, True)) for i in range(4)]
@prop
def s_euca(): leaf(3.1, .72, H(0x5AA898), H(0xC8F0E0), None, rx(pi/2)@rz(pi/2+.1)@ry(.5), (-1.5, 0, Z), 'leaf', .25, .35, 1.1)
@prop
def s_bamboo(): leaf(3.3, .42, H(0x4E8A28), H(0xB8E060), None, rx(pi/2)@rz(pi/2)@ry(.6), (-1.6, 0, Z), 'leaf', .08, .5, 1.1)
@prop
def s_lily(): [leaf(1.9, .5, H(0xE8E0C0), H(0xFFFFFF), None, rz(-pi/2)@rx(.15)@rx(pi/2)@rz(0)@rx(-1.05) if 0 else ry(pi/2)@rz(i*TAU/6)@rx(-.95), (-1.0, 0, Z), 'petal', -.35, .5, 1.15, 0, True, 22, 13, .03) for i in range(6)]; [tube([(-.8, 0, Z), (.3, .25*cos(a), Z+.25*sin(a))], .04, H(0xE8B030), 'petal', None, 6, 1) for a in np.arange(5)*TAU/5]
@prop
def s_mint(): serr(2.8, .85, H(0x1E8A6A), H(0x90F0C8), None, rx(pi/2)@rz(pi/2)@ry(.35), (-1.4, 0, Z), 9)
@prop
def s_foxtail(): sculpt(lambda p: ell(p, (0, 0, Z), (1.5, .85, .85))-.05*np.sin(p[:, 0]*5), (-1.7, -1, Z-1), (1.7, 1, Z+1), .045, lambda p: mixc(H(0xC88820), H(0xFFE890), .5+.5*np.sin(p[:, 0]*5)), 'fruit'); R = np.random.default_rng(1); d = R.normal(size=(150, 3)); d /= np.linalg.norm(d, axis=1)[:, None]; q = d*V(1.5, .85, .85)+V(0, 0, Z); hair(np.stack([q, q+(d+V(-.7, 0, 0))*.25, q+(d+V(-1.1, 0, 0))*.5], 1), .025, H(0xFFF0B0), None)
@prop
def s_bouquet(): canopy([(0, 0, Z)], [(.95, .95, .95)], (0x3E8A34, 0x70B048), 60, .7, .25, lo=-2); [(petals(5, .85, .42, c, c2, Z, 1, -.3, (.95*cos(a), .95*sin(a))), ball((.95*cos(a), -.8, Z+.95*sin(a)), .15, H(0xFFF0A0), 'petal', None, 10)) for a, c, c2 in [(k*TAU/6, *[(0x6A60D0, 0xB8B0FF), (0xD85090, 0xFFC0DC), (0x4A80E0, 0xB0D8FF)][k % 3]) for k in range(6)]]; petals(5, .95, .46, 0xF0E0F0, 0xFFFFFF, Z, 1, -.3); ball((0, -1.0, Z), .17, H(0xF0C040), 'petal', None, 10)
@prop
def s_pomelo(): sculpt(lambda p: ell(p, (0, 0, Z), (1.55, 1.5, 1.5)), (-1.7, -1.7, Z-1.7), (1.7, 1.7, Z+1.7), .05, lambda p: mixc(H(0xB8C030), H(0xF0E060), .5+.5*fbm(p, .8)), 'peel'); ball((.2, -.5, Z+1.4), (.22, .22, .1), H(0x5A7A28), 'bark'); leaf(1, .35, H(0x3A7A2A), H(0x8AC84A), None, rz(.9)@rx(-.3), (.2, -.5, Z+1.4))
if __name__ == '__main__':
    for k in sys.argv[3:]:
        t = time.time(); small = k[:2] in ('i_', 's_'); q = float(sys.argv[2])
        try: reset(); bpy.context.scene.render.threads = 1; ((setattr(bpy.context.scene.camera.data, 'ortho_scale', 4.4), setattr(bpy.context.scene.view_settings, 'exposure', .25)) if small else None); P[k](); render(f'{sys.argv[1]}/{k}.png', int((200 if small else 480)*q), 24); print('OK', k, round(time.time()-t, 1), flush=True)
        except Exception:
            import traceback; print('BAD', k, traceback.format_exc()[-500:], flush=True)
