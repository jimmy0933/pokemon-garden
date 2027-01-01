from kit import *
def skincol(base, seed=0):
    b = hx(base); dark = b*V(.42, .34, .5); warm = mixc(b, hx(0xB9575A), .42)
    def f(p):
        c = mixc(b, b*V(.72, .8, .7), ss(-.1, .55, fbm(p, 1.3, seed))); c = mixc(c, b*1.25, ss(.1, .7, fbm(p, 2.2, seed+4))*.5); c = mixc(c, dark, ss(.35, .75, fbm(p, 3.1, seed+9))*.75); v = np.abs(fbm(p+nz(p, 1.1, 3)[:, None]*.3, 1.5, seed+20)); return mixc(c, mixc(dark, hx(0x5A4A78), .5), .55*ss(.06, .0, v)*ss(0, .5, nz(p, .9, seed)))
    f.base = b; f.dark = dark; f.warm = warm; return f
def head(par, sk, o, wide=False):
    """頭部雕塑，回傳節點。o: fat 胖瘦、nose 鼻子、old 皺紋。"""
    e = empty('headmesh', par=par); fat = o.get('fat', 0); ns = o.get('nose', 1); S = [-1, 1]; mw = .2 if wide else .09; mz = -.76-(.08 if wide else 0)
    def d(p):
        q = p.copy(); q[:, 0] = np.abs(q[:, 0]); h = ell(p, (0, .1, .28), (.97, 1.08, .98)); h = smin(h, ell(p, (0, -.22, -.45-(.1 if wide else 0)), (.7+fat*.25, .76, .86)), .4); h = smin(h, ell(p, (0, -.66, -1.1-(.15 if wide else 0)), (.33+fat*.2, .28, .24)), .32); h = smin(h, ell(q, (.56+fat*.12, -.62, -.24), (.26+fat*.12, .26, .24+fat*.08)), .3)
        h = smin(h, cap(q, (.12, -.94, .34), (.62, -.78, .4), .13, .11), .2); h = smax(h, -ell(q, (.4, -1.02, .04), (.31, .3, .25)), .16); h = smax(h, -ell(q, (.74, -.72, -.66), (.2, .3, .28)), .3) if fat < .4 else h
        n = cap(p, (0, -.92, .2), (0, -1.24*(.9+ns*.1), -.24), .09, .145*ns); n = smin(n, ell(q, (.14*ns, -1.06, -.3), (.1*ns, .13, .09)), .08); h = smin(h, n, .14); h = smax(h, -ell(q, (.075, -1.2, -.385), (.05, .08, .05)), .04)
        h = smin(h, ell(p, (0, -.9, mz), (.42, .2, mw+.12)), .1); h = smax(h, -ell(p, (0, -1.02, mz), (.33, .34, mw)), .05)
        a = ell(q, (1.0, .12, .0), (.12, .26, .36), rz(.45)); a = smax(a, -ell(q, (1.09, .0, .02), (.08, .15, .24), rz(.45)), .05); h = smin(h, a, .1); h = smin(h, cap(p, (0, .15, -.7), (0, .2, -1.9), .46+fat*.25, .5+fat*.3), .25)
        w = np.exp(-((p[:, 2]-.62)/.22)**2)*(p[:, 1] < -.4)*np.sin(p[:, 2]*34+np.sin(p[:, 0]*3)*1.2)*.012; w = w+np.exp(-((q[:, 0]-.5)/.2)**2-((p[:, 2]+.5)/.3)**2)*np.sin((q[:, 0]*1.0+p[:, 2]*.35)*30)*.01*(p[:, 1] < -.3); return h+w*(1+o.get('old', 0))-fbm(p, 2.3, 3)*.022
    def c(p):
        q = p.copy(); q[:, 0] = np.abs(q[:, 0]); k = sk(p); k = mixc(k, sk.dark, .75*np.exp(-(ln((q-V(.4, -.95, -.02))/V(.34, .4, .3)))**2*1.1)); k = mixc(k, sk.warm, .75*np.exp(-ln((p-V(0, -1.25, -.25))/V(.2, .25, .17))**2)+.5*np.exp(-ln((q-V(1.05, .1, 0))/V(.2, .4, .4))**2)+.35*np.exp(-ln((q-V(.6, -.8, -.35))/V(.26, .3, .2))**2))
        m = ell(p, (0, -1.0, mz), (.4, .3, mw+.07)); k = mixc(k, mixc(sk.warm*.75, hx(0x5A2A3E), .4), 1-ss(-.02, .06, m)); i = ell(p, (0, -1.0, mz), (.33, .34, mw)); return mixc(k, hx(0x2A0A10), (1-ss(.0, .045, i))*(p[:, 1] > -1.02))
    sculpt(d, (-1.35, -1.55, -1.95), (1.35, 1.35, 1.4), .036, c, 'skin', e)
    for x, w, g in ((-.2, .085, .09), (-.02, .09, .12), (.17, .08, .07)): # 牙齒
        sculpt(lambda p, x=x, w=w, g=g: box(p, (x, -.93, mz+mw-.02), (w, .05, g), .035)-.01*nz(p, 6), (x-.2, -1.08, mz+mw-.25), (x+.2, -.8, mz+mw+.2), .018, lambda p: mixc(hx(0xE9DFC0), hx(0xA88B55), ss(-.1, .5, nz(p, 4))), 'gloss', e)
    if wide: ball((0, -.72, mz-.1), (.22, .26, .08), hx(0xB04A58), 'fruit', e)
    return e
