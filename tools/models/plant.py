from kit import *
BRN = 0x5A3A22
def ysurf(base, x, z, y0=-4.0):
    y = np.linspace(y0, 1.5, 560, dtype=F); d = base(np.stack([y*0+x, y, y*0+z], 1)); i = np.argmax(d < 0); return float(y[i])
def face(R, par, base, lo, hi, h, col, kind, o):
    """在任意形狀的正面雕出五官。R 收集眼皮與兩種嘴。"""
    g = o.get('gap', .52); z = o['z']; r = o.get('r', .4); x0 = o.get('x', 0.0); mz = z-o.get('md', .95); mw = o.get('mw', .42); ye = ysurf(base, x0+g, z); ym = ysurf(base, x0, mz); c = o.get('lipc', None); E = [V(x0+s*g, ye+r*.62, z) for s in (-1, 1)]; col0 = col if callable(col) else (lambda p: np.tile(col, (len(p), 1)))
    lipcol = hx(c) if c is not None else None; nose = o.get('nose', .1); yn = ysurf(base, x0, z-.38*o.get('md', .95)); lidk = o.get('lidk', .82)
    def d(p, wide):
        q = p.copy(); q[:, 0] = np.abs(q[:, 0]-x0); b = base(p); near = p[:, 1] < min(ye, ym)+1.6
        b = smin(b, ell(q, (g+.42*r/.4, (ye+ym)/2+.16, z-.62*r/.4-.05), (.27*r/.4, .1, .2*r/.4)), .3)
        for e in E: b = smax(b, -ell(p, e+V(0, -.22*r, 0), (r*1.13, r*1.05, r*1.1)), r*.35)
        for e in E: b = smin(b, smax(ell(p, e+V(0, -.1*r, 0), (r*1.2, r*.95, r*1.2)), -ell(p, e, (r*1.03, r*3, r*1.0)), .06), .1)
        if nose: b = smin(b, ell(p, (x0, yn-.02, z-.38*o.get('md', .95)), (nose*1.15, nose*1.3, nose)), nose*1.3)
        pts = [((x0+u*mw, ym+.05+.25*abs(u)**2*mw*o.get('round', .9), mz+(.3 if not wide else .1)*mw*u*u*o.get('smile', 1)), .085 if abs(u) < .9 else .05) for u in (-1, -.5, 0, .5, 1)]
        b = smin(b, chain(p, [(a, k*1.25) for a, k in pts])-0, .1) if not wide else smin(b, ell(p, (x0, ym+.12, mz-.06), (mw*.86, .2, .36)), .12)
        return smax(b, -(chain(p, [((a[0], a[1]-.1, a[2]), .034) for a, k in pts]) if not wide else ell(p, (x0, ym-.02, mz-.06), (mw*.68, .42, .24))), .03)
    def cc(p, wide):
        k = col0(p); q = p.copy(); q[:, 0] = np.abs(q[:, 0]-x0); k = mixc(k, o.get('blushc', hx(0xE0625E)), o.get('blush', .45)*.75*np.exp(-ln((q-V(g+.45*r/.4, ym, z-.62*r/.4))/V(.34, .6, .26))**2)); lc = lipcol if lipcol is not None else mixc(k, hx(0x8A3038), .5)
        m = ell(p, (x0, ym, mz-(.06 if wide else -.02)), (mw*(.95 if wide else 1.05), .4, .4 if wide else .17)); k = mixc(k, lc, (1-ss(-.06, .07, m))*(.75 if wide else .5)); 
        for e in E: k = mixc(k, k*V(.5, .42, .45), .5*np.exp(-(np.maximum(0, ln(p-e)-r)/.13)**2))
        ins = ell(p, (x0, ym, mz-.06), (mw*.68, .42, .24)) if wide else chain(p, [((x0-mw, ym, mz+.3*mw), .03), ((x0, ym, mz), .045), ((x0+mw, ym, mz+.3*mw), .03)]); return mixc(k, hx(0x3A0C14), (1-ss(0, .05, ins))*(1 if wide else .8))
    for w in (0, 1): e = R['m%d' % w] = empty('m', par=par); sculpt(lambda p: d(p, w), lo, hi, h, lambda p: cc(p, w), kind, e)
    ball((x0, ym+.22, mz-.2), (mw*.45, .22, .1), hx(0xC4505C), 'fruit', R['m1']); ball((x0, ym+.5, mz-.06), (mw*.95, .1, .42), hx(0x3A0C14), 'satin', R['m1'])
    for s, e in zip((-1, 1), E):
        eye(e, r, hx(o.get('iris', 0x5A7A2A)), par, V(.0, -1, -.06), 0, .5, .78); lc = lambda p: col0(p)*lidk; op = o.get('op', 27); R['lids'].append((lid(e, r, lc, par, kind, op=op, roll=s*o.get('tilt', 4)), op, s)); lid(e, r, lc, par, kind, up=False, op=38, k=1.06)
        if o.get('lash'):
            for i in range(7): a = (i-3)*.24+s*.25; q = R['lids'][-1][0]; b0 = V(sin(a)*r*1.1, -cos(a)*r*1.1, .02); dd = V(sin(a)*.9+s*.2, -cos(a)*.55, .6); hair([[b0, b0+dd*.11, b0+dd*.19+V(0, 0, .05)]], .02, hx(0x1A1014), q, tip=.1)
    R['E'] = E; R['ym'] = ym; R['ye'] = ye; R['mz'] = mz; return R
def rig(yaw=22): R = {'lids': [], 'yaw': yaw}; R['root'] = empty('root'); R['body'] = empty('body', (0, 0, .4), R['root']); R['b'] = empty('b', (0, 0, -.4), R['body']); return R
def specs(R, par, r=.5, col=0xB8862E, g=.52):
    for e in R['E']: m = rx(pi/2); sculpt(lambda p: tor(p, (e[0], R['ye']-r*.5-.12, e[2]), r, .05, m), (e[0]-.7, e[1]-1.2, e[2]-.7), (e[0]+.7, e[1]+.4, e[2]+.7), .025, hx(col), 'metal', par)
    a, b = R['E']; y = R['ye']-r*.5-.12; tube([(a[0]+r, y, a[2]+.05), ((a[0]+b[0])/2, y-.06, a[2]+.14), (b[0]-r, y, b[2]+.05)], .045, hx(col), 'metal', par)
def pot(par, r=1.5, h=1.5, c=0xA85A38, z=0.0, soil=True):
    b = hx(c)
    def d(p): t = np.clip((p[:, 2]-z)/h, 0, 1); q = np.hypot(p[:, 0], p[:, 1]); s = smax(q-(r*(.68+.26*t)), np.abs(p[:, 2]-z-h/2)-h/2, .08); rim = np.hypot(np.maximum(np.abs(q-r*.9)-.13, 0), np.maximum(np.abs(p[:, 2]-z-h+.1)-.2, 0))-.06; return smax(np.minimum(s, rim), -smax(q-r*.84, (z+h-.22)-p[:, 2], .03), .05)-.015*fbm(p, 2)
    sculpt(d, (-r*1.2, -r*1.2, z-.1), (r*1.2, r*1.2, z+h+.3), .05, lambda p: mixc(mixc(b, b*1.5, ss(0, .8, fbm(p, 1.2))), hx(0xD8CFC0), ss(.25, .7, fbm(p, 1.9, 5))*.5)*(1-.35*ss(z+.5, z, p[:, 2]))[:, None], 'clay', par)
    if soil: sculpt(lambda p: ell(p, (0, 0, z+h-.28), (r*.86, r*.86, .2))-.08*fbm(p, 3), (-r, -r, z+h-.6), (r, r, z+h+.2), .05, lambda p: mixc(hx(0x2E1D12), hx(0x5A3D26), fbm(p, 4)), 'bark', par)
G1, G2 = hx(0x2C6420), hx(0x6FA834)
def baseleaves(R, L=3.1, W=1.0, n=2, c1=G1, c2=G2, z=.35, curl=.55, back=True, **k):
    R['leaves'] = []
    for s in (-1, 1):
        e = empty('lf', (s*.3, -.1, z), R['root']); leaf(L, W, c1, c2, e, rx(.45)@rz(s*1.22)@rx(-.95), kind='leaf', curl=-curl*.8, cup=.3, **k); R['leaves'].append((e, s))
    if back:
        for s in (-1, 1): leaf(L*.8, W*.8, c1, c2*.8, R['root'], rx(.3)@rz(s*1.95)@rx(-1.1), (s*.2, .3, z), curl=-curl*.5, **k)
def drop(p, r, par): sculpt(lambda q: np.minimum(ell(q, p, r), 9), V(*p)-r*1.2, V(*p)+r*1.2, r*.12, hx(0xCFE8FF), 'glass', par)
def sparkle(R, lv): pass
def serr(L, W, c1, c2, par, m, loc, teeth=9, curl=.3, cup=.2, kind='leaf', **k):
    """鋸齒葉。"""
    g = leafshape(L, W, curl, cup, 1.25)
    def fn(u, v):
        x, y, z = g(u, v); s = v*2-1; a = np.abs(s); t = (u*teeth) % 1; x = x*(1+.16*(t-.4)*ss(.55, 1, a)); z = z-.06*W*np.exp(-(a*9)**2)+.05*W*np.sin((u*teeth-a*1.5)*TAU)*np.sin(pi*u)*(1-a*.5); q = np.stack([x, y, z], 1)@m.T+V(*loc); return q[:, 0], q[:, 1], q[:, 2]
    def col(u, v): a = np.abs(v*2-1); c = mixc(c1, c2, .25+.75*u); c = mixc(c, c2*1.5, .6*np.exp(-(a*12)**2)+.3*(np.sin((u*teeth-a*1.5)*TAU-1.2) > .8)); return c*(1+.2*nz(np.stack([u*6, v*6, u*0+L], 1)))[:, None]
    return surf(fn, 60, 25, col, kind, par, .035)
# ---------- 18 種植物 ----------
def lily(R, lv):
    b = R['b']; W = hx(0xF7F4EA); baseleaves(R, 3.5, 1.15, c1=hx(0x215A1E), c2=hx(0x5E9E36), tip=1.9); tube([(.9, 1.0, 0), (1.9, .9, 2.6), (2.0, .7, 5.2), (1.1, .3, 6.95), (.1, .0, 6.75), (0, 0, 6.1)], [.24, .22, .19, .16, .13, .13], lambda p: mixc(G1, G2, p[:, 2]/7), 'leaf', b)
    def base(p):
        a = np.arctan2(p[:, 0], -p[:, 1]); q = np.hypot(p[:, 0], p[:, 1]); t = np.clip((6.15-p[:, 2])/4.3, 0, 1); lobe = np.cos(a*6); r = 1.95*np.sqrt(np.clip(1-(1-np.clip(t*1.9, 0, 1))**2, 0, 1))*(1-.06*np.sin(t*pi*1.2))+.62*ss(.72, 1, t)**1.5*(1+.28*lobe)+.05*np.cos(a*6)*t; d = (q-r)*.8; d = smax(d, 1.62+.3*(1-lobe)*.5-p[:, 2], .12); d = smax(d, -np.maximum(q-r+.22, p[:, 2]-3.0), .06); return smax(d, p[:, 2]-6.16, .15)
    def c(p): a = np.arctan2(p[:, 0], -p[:, 1]); k = mixc(W, hx(0xC9DDA0), ss(5.0, 6.2, p[:, 2])*.8); k = mixc(k, hx(0xDDE6C0), .5*np.exp(-((np.abs(np.sin(a*3)))/.12)**2)*ss(2, 5, p[:, 2])); return mixc(k, hx(0xCFE0A4), .5*ss(2.1, 1.6, p[:, 2]))
    face(R, b, base, (-3, -3, 1.3), (3, 3, 6.4), .055, c, 'petal', dict(z=4.05, gap=.72, r=.46, md=1.0, mw=.45, iris=0x4E8A34, lash=1, lidk=.9, blush=.55))
    for i in range(3 if lv < 3 else 6): a = i*TAU/(3 if lv < 3 else 6)+.4; tube([(cos(a)*.3, sin(a)*.3, 3), (cos(a)*.5, sin(a)*.5, 1.35)], [.06, .05], hx(0xD8C860), 'petal', b); ball((cos(a)*.5, sin(a)*.5, 1.25), (.13, .13, .2), hx(0xE8A820), 'petal', b)
    for i in range([0, 0, 2, 4][lv]): # 小鈴鐺
        s = [(-2.5, .7, 5.6), (-3.0, .5, 4.1), (3.1, .6, 5.9), (3.3, .5, 4.4)][i]; tube([(s[0]*.45, 1.0, 1.0 if s[0] < 0 else 4), (s[0]*.85, .9, s[2]+.6), (s[0], s[1], s[2]+.65), (s[0], s[1], s[2]+.3)], .06, G2, 'leaf', b)
        def sm(p, s=s): q = p-V(*s); a = np.arctan2(q[:, 1], q[:, 0]); r = np.hypot(q[:, 0], q[:, 1]); t = np.clip((.4-q[:, 2])/.95, 0, 1); rr = .5*np.sqrt(np.clip(1-(1-np.clip(t*1.8, 0, 1))**2, 0, 1))+.16*ss(.7, 1, t)*(1+.4*np.cos(a*6)); return smax(smax(r-rr, -(r-rr+.09), .03), np.maximum(q[:, 2]-.4, -.55-q[:, 2]), .04)
        sculpt(sm, V(*s)-.9, V(*s)+.9, .04, hx(0xF7F2E4) if lv < 3 or i % 2 else hx(0xF6C6D2), 'petal', b)
def rosette(par, n, L, W, c1, c2, tilt, z, r0=.2, curl=.3, cup=.4, ph=0.0, kind='petal', tip=1.5, c3=None, **k):
    for i in range(n): a = TAU*(i+ph)/n; leaf(L*RNG.uniform(.95, 1.05), W, c1, c2, par, rz(a)@rx(-tilt+RNG.normal(0, .04)), (sin(a)*r0, -cos(a)*r0, z), kind, curl, cup, tip, 0, True, 22, 11, .04, c3, **k)
def lotus(R, lv):
    b = R['b']; P1, P2 = hx(0xF9DDE2), hx(0xDE5E8E); rosette(R['root'], 6, 2.6, .9, hx(0x2A5A24), hx(0x4F8A3A), .2, .2, .4, .3); rosette(b, 10, 2.5, .8, P1, P2, .0, .4, 1.0, .5, .6, c3=hx(0xC83A72)); rosette(b, 9, 2.1, .75, P1, P2, .4, .5, .9, .35, .6, .5, c3=hx(0xC83A72))
    base = lambda p: smin(ell(p, (0, 0, 3.15), (1.6, 1.5, 1.75)), ell(p, (0, 0, 1.5), (1.0, .95, 1.0)), .6); face(R, b, base, (-2.3, -2.7, .4), (2.3, 2.3, 5.1), .055, lambda p: mixc(mixc(hx(0xF6DCC4), hx(0xF2B9B6), ss(2.8, 1.2, p[:, 2])), hx(0xE8C0A8), ss(.1, .6, fbm(p, 1.2))*.4), 'petal', dict(z=3.5, gap=.66, r=.4, md=.98, mw=.42, iris=0x7A4A28, op=24, blush=.5, nose=.17)); specs(R, b, .52)
    sculpt(lambda p: smin(ell(p, (0, .15, 5.15), (.95, .95, .6)), ell(p, (0, .3, 5.0), (1.55, 1.4, .5)), .3)-.05*np.sin(p[:, 0]*9)*.6, (-1.8, -1.5, 4.3), (1.8, 2, 6), .06, hx(0xE4E0D8), 'cloth', b); q, n = onball(2600, (0, .25, 4.7), (1.75, 1.66, 1.0), -.15, 1); k = q[:, 1] > -1.25-.0*q[:, 2]; fur(q[k], n[k], .42, .022, hx(0xDCD8D0), b, .5, .25, 6)
    def pad(u, v): r = u*2.75*(1+.05*np.sin(v*TAU*7)); a = v*(TAU-.35)+.17+pi/2; return r*np.cos(a), .1+r*np.sin(a)*.95, 6.05-.55*u**2+.16*np.sin(a*5)*u**2+.0*u
    tube([(0, .9, .6), (.3, 1.7, 3), (.1, 1.1, 5.4), (0, .1, 6.05)], [.2, .18, .15, .12], G2, 'leaf', b); surf(pad, 30, 120, lambda u, v: mixc(mixc(hx(0x3A7A2C), hx(0x77A944), u*.7), hx(0xB6CC78), .6*(np.abs(np.sin(v*TAU*7)) < .06)+.0*u)*(1+.15*nz(np.stack([u*5*np.cos(v*TAU), u*5*np.sin(v*TAU), u*0], 1)))[:, None], 'leaf', b, .05)
    for p, r in [((-.8, -.9, 6.1), .3), ((.9, -.5, 6.15), .22), ((.15, -1.5, 5.95), .18), ((1.5, -1.3, 5.75), .25), ((-1.7, -.6, 5.9), .17)][:2+lv]: ball(p, (r, r, r*.72), hx(0xDDF0FF), 'glass', b)
    if lv > 1: e = empty('fl', (1.5, -.2, 6.05), b); rosette(e, 7, .85, .3, P1, P2, .8, 0, .05, .3, .5); ball((0, 0, .25), .2, hx(0xE9B63A), 'petal', e)
    if lv > 2: e = empty('fl', (-1.1, .3, 6.1), b); rosette(e, 9, 1.1, .36, hx(0xFFF6DA), hx(0xF0C04A), .85, 0, .05, .3, .5); ball((0, 0, .3), .24, hx(0xD98A1E), 'petal', e)