def eyes(par, sk, iris, ops, r=.29, red=.4, look=(0, -1, -.1), pup=.4):
    L = []
    for s, op in zip((-1, 1), ops): eye((s*.4, -.79, .03), r, hx(iris), par, look, red, pup); L.append((lid((s*.4, -.79, .03), r, lambda p: sk(p)*.82, par, op=op, roll=s*7), op)); lid((s*.4, -.79, .03), r, lambda p: mixc(sk(p), sk.dark, .35), par, up=False, op=36, k=1.07)
    return L
def brows(par, col, y=.5, tilt=.0, n=170, th=1.0):
    for s in (-1, 1):
        u = RNG.uniform(0, 1, n); x = s*(.14+.5*u); z = y+.1*np.sin(u*pi)-tilt*(1-u)*.2+RNG.normal(0, .025*th, n); yy = -np.sqrt(np.clip(1-(x/1.0)**2, .1, 1))*1.0-.03; root = np.stack([x, yy, z], 1); d = np.stack([s*np.ones(n)*.8, -.45*np.ones(n), .25+0*u], 1); fur(root, d, .2*th, .012, col, par, .1, .22)
PAT = {}
def cloth(c1, c2=None, pat='plain', dirt=.8, seed=0):
    a = hx(c1); b = hx(c2) if c2 is not None else a*.6
    def f(p):
        if pat == 'stripe': t = ss(.55, .62, np.abs(((p[:, 0]+nz(p, .6)*.05)*2.1) % 1*2-1)); c = mixc(a, b, t)
        elif pat == 'hstripe': c = mixc(a, b, ss(.48, .54, np.abs((p[:, 2]*1.7) % 1*2-1)))
        elif pat == 'check': c = mixc(a, b, .5*(np.abs((p[:, 0]*1.5) % 1*2-1) > .5)+.5*(np.abs((p[:, 2]*1.5) % 1*2-1) > .5))
        elif pat == 'dots': q = (p[:, [0, 2]]*1.7+np.floor(p[:, 2:]*1.7)*.5*np.array([1, 0])) % 1-.5; c = mixc(b, a, ss(.2, .26, np.hypot(q[:, 0], q[:, 1])))
        elif pat == 'cow': c = mixc(a, b, ss(.12, .2, fbm(p, .95, seed+2, 2)))
        elif pat == 'star':
            q = np.stack([np.arctan2(p[:, 0], -p[:, 1])*1.5, p[:, 2]*1.25], 1); i = np.floor(q); q = (q+np.stack([.5*(i[:, 1] % 2), 0*i[:, 1]], 1)) % 1-.5; an = np.arctan2(q[:, 0], q[:, 1]); rr = np.hypot(q[:, 0], q[:, 1]); c = mixc(b, a, ss(.0, .03, rr-.2*(.72+.28*np.cos(5*an))))
        else: c = np.tile(a, (len(p), 1))
        g = ss(.0, .8, fbm(p, 1.1, seed+5)+.25); return mixc(c, c*V(.5, .44, .36)+V(.012, .009, .005), dirt*g)
    return f