def brush(R, b, c, L=.45, tilt=.5, th=.03, dz=.62, n=150):
    for s, e in zip((-1, 1), R['E']):
        u = RNG.uniform(-1, 1, n); root = np.stack([e[0]+u*.42, e[1]*0+R['ye']-.05+.18*u*u, e[2]+dz+s*u*tilt*.3+RNG.normal(0, .04, n)], 1); d = np.stack([s*.7+0*u, -.6+0*u, .25+0*u], 1); fur(root, d, L, th, hx(c), b, .2, .3, 6)
def taro(R, lv):
    b = R['b']; rt = R['root']
    def base(p): w = .05*fbm(p, 1.4); z = p[:, 2]; ring = np.exp(-((z*1.45+.15*np.sin(p[:, 0]*2)) % 1-.5)**2*60)*.07; return smin(ell(p, (0, 0, 2.7), (2.35, 2.15, 2.75)), ell(p, (0, 0, 4.9), (1.25, 1.2, 1.1)), .9)-w-ring-.03*fbm(p, 5)
    def c(p): k = mixc(hx(0x6B4226), hx(0xA9774A), .5+.5*fbm(p, 1.6)); k = mixc(k, hx(0x38210F), ss(.55, 1, np.exp(-((p[:, 2]*1.45+.15*np.sin(p[:, 0]*2)) % 1-.5)**2*60))*.7); return mixc(k, hx(0xC9A684), .5*np.exp(-ln((p-V(0, -2.1, 3.0))/V(1.35, .9, 1.25))**4))
    face(R, b, base, (-2.9, -2.9, -.2), (2.9, 2.7, 6.3), .065, c, 'bark', dict(z=3.55, gap=.74, r=.42, md=1.1, mw=.55, iris=0x6A4522, op=16, tilt=-10, smile=.25, nose=.24, blush=.25, lidk=.7)); brush(R, b, 0x24150C, .5, -.9, .03, .6)
    q, n = onball(420, (0, 0, 2.6), (2.4, 2.2, 2.75)); fur(q, n, .6, .018, hx(0x4A2E1A), b, .8, .5, 7); q, n = onball(260, (0, 0, .5), (1.6, 1.5, .4), -.5, .3); fur(q, n, .4, .03, hx(0x7A5A3C), b, .9, .5, 7)
    for s in (-1, 1): # 芋葉
        tube([(s*.3, .1, 5.6), (s*.8, .2, 6.6), (s*1.5, .3, 7.3)], [.3, .2, .12], lambda p: mixc(hx(0x7A3A50), hx(0x5E8A3A), (p[:, 2]-5.6)/1.5), 'leaf', b); leaf(2.7, 1.35, hx(0x23591F), hx(0x4C8A30), b, rx(.95)@rz(s*1.0)@rx(.1), (s*1.0, .2, 7.45), curl=-.35, cup=.2, tip=2.6)
    if lv > 1:
        for dz in (0, .17): sculpt(lambda p: tor((p-V(0, 0, 1.35+dz))*V(1, 2.33/2.13, 1), (0, 0, 0), 2.28, .1)-.03*np.sin(np.arctan2(p[:, 1], p[:, 0])*60+p[:, 2]*25), (-2.6, -2.5, 1.1+dz), (2.6, 2.5, 1.6+dz), .035, hx(0xC9A468), 'cloth', b)
        sculpt(lambda p: np.minimum(ell(p, (-.35, -2.35, 1.45), (.38, .16, .24)), np.minimum(ell(p, (.35, -2.35, 1.45), (.38, .16, .24)), ell(p, (0, -2.4, 1.45), .2))), (-.9, -2.8, 1), (.9, -2, 1.9), .03, hx(0xC9A468), 'cloth', b)
    if lv > 2:
        sculpt(lambda p: smax(smax(ell(p, (0, 0, 4.75), (1.85, 1.75, 1.75)), -ell(p, (0, 0, 4.6), (1.72, 1.62, 1.72)), .03), 4.75-p[:, 2], .04), (-2.1, -2, 4.5), (2.1, 2, 6.7), .05, lambda p: mixc(hx(0x9AA2AC), hx(0x6A5A4A), ss(.2, .7, fbm(p, 1.6))*.6), 'metal', b); sculpt(lambda p: smax(np.abs(np.hypot(p[:, 0], p[:, 1]*1.05)-1.98)-.2, np.abs(p[:, 2]-4.8)-.05, .05), (-2.4, -2.4, 4.6), (2.4, 2.4, 5.1), .045, hx(0x8A929C), 'metal', b)
def mint(R, lv):
    b = R['b']; pot(R['root'], 1.55, 1.7, 0x4E7F9A); C1, C2 = hx(0x1E6A4A), hx(0x62B98C)
    for s, dz in ((-1, 0), (1, .25)):
        tube([(s*.3, .1, 1.2), (s*.8, .15, 2.1), (s*1.35, .1, 3.0+dz)], [.16, .14, .12], hx(0x4A7A44), 'leaf', b); cx, cz = s*1.5, 4.25+dz; m = ry(s*.28)
        def base(p, cx=cx, cz=cz, m=m):
            q = (p-V(cx, 0, cz))@m; t = (q[:, 2]+1.75)/3.6; x = q[:, 0]; w = 1.42*np.sin(pi*np.clip(t, .02, .98)**.8).clip(0)**.62; tooth = .1*((np.clip(t, 0, 1)*9+.2) % 1-.3); u = np.abs(x)/(w+.05); vein = .05*np.cos((t*8-u*1.6)*TAU)*ss(1.1, .2, u); return (np.sqrt((x/(w+tooth+.02))**2+(q[:, 1]/.72)**2+(np.maximum(np.abs(q[:, 2])-1.55, 0)/.3)**2)-1)*.62-vein*.7+.06*np.exp(-(x/.07)**2)
        def c(p, cx=cx, cz=cz, m=m): q = (p-V(cx, 0, cz))@m; t = (q[:, 2]+1.75)/3.6; u = np.abs(q[:, 0])/1.3; k = mixc(C1, C2, .55+.35*np.cos((t*8-u*1.6)*TAU)); k = mixc(k, hx(0xB8E0B8), .6*np.exp(-(q[:, 0]/.07)**2)); return k*(1+.2*fbm(p, 1.5))[:, None]
        r0 = {'lids': []}; face(r0, b, base, (cx-2, -1.6, cz-2.3), (cx+2, 1.3, cz+2.3), .05, c, 'leaf', dict(x=cx, z=cz+.25, gap=.5, r=.35, md=.85, mw=.34, iris=0x2E8A86, smile=1.4 if s < 0 else .7, blush=.35)); R['lids'] += r0['lids']; [R.setdefault(k+'s', []).append(r0[k]) for k in ('m0', 'm1')]
    for a in (.5, 2.2, 3.9, 5.5): serr(1.7, .6, C1, C2, b, rz(a)@rx(-.3), (sin(a)*.3, -cos(a)*.3, 1.6), 8, .6)
    if lv > 1: serr(2.3, .8, C1, C2, b, rx(-1.35), (0, .5, 4.9), 9, .25); [serr(1.3, .45, C1, C2, b, rz(s*1.2)@rx(-.9), (0, .5, 5), 7, .3) for s in (-1, 1)]
    if lv > 2:
        for x, z in ((-3.1, 6.2), (3.2, 6.4), (0, 7.9)):
            for k in range(3): m = ry(k*pi/3); sculpt(lambda p: np.minimum(box(p, (x, 0, z), (.05, .05, .62), .03, m), np.minimum(box(p, (x, 0, z), (.05, .05, .25), .03, m@ry(.0)), 9)), (x-.7, -.2, z-.7), (x+.7, .2, z+.7), .035, hx(0xBFE6FF), 'gloss', b)
def foxtail(R, lv):
    b = R['b']; G, H = hx(0x6E8C2E), hx(0xC7C25A); tube([(0, .1, 0), (.05, .1, 1), (0, 0, 2)], [.24, .22, .25], G2, 'leaf', b); baseleaves(R, 4.2, .42, c1=hx(0x3A6A20), c2=hx(0x8AB040), curl=.9, tip=1.3)
    base = lambda p: smin(ell(p, (0, 0, 4.1), (1.55, 1.45, 2.45)), ell(p, (0, 0, 5.7), (.8, .8, 1.0)), .6)-.02*fbm(p, 3); face(R, b, base, (-2, -2.3, 1.3), (2, 2, 7.1), .055, lambda p: mixc(mixc(G, H, .5+.5*fbm(p, 1.6)), hx(0xE9E3A4), .7*np.exp(-ln((p-V(0, -1.3, 3.6))/V(1.1, .8, .9))**4)), 'petal', dict(z=4.55, gap=.64, r=.45, md=1.05, mw=.34, iris=0xC98A1E, tilt=10, nose=0, blush=.2))
    y = ysurf(base, 0, 4.1); sculpt(lambda p: smin(ell(p, (-.1, y, 4.12), (.13, .12, .09)), smin(ell(p, (.1, y, 4.12), (.13, .12, .09)), ell(p, (0, y, 4.03), (.07, .1, .1)), .08), .08), (-.4, y-.3, 3.8), (.4, y+.3, 4.4), .025, hx(0x9A4A4A), 'gloss', b)
    q, n = fib(1500, (0, 0, 4.1), (1.6, 1.5, 2.6)); k = ~((q[:, 1] < -.55) & (np.hypot(q[:, 0]/1.28, (q[:, 2]-4.2)/1.35) < 1)); q = q[k]; n = n[k]; n2 = n+V(0, 0, .55); sd = ball((0, 0, 0), (.1, .1, .17), lambda d: mixc(G, H, .5+.5*d[:, 2]), 'petal', b, 10); i = np.arange(0, len(q), 2); scatter(sd, q[i], n2[i], 1.0, True, b)
    fur(q, n2, 1.35, .017, hx(0xB5A83E) if lv < 3 else hx(0xE0B040), b, .3, .12, 6, var=.3); fur(q[::2], n2[::2], 1.0, .02, hx(0x7FA03A), b, .3, .2, 5)
    for s in (-1, 1):
        m = ry(s*.42); sculpt(lambda p: smax(ell((p-V(s*.92, -.1, 6.35))@m, (0, 0, 0), (.5, .28, .95)), -ell((p-V(s*.9, -.36, 6.3))@m, (0, 0, 0), (.3, .2, .68)), .05), (s*.92-1, -.7, 5.2), (s*.92+1, .5, 7.6), .04, lambda p: mixc(G, hx(0xE8B8A0), (p[:, 1] < -.18)*.8), 'petal', b); q, n = onball(420, (s*.95, 0, 6.4), (.45, .25, .85), -.4, 1); fur(q, n+V(s*.2, .3, .8), .45, .014, H, b, .1, .2)
        for i in range(4): x = s*.45; hair([[V(x, -1.5, 3.95-i*.12), V(x+s*.8, -1.9, 4.05-i*.24), V(x+s*1.7, -1.75, 4.0-i*.42)]], .022, hx(0xF2EBCB), b, tip=.2)
    if lv > 1: e = empty('sm', (-2.2, .6, 1.2), b); tube([(.6, 0, -1.2), (.1, 0, 0), (-.2, 0, 1.2)], .1, G2, 'leaf', e); q, n = fib(300, (-.25, 0, 2.1), (.45, .45, 1.1)); fur(q, n+V(0, 0, .5), .6, .016, H, e, .3, .12); ball((-.25, 0, 2.1), (.42, .42, 1.05), G, 'petal', e)
    if lv > 2: [hair([np.linspace(V(0, 0, 0), V(0, 0, 0), 3)], .001, H, b)]
def puff(R, lv):
    b = R['b']; C = V(0, 0, 4.5); tube([(.1, .2, 0), (-.1, .2, 1.3), (0, .1, 3)], [.26, .22, .2], lambda p: mixc(hx(0x8A9A50), hx(0xA87A6A), p[:, 2]/3*.5), 'leaf', b)
    R['leaves'] = []
    for i, a in enumerate((-1.35, 1.35, -2.4, 2.4, -.5, .6)): e = empty('l', (0, 0, .2), R['root']); serr(3.0 if i < 4 else 2.0, .62, G1, G2, e, rz(a)@rx(-.3), (0, 0, 0), 6, .5)
    base = lambda p: ell(p, C, (1.55, 1.5, 1.5)); face(R, b, base, (-2, -2.4, 2.6), (2, 1.9, 6.4), .05, lambda p: mixc(hx(0xF3E6CE), hx(0xE6CFA8), .5+.5*fbm(p, 1.8)), 'petal', dict(z=4.75, gap=.58, r=.43, md=.95, mw=.34, iris=0x7A6A9A, lash=1, blush=.55))
    q, n = fib(560 if lv < 3 else 700, C, 1.45); k = ~((n[:, 1] < -.52) & (np.hypot(n[:, 0], n[:, 2]) < .78)); q = q[k]; n = n[k]; L = 1.75; col = [0, 0xF4F0EA, 0xF6E2EC, 0xFFE9A8][lv]; hair(np.stack([q, q+n*L*.5, q+n*L], 1), .013, hx(0xEDE6DA), b, tip=.8); P = []
    for a, d in zip(q, n):
        u = np.cross(d, V(.1, .2, 1)); u /= np.linalg.norm(u); w = np.cross(d, u); t = a+d*L*RNG.uniform(.94, 1.04)
        for j in range(11): g = TAU*j/11; e = (cos(g)*u+sin(g)*w); P.append([t, t+e*.24+d*.12, t+e*.46+d*.3])
    hair(P, .009, hx(col), b, .4, .5, .08); sd = ball((0, 0, 0), (.045, .045, .15), hx(0x8A6A3A), 'petal', b, 8); scatter(sd, q+n*.1, n, 1, True, b)
def floret(par, c1, c2, r=.42, n=4, cen=0xF2F0C8):
    def fn(u, v): a = v*TAU; k = np.abs(np.cos(a*n/2))**.55*.78+.22; rr = u*r*k; return rr*np.cos(a), rr*np.sin(a), .12*u*u*r/.42+.03*np.sin(a*n)*u
    o = surf(fn, 8, n*12+1, lambda u, v: mixc(mixc(hx(cen), c1, ss(.05, .25, u)), c2, u*u), 'petal', par, .02); return o
def hydra(R, lv):
    b = R['b']; C = V(0, 0, 4.45); pot(R['root'], 1.4, 1.35, 0x9A6244); tube([(0, 0, 1), (0, 0, 2.6)], .24, G2, 'leaf', b); [serr(2.9, 1.15, G1, G2, b, rz(a)@rx(-.25), (sin(a)*.3, -cos(a)*.3, 1.8), 12, .5) for a in (-1.35, 1.35, -2.5, 2.5)]
    base = lambda p: ell(p, C, (1.9, 1.82, 1.85)); pal = [None, [(0x8FA6EC, 0x5A6CD0), (0xA9B8F2, 0x7486DE)], [(0xB99AE8, 0x8A62CC), (0x9AAEF0, 0x6676D6), (0xD8B4F0, 0xA880DA)], [(0xF0A0C8, 0xD2609C), (0xC0A0F0, 0x8A66D2), (0x9CB6F6, 0x6080DE), (0xFBD0E0, 0xE890B8)]][lv]; fc = hx(0xE4E2F4) if lv < 3 else hx(0xF8E2EC)
    face(R, b, base, (-2.3, -2.9, 2.2), (2.3, 2.2, 6.7), .055, lambda p: mixc(fc, hx(pal[0][0]), .2+.3*fbm(p, 1.5)), 'petal', dict(z=4.7, gap=.62, r=.45, md=1.0, mw=.38, iris=0x4A50A8, lash=1))
    q, n = fib(330, C, (2.15, 2.08, 2.1)); k = ~((n[:, 1] < -.45) & (np.hypot(n[:, 0], n[:, 2]*1.02) < .67)); q = q[k]; n = n[k]; w = RNG.integers(0, len(pal), len(q)); q = q+n*RNG.uniform(-.1, .18, (len(q), 1)).astype(F)
    for j, (c1, c2) in enumerate(pal): f = floret(b, hx(c1), hx(c2), .5); scatter(f, q[w == j], n[w == j]+RNG.normal(0, .15, (int((w == j).sum()), 3)), 1.0, True, b)
    dt = ball((0, 0, .06), .07, hx(0xF6F0B0), 'petal', b, 8); scatter(dt, q, n, 1, True, b)