def shirt(par, c, fat=0.0, hem=2.0, collar=True, long=False, neck=5.05):
    R = 1.02+fat
    def d(p):
        a = np.arctan2(p[:, 0], -p[:, 1]); h = ell(p, (0, -.1-fat*.3, 3.3), (R+.12, .88+fat*.9, 1.55)); h = smin(h, cap(p, (-.72, .05, 4.72), (.72, .05, 4.72), .42), .5); h = smin(h, cap(p, (0, 0, 4.4), (0, 0, 2.2 if not long else .6), .8+fat*.5, 1.04+fat*.8), .4)
        f = .085*np.sin(a*7+np.sin(p[:, 2]*1.4)*1.6)*ss(5, 2.4, p[:, 2])+.1*fbm(p*V(1, 1, .45), 1.5, 2); h = h-f; cut = hem+.28*nz(np.stack([a*1.6, a*0, a*0], 1), 1.3)+.12*np.sign(np.sin(a*11))*.6-p[:, 2]; h = smax(h, cut, .05); h = smax(h, -ell(p, (0, 0, hem-.5), (R*.8, .7+fat*.6, .8)), .05); return smax(h, -cap(p, (0, .1, neck-.1), (0, .1, neck+1), .5+fat*.2), .06)
    w = 1.5+fat*1.5; sculpt(d, (-w, -1.5-fat*1.4, hem-.5), (w, 1.35+fat, 5.4), .05, c, 'cloth', par)
    if collar:
        for s in (-1, 1): leaf(.62, .3, c(V(0, 0, 4).reshape(1, 3))[0]*1.15, c(V(0, 0, 4).reshape(1, 3))[0], par, rz(s*.55)@rx(-.9), (s*.24, -.52-fat*.35, neck-.02), 'cloth', .1, .0, 1.2, 0, False)
def buttons(par, zs, y, col=0xEDE3CF):
    for z, yy in zip(zs, y): sculpt(lambda p, z=z, yy=yy: np.maximum(cyl(p, (0, yy, z), .13, .04, .03, rx(pi/2)), -np.minimum(cyl(p, (.04, yy, z), .02, .2, .005, rx(pi/2)), cyl(p, (-.04, yy, z), .02, .2, .005, rx(pi/2)))), (-.2, yy-.1, z-.2), (.2, yy+.1, z+.2), .02, hx(col), 'gloss', par)
def patch(par, c, x, y, z, rot=.2, col2=0xE8DcC0):
    m = rz(rot); b = hx(c); surf(lambda u, v: tuple((np.stack([(u-.5)*.72, -.05*np.sin(u*pi)*np.sin(v*pi), (v-.5)*.66], 1)@m.T+V(x, y, z)).T), 14, 14, lambda u, v: mixc(b, b*.7, nz(np.stack([u*9, v*9, u*0], 1))*.5+.3), 'cloth', par, .04)
    for i in range(14):
        t = i/14*4; s = int(t); q = t-s-.5+.12; x0, z0 = [(q, -.5), (.5, q), (-q, .5), (-.5, -q)][s]; ou = [(0, -1), (1, 0), (0, 1), (-1, 0)][s]; A = V(x0*.72, -.05, z0*.66); pt = [A+V(ou[0]*k, 0 if abs(k) > .02 else -.04, ou[1]*k) for k in (-.09, 0, .09)]; tube([tuple(k@m.T+V(x, y, z)) for k in pt], .018, hx(col2), 'cloth', par, 6, 3)