def lemon(R, lv):
    b = R['b']; pot(R['root'], 1.5, 1.6, 0xB5573A); tube([(.05, 0, 1.2), (-.1, .05, 2.0), (0, .1, 3.0)], [.34, .28, .3], hx(0x6A4A30), 'bark', b); C = V(0, 0, 4.6)
    base = lambda p: smin(ell(p, C, (1.75, 1.65, 1.6)), smin(ell(p, C+V(1.75, 0, .1), (.35, .3, .3)), ell(p, C-V(1.75, 0, .1), (.28, .28, .28)), .35), .5); ly = lambda p: mixc(mixc(hx(0xF2C81E), hx(0xF8DC4A), .5+.5*fbm(p, 1.4)), hx(0xA8B83A), ss(1.5, 2.1, np.abs(p[:, 0]))*.6)
    face(R, b, base, (-2.4, -2.5, 2.7), (2.4, 2, 6.5), .055, ly, 'peel', dict(z=4.85, gap=.62, r=.45, md=1.0, mw=.44, iris=0x6A7A1E, blushc=hx(0xF08A30)))
    lf = leaf(1.35, .42, hx(0x1F5A1C), hx(0x4E8E2C), b, rx(-.5), curl=.5, nu=16, nv=9); q, n = fib(210, C+V(0, .35, .15), (2.35, 1.9, 2.0)); k = ~((n[:, 1] < -.25) & (np.hypot(n[:, 0], n[:, 2]-.0) < .84)); scatter(lf, q[k], n[k]+V(0, -.2, .3), 1.0, True, b); q2, n2 = fib(90, C+V(0, .3, .3), (1.9, 1.5, 1.8)); k = n2[:, 1] > -.2; lf = leaf(1.3, .42, hx(0x17481A), hx(0x35701F), b, rx(-.5), curl=.5, nu=16, nv=9); scatter(lf, q2[k], n2[k], 1.0, True, b)
    for i, p in enumerate([(-2.3, -.9, 3.3), (2.35, -.8, 3.4), (-1.7, -.9, 6.5), (1.9, -.8, 6.35), (.2, -.6, 7.0)][:2+lv]): m = ry(.5*(-1)**i); sculpt(lambda p, c=p: smin(ell((p-V(*c))@m, (0, 0, 0), (.45, .45, .55)), ell((p-V(*c))@m, (0, 0, -.58), (.12, .12, .14)), .2), V(*p)-.9, V(*p)+.9, .04, hx(0xF4CE28) if lv < 3 else hx(0xF2A818), 'peel', b)
    for s in (-1, 1): floret_w = floret(b, hx(0xFFFDF4), hx(0xF4ECF0), .5, 5, 0xF0C030); scatter(floret_w, [V(s*1.3, -1.35, 6.0)], [V(s*.3, -1, .4)], [1.0], True, b)
def lantern(R, lv):
    b = R['b']; O1, O2 = hx(0xF07A14), hx(0xC83A0C); baseleaves(R, 2.9, 1.0, curl=.5); tube([(1.1, .9, 0), (2.25, .9, 2.4), (2.3, .8, 5.2), (1.3, .4, 7.0), (.2, .0, 7.0), (0, 0, 6.3)], [.2, .19, .17, .14, .12, .12], lambda p: mixc(G1, G2, p[:, 2]/7), 'leaf', b)
    def prof(z): t = np.clip((6.25-z)/5.4, 0, 1); return 2.15*np.sin(pi*t**.72).clip(0)**.72*(1-.1*t)+.02
    def base(p): a = np.arctan2(p[:, 0], -p[:, 1]); q = np.hypot(p[:, 0], p[:, 1]); r = prof(p[:, 2])*(1+.075*np.cos(a*6+pi)); return smax((q-r)*.72-.018*np.sin(a*30+5*fbm(p, 1.0)), np.maximum(p[:, 2]-6.3, .75-p[:, 2]), .1)
    def c(p): a = np.arctan2(p[:, 0], -p[:, 1]); k = mixc(O1, O2, ss(.2, .9, fbm(p, 1.0))+ss(3, 1, p[:, 2])*.4); v = np.exp(-(np.sin(a*3+pi/2)/.07)**2)+.5*np.exp(-((fbm(p, 1.7, 3))/.05)**2); return mixc(k, hx(0x9A2A08), v*.6)
    face(R, b, base, (-2.5, -2.9, .5), (2.5, 2.5, 6.5), .055, c, 'petal', dict(z=4.0, gap=.68, r=.44, md=1.05, mw=.48, iris=0x8A4A14, blush=.35, lidk=.85)); e = M['petal'] 
    l = bpy.data.lights.new('in', 'POINT'); l.energy = [0, 60, 110, 180][lv]; l.color = (1, .55, .2); l.shadow_soft_size = .5; q = bpy.data.objects.new('in', l); bpy.context.scene.collection.objects.link(q); q.location = (0, -2.9, 1.2); q.parent = b
    rosette(b, 6, 1.5, .5, G1, G2, -.25, 6.3, .12, -.4, .2, kind='leaf', tip=1.3)
    for i, p in enumerate([(-2.6, .3, 2.0), (-2.7, .3, 4.3), (3.2, .4, 3.0)][:lv]): sculpt(lambda q, c=p: (np.hypot(q[:, 0]-c[0], q[:, 1]-c[1])-.68*np.sin(pi*np.clip((c[2]+.8-q[:, 2])/1.8, 0, 1)**.72).clip(0)**.72*(1+.08*np.cos(np.arctan2(q[:, 1]-c[1], q[:, 0]-c[0])*6)))*.7, V(*p)-1.2, V(*p)+1.1, .05, lambda p: mixc(O1, O2, .4+.5*fbm(p, 1.5)), 'petal', b); tube([(p[0]*.35, .8, p[2]-.6), (p[0]*.85, .6, p[2]+1.3), (p[0], p[1], p[2]+.75)], .07, G2, 'leaf', b)
def heart(L, W, par, m, loc, c1=G1, c2=G2, **k):
    def fn(u, v): a = (v*2-1)*pi; r = u; x = W*r*np.sin(a)*(1+.25*np.cos(a)); y = -L*r*(.55*np.cos(a)*(1-.0)-.35*np.exp(-(a/.5)**2)*0+.18-.5*np.exp(-((np.abs(a)-pi)/.55)**2)*-.45); z = .18*r*r-.05*np.cos(a*7)*r; q = np.stack([x, y-0*L, z], 1)@m.T+V(*loc); return q[:, 0], q[:, 1], q[:, 2]
    return surf(fn, 14, 60, lambda u, v: mixc(mixc(c1, c2, u), c2*1.5, .5*(np.abs(np.sin((v*2-1)*pi*3.5)) < .09)), 'leaf', par, .035)
def trumpet(R, b, C, rr, c1, c2, star, fs):
    """喇叭花：正面是張開的花面，臉在中間。"""
    def base(p):
        q = p-C; a = np.arctan2(q[:, 0], q[:, 2]); r = np.hypot(q[:, 0], q[:, 2]); rim = rr*(1+.055*np.cos(a*5)); y = -.55+.25*(r/rr)**2+.28*ss(.6, 1, r/rr)*1.2-.035*np.cos(a*5)*r; disc = smax(np.abs(q[:, 1]-y)-.1, r-rim, .1); dome = ell(q, (0, -.35, 0), (fs*1.0, .75, fs*1.0)); t = np.clip((q[:, 1]+.4)/3.6, 0, 1); fun = np.maximum(r-(rr*.62*(1-t)**1.8+.28), np.maximum(-q[:, 1]-.35, q[:, 1]-2.9)); return smin(smin(disc, dome, .35), fun, .2)
    def c(p): q = p-C; a = np.arctan2(q[:, 0], q[:, 2]); r = np.hypot(q[:, 0], q[:, 2])/rr; k = mixc(c1, c2, ss(.45, 1.05, r)); k = mixc(k, star, ss(.5, .8, np.cos(a*5))*ss(1.05, .5, r)*.8); return mixc(hx(0xFBF3DA), k, ss(.36, .6, r))*(1+.1*np.cos(a*40)*ss(.5, 1, r))[:, None]
    return base, c
def morning(R, lv):
    b = R['b']; pal = [None, (0x3E62D8, 0x2438A8), (0x6A4AD8, 0x44249E), (0xD83A8A, 0x98186A)][lv]; C = V(0, -.3, 4.7); base, c = trumpet(R, b, C, 2.7, hx(pal[0]), hx(pal[1]), hx(0xE9E6FA), 1.25); tube([(.3, .4, 0), (-.3, .8, 1.5), (.3, 2.0, 3.1), (0, 2.3, 4.5)], [.2, .18, .16, .22], G2, 'leaf', b)
    face(R, b, base, (-3.2, -2.4, 1.6), (3.2, 2.8, 7.8), .06, c, 'petal', dict(z=4.8, gap=.55, r=.42, md=.92, mw=.36, iris=0x3A4AA0, lash=1)); R['leaves'] = []
    for s in (-1, 1): e = empty('l', (s*.5, 0, .9), R['root']); heart(2.8, 1.5, e, rx(.75)@rz(s*1.1)@rx(.1), (s*1.0, -.35, 0)); heart(2.0, 1.1, R['root'], rx(.9)@rz(s*2.2), (s*1.3, .8, 1.5))
    h = np.linspace(0, 1, 24); tube(np.stack([2.1+.35*np.cos(h*18)*(1-h*.5), .8+.35*np.sin(h*18)*(1-h*.5), .8+h*2.6], 1), .05, G2, 'leaf', b, 8, 2)
    for i in range(lv-1): s = (1, -1)[i]; e = V(s*2.9, .5, [6.6, 2.3][i]); B, cc = trumpet(R, b, e, .95, hx(pal[0]), hx(pal[1]), hx(0xE9E6FA), .1); sculpt(B, e-V(1.2, 1, 1.2), e+V(1.2, 3, 1.2), .05, cc, 'petal', b); tube([(s*.5, 1.5, 3), (s*1.8, 2.8, e[2]-.8), (e[0], 3.0, e[2])], .09, G2, 'leaf', b)
def edel(R, lv):
    b = R['b']; C = V(0, 0, 4.3); tube([(0, .2, 0), (.1, .25, 2), (0, .3, 4)], .24, hx(0x9AAE8A), 'leaf', b); [fur(*[x for x in onball(260, (0, .2, z), (.24, .24, .6))], .16, .008, hx(0xE8EEE0), b, .1) for z in (1, 2)]; baseleaves(R, 3.0, .5, c1=hx(0x6A8A5E), c2=hx(0xA9BE98), curl=.5, tip=1.5)
    for ring, (n, L, W, y) in enumerate([(7, 3.3, .72, .15), (8, 2.5, .6, -.1)] + ([(9, 1.9, .5, -.3)] if lv > 2 else [])):
        for i in range(n):
            a = TAU*(i+ring*.5)/n; m = ry(a)@rx(-pi/2)@rx(.12); o = leaf(L*(1+.12*(i % 2)), W, hx(0xDDE4D4), hx(0xF8F8F2), b, m, C+V(0, y, 0), 'cloth', .12, .2, 1.5, 0, True, 26, 13, .07); N = 420; u = RNG.uniform(.25, .98, N); v = RNG.uniform(0, 1, N); x, yy, z = leafshape(L*(1+.12*(i % 2)), W, .12, .2, 1.5)(u.astype(F), v.astype(F)); q = np.stack([x, yy, z], 1)@m.T+C+V(0, y-.04, 0); fur(q, np.tile(V(0, -1, .1), (N, 1)), .17, .008, hx(0xFFFFFA), b, .1, .6, 4, var=.05)
    base = lambda p: ell(p, C+V(0, -.3, 0), (1.32, 1.05, 1.28)); face(R, b, base, (-1.8, -2.2, 2.7), (1.8, 1, 5.9), .045, lambda p: mixc(hx(0xF0DC98), hx(0xE6C66A), .5+.5*fbm(p, 1.8)), 'petal', dict(z=4.5, gap=.52, r=.4, md=.9, mw=.32, iris=0x3A78B8, lash=1, blush=.5))
    fl = ball((0, 0, 0), .2, lambda d: mixc(hx(0xE0B030), hx(0xF8E68A), d[:, 2]), 'petal', b, 12); a = np.arange(20)/20*TAU; scatter(fl, np.stack([np.cos(a)*1.25, a*0-.55, 4.3+np.sin(a)*1.22], 1), np.stack([np.cos(a), a*0-.8, np.sin(a)], 1), 1.0, True, b)
    if lv > 1: sculpt(lambda p: np.minimum(tor((p-V(0, -.35, 5.75))@rx(-.25), (0, 0, 0), .8, .08), np.minimum.reduce([cap(p, (sin(a)*.8, -.35-cos(a)*.8, 5.75-.2*cos(a)), (sin(a)*.95, -.4-cos(a)*.95, 6.45-.2*cos(a)+(.35 if abs(a) < .1 else 0)), .13, .03) for a in (-1.6, -.8, 0, .8, 1.6)])), (-1.3, -1.7, 5.2), (1.3, .8, 7), .04, hx(0xC8D4E8) if lv < 3 else hx(0xE8B030), 'metal', b); ball((0, -1.2, 5.75), .13, hx(0x3A8AE0), 'gloss', b)
def pomeg(R, lv):
    b = R['b']; baseleaves(R, 2.9, .75, tip=1.5); K1, K2 = hx(0xB81E26), hx(0xE04A32)
    def fruit(par, c, r, fc=None):
        C = V(*c); bs = lambda p: smin(ell(p, C, (r, r*.96, r*.94))-.03*r*np.cos(np.arctan2(p[:, 0]-C[0], p[:, 1]-C[1])*5), cap(p, tuple(C+V(0, 0, r*.85)), tuple(C+V(0, 0, r*1.12)), r*.3, r*.27), r*.22); cl = lambda p: mixc(mixc(K1, K2, .5+.6*fbm(p, 1.1/r*2)), hx(0xE8B060), .5*ss(.35, .8, fbm(p, 2.2/r*2, 6)))
        for i in range(6): a = TAU*i/6; leaf(r*.55, r*.17, K1, hx(0xD8683A), par, rz(a)@rx(-1.15), C+V(sin(a)*r*.2, -cos(a)*r*.2, r*1.08), 'petal', .35, .3, 1.3, 0, False, 12, 7, .06*r)
        return bs, cl
    bs, cl = fruit(b, (0, 0, 2.9), 2.15); cut = lambda p: ell(p, (1.45, -1.55, 1.9), (.85, 1.0, .72), ry(-.5)); base = lambda p: smax(bs(p), -cut(p), .08); cc = lambda p: mixc(cl(p), hx(0xF4DFB0), 1-ss(.0, .1, cut(p)))
    face(R, b, base, (-2.5, -2.8, .5), (2.5, 2.5, 5.6), .06, cc, 'fruit', dict(z=3.45, gap=.66, r=.44, md=1.0, mw=.42, iris=0x7A2A1E, x=-.25, lidk=.7, lash=1, blush=.2)); sd = ball((0, 0, 0), (.17, .17, .22), hx(0xC00E24), 'fruit', b, 14); q, n = fib(46, (1.3, -1.1, 1.95), (.66, .55, .55)); k = n[:, 1] < .2; scatter(sd, q[k], n[k], 1.0, True, b)
    for s in (-1, 1): # 兩個小妹妹
        tube([(s*.5, .5, 4.3), (s*1.3, .5, 5.6), (s*1.7, .2, 6.1)], .1, hx(0x6A5030), 'bark', b); c = (s*1.95, .0, 5.55); f, g = fruit(b, c, .85); r0 = {'lids': []}; face(r0, b, f, V(*c)-1.3, V(*c)+V(1.3, 1.1, 1.3), .04, g, 'fruit', dict(x=c[0], z=5.72, gap=.3, r=.22, md=.5, mw=.2, iris=0x7A2A1E, nose=.05, lidk=.7, blush=.1)); R['lids'] += r0['lids']; [R.setdefault(k+'s', []).append(r0[k]) for k in ('m0', 'm1')]
    if lv > 1:
        for s in (-1, 1): leaf(1.6, .42, G1, G2, b, rz(s*1.1)@rx(-.3), (s*.3, 0, 5.3), curl=.5)
    if lv > 2: e = floret(b, hx(0xF04A2A), hx(0xC01E1A), .8, 6, 0xF6C840); scatter(e, [V(-1.35, -1.55, 4.55)], [V(-.5, -1, .7)], [1.1], True, b); e = floret(b, hx(0xF04A2A), hx(0xC01E1A), .8, 6, 0xF6C840); scatter(e, [V(1.0, -1.6, 4.7)], [V(.3, -1, .8)], [.9], True, b)
def bow(par, c, k=1.0, col=0xC8402E, kind='satin'):
    C = V(*c); d = lambda p: np.minimum(ell((p-C)/k, (0, -.12, 0), (.24, .2, .22)), np.minimum.reduce([smax(ell((p-C)/k, (s*.75, 0, .05), (.66, .24, .46)), -ell((p-C)/k, (s*.95, -.26, .02), (.3, .12, .2)), .06)-.03*np.sin(p[:, 2]*14/k) for s in (-1, 1)]+[box((p-C)/k, (s*.42, .05, -.6), (.17, .05, .5), .05, ry(s*.35)) for s in (-1, 1)])); sculpt(d, C-V(1.6, .6, 1.3)*k, C+V(1.6, .6, .8)*k, .04, hx(col), kind, par)
def lavender(R, lv):
    b = R['b']; tube([(0, 0, 0), (.05, 0, 1.6)], .24, hx(0x7A9A6A), 'leaf', b); baseleaves(R, 3.3, .3, c1=hx(0x5A7A54), c2=hx(0x9AB08A), curl=.5, tip=1.3)
    prof = lambda z: 1.75*np.sin(pi*np.clip((z-.9)/7.0, 0, 1)**.62).clip(0)**.65; base = lambda p: smin(smax((np.hypot(p[:, 0], p[:, 1])-prof(p[:, 2])*.96)*.8, np.abs(p[:, 2]-4.3)-3.3, .1), ell(p, (0, -.75, 3.8), (1.3, 1.3, 1.35)), .3); P1, P2 = hx(0x7A4AC0), hx(0xB08AE6)
    face(R, b, base, (-2.1, -2.5, .9), (2.1, 2.1, 7.8), .055, lambda p: mixc(P1*.8, mixc(hx(0xE2D2F4), P2, .2+.2*fbm(p, 1.5)), np.exp(-ln((p-V(0, -1.9, 3.75))/V(1.3, 1.5, 1.4))**6)), 'petal', dict(z=4.05, gap=.6, r=.44, md=1.0, mw=.36, iris=0x6A3AA8, lash=1, op=26))
    bud = sculpt(lambda p: smin(ell(p, (0, 0, .12), (.19, .19, .3)), np.minimum.reduce([ell(p, (cos(a)*.17, sin(a)*.17, .42), (.15, .15, .1)) for a in np.arange(5)/5*TAU]), .1), (-.5, -.5, -.25), (.5, .5, .65), .05, lambda p: mixc(P1*.7, P2, ss(0, .45, p[:, 2])), 'petal', b); pos = []; nr = []
    for i, z in enumerate(np.arange(1.25, 7.9, .46)):
        r = prof(z); n = max(4, int(r*TAU/.42)); a = np.arange(n)/n*TAU+i*.3; q = np.stack([np.sin(a)*r, -np.cos(a)*r, z+0*a], 1); m = np.stack([np.sin(a), -np.cos(a), .75+0*a], 1); k = ~((np.cos(a) > 0) & ((np.sin(a)*r/1.08)**2+((z-3.75)/1.4)**2 < 1)); pos.append(q[k]); nr.append(m[k])
    scatter(bud, np.concatenate(pos), np.concatenate(nr), 1.15, True, b)
    bow(b, (0, -1.5, 1.75), .85, [0, 0x6A9A5A, 0xC89A3A, 0xE0B02E][lv])
    for i in range(lv-1): s = (1, -1)[i]; tube([(s*.3, .5, 0), (s*2.0, .7, 2.4), (s*2.5, .6, 4.3)], .09, hx(0x7A9A6A), 'leaf', b); q, n = fib(70, (s*2.55, .6, 5.0), (.3, .3, 1.15)); bd = ball((0, 0, .08), (.12, .12, .2), lambda d: mixc(P1, P2, d[:, 2]), 'petal', b, 10); scatter(bd, q, n+V(0, 0, .8), 1.1, True, b)