def leg(par, x, c, sk, foot=True, shin=True):
    e = empty('leg', (x, .05, 2.5), par); sculpt(lambda p: smax(cap(p, (0, 0, 0), (0, .02, -1.55), .58, .5)-.07*fbm(p*V(1, 1, .5), 2.0, x)-.04*np.sin(p[:, 2]*9+p[:, 0]*3)*ss(-.6, -1.5, p[:, 2]), (-1.5+.13*nz(p*V(1, 1, 0), 2.2, x))-p[:, 2], .05), (-.8, -.8, -1.9), (.8, .8, .7), .05, c, 'cloth', e)
    if shin: sculpt(lambda p: cap(p, (0, 0, -1.2), (0, .02, -2.2), .3, .22), (-.5, -.5, -2.5), (.5, .5, -.8), .05, sk, 'skin', e)
    if foot:
        def f(p):
            d = smin(ell(p, (0, .05, -2.25), (.25, .32, .24)), ell(p, (0, -.42, -2.34), (.3, .48, .16)), .25)
            for i in range(5): d = smin(d, ell(p, (-.24+i*.12, -.88+abs(i-1.2)*.045, -2.38), (.075 if i else .1, .13, .08)), .05)
            return smax(d, -2.49-p[:, 2], .03)-.012*fbm(p, 3)
        def cf(p): return mixc(mixc(sk(p), sk.warm, .5*ss(-.5, -.95, p[:, 1])), hx(0x4A3A2C), .35*ss(-2.3, -2.5, p[:, 2]))
        sculpt(f, (-.5, -1.2, -2.6), (.5, .5, -1.9), .032, cf, 'skin', e)
    return e
def arm(par, s, c, sk, sleeve=1.35, pose='reach', up=0.0, fat=0.0):
    e = empty('arm', (s*(1.0+fat*.8), 0, 4.72), par); el = V(s*.16, -1.35, -.35); wr = V(s*.02, -2.55, .0); m = -s
    sculpt(lambda p: smax(chain(p, [((0, 0, 0), .46), (tuple(el), .42), (tuple(el+(wr-el)*.35), .44)], .2)-.06*fbm(p, 1.9, s+5)-.03*np.sin(p[:, 1]*10+p[:, 2]*4)*(p[:, 1] < -.3), -(p[:, 1]+sleeve+.32+.12*nz(p*V(1, 0, 1), 2.4, s)), .05), (-.9, -2.4, -1.1), (.9, .7, .7), .05, c, 'cloth', e)
    def h(p):
        d = cap(p, tuple(el), tuple(wr), .27, .19); d = smin(d, ell(p, tuple(wr+V(0, -.32, 0)), (.27, .34, .13)), .16)
        for i in range(4):
            x = -.2+i*.135; l = [.34, .42, .4, .3][i]; a = wr+V(x, -.58, .02); b = a+V(x*.25, -l*.75, .1-.05*i); t = b+V(x*.1, -l*.35, -.3-.04*i); d = smin(d, chain(p, [(tuple(a), .078), (tuple(b), .082), (tuple(t), .055)]), .05)
        a = wr+V(m*.2, -.2, 0); b = a+V(m*.24, -.2, -.05); d = smin(d, chain(p, [(tuple(a), .09), (tuple(b), .085), (tuple(b+V(m*.02, -.24, -.1)), .06)]), .07); return d-.014*fbm(p, 3.4, s)
    def hc(p): q = p-wr; return mixc(mixc(sk(p), sk.warm, .5*ss(-.5, -1.1, q[:, 1])), hx(0x6E6250), ss(-1.02, -1.12, q[:, 1])*.6)
    sculpt(h, (-.75, -4.0, -1.0), (.75, -1.0, .5), .034, hc, 'skin', e); return e