def clover(R, lv):
    b = R['b']; tube([(.1, .3, 0), (-.1, .35, 2), (0, .4, 4.2)], .24, G2, 'leaf', b); baseleaves(R, 2.3, .7, curl=.5); C = V(0, .1, 4.45); c1, c2 = hx(0x1E6A22), hx(0x5CB03A)
    for i in range(4):
        a = TAU*i/4+pi/4; m = ry(a)
        def fn(u, v, m=m): t = v*2-1; an = t*1.18; L = 2.95*(1-.2*np.exp(-(t/.2)**2))*(np.cos(an*.55)); x = np.sin(an)*u*L*.86; z = np.cos(an)*u*L; y = -.35*u+.32*np.sin(u*pi)*np.abs(t)**.7-.06*np.exp(-(t/.05)**2); q = np.stack([x, y, z], 1)@m.T+C; return q[:, 0], q[:, 1], q[:, 2]
        def col(u, v): t = np.abs(v*2-1); k = mixc(c1, c2, u); k = mixc(k, hx(0xC6E49A), .75*np.exp(-((u-.66+.12*t)/.05)**2)+.5*np.exp(-(t/.03)**2)+.15*(np.sin(t*40-u*9) > .8)); return k*(1+.15*nz(np.stack([u*6, v*6, 0*u+i], 1)))[:, None]
        surf(fn, 30, 41, col, 'leaf', b, .06)
    base = lambda p: ell(p, C+V(0, -.35, 0), (1.35, 1.05, 1.3)); face(R, b, base, (-1.8, -2.3, 2.9), (1.8, 1, 6), .045, lambda p: mixc(hx(0xB9DB86), hx(0x8CC05A), .5+.5*fbm(p, 1.6)), 'petal', dict(z=4.6, gap=.52, r=.41, md=.9, mw=.38, iris=0x2E7A2E, smile=1.5))
    for i in range(lv-1): # 幸運草花
        s = (1, -1)[i]; tube([(s*.4, .5, 0), (s*2.2, .6, 1.2), (s*2.7, .3, 2.3)], .08, G2, 'leaf', b); q, n = fib(90, (s*2.75, .3, 2.7), .45); pt = leaf(.42, .09, hx(0xF2E6EA), hx(0xF8C0D0) if i == 0 else hx(0xF6D060), b, rx(-1.2), nu=8, nv=5, vein=False, kind='petal'); scatter(pt, q, n, 1, True, b)
def mimosa(R, lv):
    b = R['b']; C = V(0, 0, 4.6); tube([(0, .2, 0), (.1, .3, 2), (0, .2, 3.5)], .2, hx(0x8A5A4A), 'leaf', b); base = lambda p: ell(p, C, (1.5, 1.45, 1.45)); face(R, b, base, (-1.9, -2.3, 2.8), (1.9, 1.8, 6.4), .05, lambda p: mixc(hx(0xF2C2DA), hx(0xE08AC0), .5+.5*fbm(p, 1.5)), 'petal', dict(z=4.85, gap=.57, r=.44, md=.95, mw=.3, iris=0xA03A7A, lash=1, blush=.8, op=24))
    q, n = fib(1900, C, 1.4); k = ~((n[:, 1] < -.5) & (np.hypot(n[:, 0], n[:, 2]) < .8)); q = q[k]; n = n[k]; col = [0, 0xE66AB4, 0xD85AC8, 0xF06A9A][lv]; N = n+RNG.normal(0, .09, n.shape); L = 1.35*RNG.uniform(.8, 1.1, (len(q), 1)); tipP = q+N*L; hair(np.stack([q, q+N*L*.5+V(0, 0, -.02), tipP], 1), .016, hx(col), b, tip=.7); bd = ball((0, 0, 0), .055, hx(0xFBE08A), 'petal', b, 8); scatter(bd, tipP[::2], N[::2], 1, True, b); R['leaves'] = []
    for s in (-1, 1): # 羽狀葉
        for j, (L, t, z) in enumerate([(3.6, .35, .9), (2.9, .0, .3)]):
            e = empty('l', (s*.2, 0, z), R['root']); m = rz(s*(1.25+.5*j))@rx(-t); st = [tuple(V(0, -L*u, .5*sin(u*2.2))@m.T) for u in (0, .33, .66, 1)]; tube(st, [.08, .07, .05, .03], hx(0x8A5A4A), 'leaf', e, 8)
            for u in np.linspace(.18, 1, 13):
                for k in (-1, 1): leaf(.85*(1-.45*abs(u-.5)), .17, G1, G2, e, m@rz(k*1.2)@ry(k*-.35), V(0, -L*u, .5*sin(u*2.2))@m.T, curl=.3, nu=8, nv=5, tip=1.0, vein=False); R['leaves'].append((e, s))
    if lv > 1: bow(b, (0, -.9, 6.35), .9, 0xD83A4E if lv < 3 else 0xE8B030)
def euca(R, lv):
    b = R['b']; C = V(0, 0, 3.7); B1, B2 = hx(0x8AA6AE), hx(0xBCD0D0); tube([(-2.6, .6, .9), (0, .7, 1.1), (2.6, .6, 1.5)], .26, hx(0x6A4E3A), 'bark', R['root']); base = lambda p: smin(ell(p, C, (1.95, 1.75, 1.75)), ell(p, C+V(0, -.9, -.45), (.95, .85, .75)), .5); face(R, b, base, (-2.5, -2.9, 1.5), (2.5, 2.1, 5.9), .055, lambda p: mixc(mixc(B1, B2, .5+.5*fbm(p, 1.3)), hx(0xEDF2EE), np.exp(-ln((p-V(0, -1.9, 3.0))/V(.8, .8, .65))**4)), 'cloth', dict(z=4.15, gap=.85, r=.37, md=1.25, mw=.28, iris=0x4A3424, nose=0, blush=.25))
    y = ysurf(base, 0, 3.65); sculpt(lambda p: ell(p, (0, y+.05, 3.65), (.36, .3, .5))-.0*p[:, 0], (-.6, y-.5, 2.9), (.6, y+.6, 4.4), .035, hx(0x24242C), 'gloss', b)
    q, n = onball(9000, C, (1.95, 1.75, 1.75)); ef = np.minimum(np.hypot((q[:, 0]-.85)/.5, (q[:, 2]-4.15)/.5), np.hypot((q[:, 0]+.85)/.5, (q[:, 2]-4.15)/.5)); k = ~((q[:, 1] < 0) & ((ef < 1.05) | (np.hypot(q[:, 0]/.85, (q[:, 2]-3.2)/.95) < 1))); fur(q[k], n[k]+V(0, 0, -.25), .34, .013, B2*.9, b, .3, .3, var=.2)
    for s in (-1, 1):
        c = (s*2.0, .1, 5.1); q, n = onball(3200, c, (.85, .4, .8)); ball(c, (.85, .4, .8), B1, 'cloth', b); ball((s*2.0, -.18, 5.05), (.5, .2, .46), hx(0xE8C6C0), 'cloth', b); f = ~((n[:, 1] < -.55) & (np.hypot(q[:, 0]-c[0], q[:, 2]-c[2]) < .45)); fur(q[f], n[f], .42, .013, B2, b, .15, .35)
        sculpt(lambda p: smin(cap(p, (s*1.0, -.4, 2.3), (s*1.35, -1.35, 1.35), .48, .36), ell(p, (s*1.4, -1.35, 1.2), (.4, .34, .36)), .2), (s*1.2-1.1, -2.1, .5), (s*1.2+1.1, .4, 3), .06, B1, 'cloth', b); t = RNG.uniform(0, 1, 1400)[:, None]; o, n = onball(1400, (0, 0, 0), 1); fur((V(s*1.0, -.4, 2.3)*(1-t)+V(s*1.35, -1.35, 1.35)*t+n*(.46-.1*t)).astype(F), n, .28, .012, B2*.9, b, .25, .3)
    ld = lambda: surf(lambda u, v: (.62*u*np.cos(v*TAU), .58*u*np.sin(v*TAU)-.58, .1*u*u), 8, 30, lambda u, v: mixc(hx(0x3E7A62), hx(0x86B890), u), 'leaf', b, .03)
    q = [V(x, .2+abs(x)*.1, 1.5+.1*x) for x in (-3.1, -2.5, 2.4, 3.0)]+[V(-2.8, 0, .7), V(2.9, -.1, 1.0)]+([V(-.5, -.3, 5.5), V(.3, -.5, 5.55), V(0, 0, 5.7)] if lv > 1 else [])+([V(-1.1, -.3, 5.4), V(1.0, -.4, 5.4)] if lv > 2 else []); scatter(ld(), q, [V(.3*np.sign(p[0]), -.9, .5) for p in q], 1.15, True, b)
    if lv > 2: e = [V(-.7, -1.0, 5.3), V(.2, -1.2, 5.4), V(.95, -.95, 5.25)]; [fur(*fib(160, p, .14), .5, .012, hx(0xF0606A), b, .1, .1) for p in e]