def nightcap(par, c, trim=0xF2EEE4, pom=True, lean=1, z=.62, tall=1.0):
    """針織睡帽：往後垂、有毛邊和毛球。"""
    pts = [((0, .12, .45), 1.06), ((0*lean, .2, 1.15), .86), ((.12*lean, .55, 1.75*tall), .56), ((.3*lean, 1.15, 1.95*tall), .34), ((.42*lean, 1.75, 1.6*tall), .2), ((.45*lean, 2.0, 1.15*tall), .12)]
    sculpt(lambda p: smax(chain(p, pts, .25)-.07*fbm(p, 1.3, 8)-.035*np.sin(p[:, 1]*7+p[:, 2]*5)*ss(.9, 1.6, p[:, 2]), .5-p[:, 2]-.22*p[:, 1]*.35, .05), (-1.4, -1.3, .1), (1.5, 2.6, 2.7*max(1, tall)), .05, c, 'knit', par)
    t = RNG.uniform(0, TAU, 2600); w = RNG.uniform(-pi, pi, 2600); m = V(np.cos(t[0])*0, 0, 0); r = .15; cx = np.cos(t); cy = np.sin(t); root = np.stack([cx*(1.0+r*np.cos(w)), .1+cy*(1.1+r*np.cos(w)), z-.14*cy*0+.02+r*1.3*np.sin(w)+.05*cy], 1); n = np.stack([cx*np.cos(w), cy*np.cos(w), np.sin(w)], 1); fur(root, n, .24, .013, hx(trim), par, .25, .45, var=.12); sculpt(lambda p: tor((p-V(0, .1, z))*V(1, 1/1.1, .8), (0, 0, 0), 1.0, .15), (-1.3, -1.4, z-.4), (1.3, 1.6, z+.4), .06, hx(trim)*.8, 'cloth', par)
    if pom: q, n = onball(1700, (.45*lean, 2.05, .95*tall), .2); fur(q, n, .24, .014, hx(trim), par, .15, .3, var=.1); ball((.45*lean, 2.05, .95*tall), .22, hx(trim)*.8, 'cloth', par)
def human(o):
    """組出一隻殭屍；回傳 rig 供動作使用。"""
    sk = skincol(o['skin'], o.get('seed', 0)); R = {}; root = R['root'] = empty('root'); R['yaw'] = o.get('yaw', -40); body = R['body'] = empty('body', (0, 0, 2.4), root); tb = empty('tb', (0, 0, -2.4), body); R['tb'] = tb; fat = o.get('fat', 0)
    c = o['cloth']; c2 = o.get('pants', c); R['legs'] = [leg(root, s*(.5+fat*.3), c2, sk, o.get('foot', True)) for s in (-1, 1)] if o.get('legs', True) else []
    shirt(tb, c, fat*.5, **o.get('shirt', {})); R['arms'] = [arm(tb, s, c, sk, fat=fat*.5) for s in (-1, 1)] if o.get('arms', True) else []
    hd = R['head'] = empty('head', (0, -.12-fat*.1, 5.15), tb); hp = R['hp'] = empty('hp', (0, -.1, 1.55), hd); k = o.get('hs', 1.42); hp.scale = (k, k, k); R['m0'] = head(hp, sk, o); R['m1'] = head(hp, sk, o, True); R['lids'] = eyes(hp, sk, o.get('iris', 0xC98A1E), o.get('ops', (14, 30)), red=o.get('red', .4), pup=o.get('pup', .4)); brows(hp, hx(o.get('brow', 0x3A2C28)), tilt=o.get('tilt', 0)); R['sk'] = sk; return R
def pose(R, f, eat=False):
    """f: 0~1 一圈。"""
    a = f*TAU; R['root'].rotation_euler = (0, 0, rad(R['yaw'])); L = R['legs']
    if 'body' not in R: R['anim'](f, eat); return
    if L and not eat:
        for s, l in zip((1, -1), L): l.rotation_euler = (s*sin(a)*.42, 0, 0); l.location.z = 2.5+max(0, s*cos(a))*.22
    elif L:
        for s, l in zip((1, -1), L): l.rotation_euler = (s*.2, 0, 0)
    sw = sin(a); b = R['body']; b.rotation_euler = (rad(7 if not eat else 12)+(.1*sin(a*2) if eat else .03*cos(a*2)), sw*.07, sw*.07); b.location.z = 2.4-abs(sw)*.12
    for s, m in zip((-1, 1), R['arms']): m.rotation_euler = ((.12*sin(a+s*.9) if not eat else .35*sin(a*2+s*.5)-.1)+R.get('armup', 0), 0, s*.05*cos(a))
    R['head'].rotation_euler = ((-.1+.07*sin(a*2) if not eat else .18*sin(a*2)), -.13*sin(a-.6)*(0 if eat else 1)+R.get('tiltz', 0), .1*sin(a))
    w = eat and sin(a*2) < .2; R['m0'].hide_render = w; R['m1'].hide_render = not w
    for k in ('m0', 'm1'):
        for c in R[k].children_recursive: c.hide_render = R[k].hide_render
    if 'anim' in R: R['anim'](f, eat)