def pomelo(R, lv):
    b = R['b']; base = lambda p: smin(ell(p, (0, 0, 2.55), (2.3, 2.15, 2.15)), ell(p, (0, 0, 4.7), (1.1, 1.05, 1.15)), 1.1)
    face(R, b, base, (-2.8, -2.9, .2), (2.8, 2.6, 6.2), .065, lambda p: mixc(mixc(hx(0xD9C038), hx(0xB6B83A), ss(3.5, 5.6, p[:, 2])+.3*fbm(p, 1.1)), hx(0xE8D468), .3), 'peel', dict(z=3.6, gap=.72, r=.42, md=1.35, mw=.3, iris=0x6A5A1E, op=14, tilt=-6, nose=.27, lidk=.75, blushc=hx(0xE08A30))); brush(R, b, 0xF4F0E6, .42, -.5, .03, .62, 260); y = ysurf(base, 0, 2.95)
    for s in (-1, 1): N = 900; u = RNG.uniform(0, 1, N); root = np.stack([s*u*.55, y-.02+.12*u*u+0*u, 2.86+RNG.normal(0, .07, N)-.06*u], 1); d = np.stack([s*(.9+0*u), -.42+0*u, -.28+.0*u], 1); fur(root, d, .95, .024, hx(0xF4F0E8), b, .35, .16, 7, var=.08)
    tube([(0, 0, 5.6), (.1, .1, 6.3)], [.2, .16], hx(0x5A4028), 'bark', b); [leaf(2.5 if i < 2 else 1.7, .85, G1, G2, b, rx(.6)@rz(a)@rx(-.5), (.05, .05, 6.1), curl=-.3) for i, a in enumerate((-1.3, 1.3, -.1, 2.6))]; baseleaves(R, 2.6, .8, z=.15)
    if lv > 1: specs(R, b, .52, 0x6A4A2A if lv < 3 else 0xD8A828)
    if lv > 2: sculpt(lambda p: smax(tor((p-V(0, 0, 1.3))*V(1, 1.07, .45), (0, 0, 0), 2.05, .2), -9+0*p[:, 0], .1)-.04*np.sin(np.arctan2(p[:, 1], p[:, 0])*14+p[:, 2]*3), (-2.6, -2.5, .5), (2.6, 2.5, 2.1), .055, lambda p: mixc(hx(0xA82A2A), hx(0xE8C060), (np.abs((p[:, 2]*2.4) % 1-.5) < .13)*1.0), 'knit', b)
def bamboo(R, lv):
    b = R['b']; K1, K2 = hx(0x4E8A2C), hx(0x9CC254); node = (0.15, 2.35, 5.35, 7.2)
    def base(p):
        r = np.hypot(p[:, 0], p[:, 1]); z = p[:, 2]; w = 1.42+sum(.14*np.exp(-((z-n)/.1)**2)-.1*np.exp(-((z-n-.16)/.06)**2) for n in node)-.05*np.sin((z-2.35)/3*pi)*((z > 2.35) & (z < 5.35)); d = smax((r-w)*.9, np.abs(z-3.7)-3.65, .12); return smax(d, -np.maximum(r-1.12, 6.9-z), .05)
    face(R, b, base, (-1.9, -2.2, -.1), (1.9, 1.9, 7.6), .055, lambda p: mixc(mixc(K1, K2, .5+.4*fbm(p*V(3, 3, .5), .8)), hx(0xD8D8A0), .75*sum(np.exp(-((p[:, 2]-n)/.09)**2) for n in node)+.8*ss(1.35, 1.15, np.hypot(p[:, 0], p[:, 1]))*ss(6.8, 7.2, p[:, 2])), 'leaf', dict(z=4.35, gap=.58, r=.4, md=1.05, mw=.38, iris=0x3A6A1E, op=16, tilt=-12, smile=.3, lidk=.8, blush=.15)); brush(R, b, 0x1E3A14, .28, -1.0, .028, .6)
    def spray(par, c, s, n=5, k=1.0): tube([tuple(V(*c)-V(s*.9, 0, .3)), c], .09, K1, 'leaf', par); [leaf(2.1*k*RNG.uniform(.8, 1.1), .3*k, hx(0x2E6A22), hx(0x7CB03E), par, rz(s*(1.2+.35*(i-n/2)))@rx(-.7+.35*i), c, curl=.5, tip=1.2) for i in range(n)]
    spray(b, (-1.7, -.2, 2.7), -1); spray(b, (1.7, -.2, 5.6), 1); spray(b, (-.3, .2, 7.3), -1, 4); spray(b, (.3, .2, 7.2), 1, 3)
    if lv > 1: cl = [0, 0, 0xB8302A, 0xD8A020][lv]; sculpt(lambda p: smax(np.abs(np.hypot(p[:, 0], p[:, 1])-1.5)-.07, np.abs(p[:, 2]-5.45-.03*np.sin(p[:, 0]*6))-.28, .05)-.02*fbm(p, 3), (-1.9, -1.9, 4.9), (1.9, 1.9, 6.0), .04, hx(cl), 'cloth', b); [leaf(1.9, .26, hx(cl), hx(cl)*.8, b, rz(a)@rx(.3), (1.3, .7, 5.45), 'cloth', .4, 0, 1.0, .2, False) for a in (1.7, 2.2)]
    if lv > 2: [tube([(-2.5+i*.5, 1.0, 0), (-2.5+i*.5, 1.0, 3.2+i*.62)], .22, K2, 'leaf', R['root']) for i in (0, 9)]
PL = dict(lily=lily, lotus=lotus, taro=taro, mint=mint, foxtail=foxtail, puff=puff, hydra=hydra, lemon=lemon, lantern=lantern, morning=morning, edel=edel, pomeg=pomeg, lavender=lavender, clover=clover, mimosa=mimosa, euca=euca, pomelo=pomelo, bamboo=bamboo)
SC = dict(puff=.92, lotus=.98, bamboo=.9, lavender=.92, taro=.95, foxtail=.92, morning=.95)
def plant(k, lv): reset(); R = rig(); PL[k](R, lv); s = SC.get(k, 1.0)*1.12; R['root'].scale = (s, s, s); return R
def ppose(R, f=0.0, mode='idle'):
    """mode: idle 搖曳、hit 攻擊、sad 受傷、low 休息。"""
    a = f*TAU; yaw = R['yaw']; b = R['body']; on = mode == 'hit'; r = R['root']
    r.rotation_euler = (0, 0, rad(yaw)); b.rotation_euler = {'idle': (.035*sin(a), .05*sin(a+.6), .1*sin(a)), 'hit': (.16, 0, 0), 'sad': (.13, .1, -.08), 'low': (.2, .06, 0)}[mode]
    for e, s in R.get('leaves', []): e.rotation_euler = (0, s*(.05*sin(a+1)+(-.16 if on else .12 if mode in ('sad', 'low') else 0)), 0)
    for e, op, s in R['lids']: setlid(e, {'idle': op, 'hit': op+8, 'sad': 8, 'low': -52}[mode] if not (mode == 'idle' and abs(f-.75) < .01) else -52); e.rotation_euler.y = e['roll']*(1 if mode != 'sad' else 0)+(s*.35 if mode == 'sad' else 0)
    for k0, w in (('m0', on), ('m1', not on)):
        for e in R.get(k0+'s', [])+([R[k0]] if k0 in R else []):
            for c in e.children_recursive: c.hide_render = w
