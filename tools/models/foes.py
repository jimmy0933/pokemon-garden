from zombie import *
from plant import floret, bow
Z = {}
def foe(f): Z[f.__name__[2:]] = f; return f
@foe
def z_cap(): R = human(dict(skin=0x86A07E, cloth=cloth(0x5E82B4, 0xC9D6E2, 'stripe'), seed=1)); nightcap(R['hp'], cloth(0x2B4A8E, 0xE9C860, 'star', .25)); buttons(R['tb'], (4.3, 3.6, 2.9), (-.93, -1.08, -1.08)); patch(R['tb'], 0xB5895A, .62, -1.02, 3.0); return R
@foe
def z_slipper():
    R = human(dict(skin=0xA98CA6, cloth=cloth(0xE08AA4, 0xF6DCE4, 'dots', .6), seed=2, foot=False, nose=.85, iris=0xB0487A, shirt=dict(long=False, hem=1.7), pants=cloth(0xD07A98, pat='plain'))); hp = R['hp']
    q, n = onball(2600, (0, .15, .35), (1.02, 1.12, 1.02), .05, 1); k = ~((n[:, 1] < -.55) & (q[:, 2] < 1.0)); fur(q[k], n[k]+V(0, .3, 0), .3, .016, hx(0x8A4A30), hp, .1, .25)
    for i, (x, y, z, a) in enumerate([(-.62, -.35, 1.2, .5), (0, -.45, 1.42, 0), (.62, -.35, 1.2, -.5), (-.5, .45, 1.42, .4), (.5, .45, 1.42, -.4), (-1.02, .15, .75, 1.1), (1.02, .15, .75, -1.1)]):
        m = ry(-a)@ry(pi/2); sculpt(lambda p: smax(cyl(p, (x, y, z), .36, .42, .1, m)-.05*np.sin(np.arctan2(((p-V(x, y, z))@m)[:, 1], ((p-V(x, y, z))@m)[:, 0])*9), -cyl(p, (x, y, z), .2, .6, .03, m), .04), (x-.7, y-.7, z-.7), (x+.7, y+.7, z+.7), .04, hx(0xF08AB4) if i % 2 else hx(0xF4B0CC), 'satin', hp)
    for l in R['legs']: # 兔子拖鞋
        ball((0, -.45, -2.25), (.5, .85, .34), hx(0xF2ECE6), 'cloth', l); q, n = onball(2600, (0, -.45, -2.22), (.5, .85, .36), -.3, 1); fur(q, n, .2, .013, hx(0xF6F0EA), l, .1, .4, var=.08)
        for s in (-1, 1): sculpt(lambda p: ell(p, (s*.24, -.62, -1.55), (.13, .09, .5), ry(s*.25)), (s*.24-.4, -1, -2.2), (s*.24+.4, -.3, -.9), .04, lambda p: mixc(hx(0xF2ECE6), hx(0xF0A0B0), (p[:, 1] < -.65)*.9), 'cloth', l); ball((s*.2, -1.18, -2.08), .07, hx(0x140C10), 'gloss', l, 12)
        ball((0, -1.38, -2.18), .07, hx(0xE07088), 'gloss', l, 12)
    sculpt(lambda p: tor((p-V(0, 0, 2.95))*V(1, 1.0, .7), (0, 0, 0), 1.16, .1)-.02*np.sin(p[:, 0]*12), (-1.5, -1.5, 2.6), (1.5, 1.5, 3.4), .045, hx(0xB84A74), 'satin', R['tb']); return R
@foe
def z_blanket():
    c = cloth(0x1E6A5E, 0xF0D080, 'star', .45); R = human(dict(skin=0x7E98B4, cloth=cloth(0x4A6A8A, pat='plain'), seed=3, iris=0xD0A030)); par = R['tb']
    def d(p):
        a = np.arctan2(p[:, 0], -p[:, 1]); q = smin(ell(p, (0, .1, 7.0), (1.72, 1.8, 1.75)), cap(p, (0, .15, 4.9), (0, .25, .9), 1.3, 1.95), .7); quilt = .06*np.abs(np.sin(a*6))**.5+.06*np.abs(np.sin(p[:, 2]*2.6))**.5; q = q-quilt-.09*np.sin(a*9+p[:, 2])*ss(4, 1, p[:, 2])-.06*fbm(p, 1.1); q = np.maximum(q, -(q+.28)); op = ell(p, (0, -1.9, 6.75), (1.22, 1.5, 1.35)); op = smin(op, ell(p, (.0, -2.1, 3.3), (.5, 1.5, 2.9)), .5); return smax(smax(q, -op, .12), .55+.12*np.sin(a*5)-p[:, 2], .05)
    sculpt(d, (-2.6, -2.6, .2), (2.6, 2.7, 9.2), .065, c, 'satin', par); ball((0, -1.62, 5.35), .2, hx(0xE0B040), 'metal', par); return R
@foe
def z_pillow():
    R = human(dict(skin=0x92A266, cloth=cloth(0x7A8E4A, 0xC6CE8E, 'check'), seed=4)); nightcap(R['hp'], cloth(0x5E8A2A, 0xE9E0A0, 'hstripe', .3)); e = empty('pl', (0, -2.35, 3.75), R['tb']); R['armup'] = -.15
    def d(p): x = np.abs(p[:, 0])/1.5; z = np.abs(p[:, 2])/2.0; return (np.maximum(np.maximum(x, z)-1, 0)+(np.abs(p[:, 1])-.62*(np.clip(1-x**2.6, 0, 1)*np.clip(1-z**2.6, 0, 1))**.5-.05))*.6-.05*np.sin(p[:, 0]*4+p[:, 2]*3+2*fbm(p, .8))*.6
    sculpt(d, (-1.8, -1.1, -2.3), (1.8, 1.1, 2.3), .05, cloth(0xEDE8DC, 0x8AA6CC, 'stripe', .3), 'cloth', e); e.rotation_euler = (.12, .12, 0); return R
@foe
def z_tramp():
    R = human(dict(skin=0xB08C78, cloth=cloth(0x2E8A7A, 0xE8E0C8, 'hstripe'), seed=5, iris=0x3A8AA0, ops=(26, 34))); hp = R['hp']; q, n = onball(900, (0, .15, .55), (1.05, 1.15, 1.0), -.1, 1); k = ~((n[:, 1] < -.45) & (q[:, 2] < 1.15)); q = q[k]; n = n[k]; t = np.linspace(0, 1, 26)[None, :, None]; u = np.cross(n, V(.2, .1, 1)); u /= np.linalg.norm(u, axis=1)[:, None]; w = np.cross(n, u); ph = RNG.uniform(0, TAU, (len(q), 1, 1)); g = t*16+ph
    P = (q[:, None]+n[:, None]*t*.85+.13*(np.cos(g)*u[:, None]+np.sin(g)*w[:, None])).astype(F); hair(P, .034, hx(0xB8481A), hp, .4, .7); sculpt(lambda p: smax(np.abs(ell(p, (0, .1, .28), (1.08, 1.19, 1.1)))-.05, np.abs(p[:, 2]-.78)-.19, .05), (-1.4, -1.5, .4), (1.4, 1.5, 1.2), .04, cloth(0xC82E34, 0xF0E8E0, 'plain', .2), 'knit', hp)
    for l in R['legs']: # 彈簧鞋
        a = np.linspace(0, 1, 70); tube(np.stack([.36*np.cos(a*TAU*4), -.35+.36*np.sin(a*TAU*4), -3.5+a*.95], 1), .055, hx(0xD8B040), 'metal', l, 8, 2); ball((0, -.35, -3.55), (.5, .6, .1), hx(0xB83038), 'gloss', l); sculpt(lambda p: smin(ell(p, (0, -.35, -2.35), (.42, .85, .26)), cap(p, (0, .05, -2.3), (0, .05, -1.9), .33), .2), (-.7, -1.5, -2.8), (.7, .8, -1.4), .045, hx(0xD8D2C8), 'satin', l)
    R['lift'] = 1.1; return R
def bear(par, k=1.0):
    c = hx(0x8A5A30); e = empty('bear', par=par); e.scale = (k, k, k)
    for p, r in [((0, 0, 0), .5), ((0, -.05, .7), .42), ((-.34, 0, 1.05), .17), ((.34, 0, 1.05), .17), ((-.45, -.2, .15), .2), ((.45, -.2, .15), .2), ((-.3, -.35, -.45), .22), ((.3, -.35, -.45), .22)]: ball(p, r, c, 'cloth', e, 16); fur(*onball(int(900*r*2), p, r), .12, .012, c*1.2, e, .1, .4)
    ball((0, -.42, .62), (.18, .14, .14), hx(0xD8B080), 'cloth', e, 14); [ball((s*.15, -.43, .82), .05, hx(0x100808), 'gloss', e, 10) for s in (-1, 1)]; ball((0, -.56, .67), .05, hx(0x100808), 'gloss', e, 10); return e
@foe
def z_mini(): R = human(dict(skin=0x7EA890, cloth=cloth(0xC8963A, 0xF0DCA8, 'dots'), seed=6, hs=1.7, ops=(30, 36))); nightcap(R['hp'], cloth(0xB8302C, 0xF0D080, 'star', .2)); e = bear(R['arms'][1], .95); e.location = (0, -3.1, -.9); R['scale'] = .62; return R
@foe
def z_bubble():
    R = human(dict(skin=0x8496C8, cloth=cloth(0x6A54A8, 0xC8B8F0, 'dots'), seed=7)); nightcap(R['hp'], cloth(0x5A3E9E, 0xE9D080, 'star', .2), tall=.85); R['scale'] = .82; R['lift'] = .9; ball((0, 0, 0), 1, hx(0xFFFFFF), 'bubble', None, 96); o = bpy.context.scene.collection.objects[-1]; o.scale = (4.75, 4.75, 4.75); o.location = (.05, 0, 4.75); ball((3.9, -1, 9.2), .6, hx(0xFFFFFF), 'bubble', None, 40); ball((4.9, -1, 8.3), .33, hx(0xFFFFFF), 'bubble', None, 32); return R
def umb(par):
    def d(p): a = np.arctan2(p[:, 1], p[:, 0]); r = np.hypot(p[:, 0], p[:, 1]); q = np.sqrt(r*r+(p[:, 2]+1.6)**2)-3.0-.16*np.abs(np.cos(a*4))**.6*ss(0, 2.5, r)*.9; return smax(np.abs(q)-.045, -p[:, 2]-.0+.28*np.abs(np.sin(a*4))*0+.1-.35*np.abs(np.cos(a*4))*ss(1.5, 2.6, r), .03)
    def c(p): a = np.arctan2(p[:, 1], p[:, 0]); return mixc(hx(0xC02A30), hx(0xF0E9DE), (np.sin(a*4) > 0)*1.0)*(1-.25*ss(0, .7, fbm(p, 1.0)))[:, None]
    e = empty('u', par=par); sculpt(d, (-3.2, -3.2, -.5), (3.2, 3.2, 1.8), .06, c, 'satin', e); tube([(0, 0, 1.75), (0, 0, -3.2)], .07, hx(0xB0B4BC), 'metal', e, 10, 1); tube([(0, 0, -3.1), (0, 0, -3.7), (.2, 0, -3.95), (.45, 0, -3.8)], .12, hx(0x6A4020), 'wood', e)
    for i in range(8): a = i*TAU/8+TAU/16; tube([(0, 0, 1.3), (cos(a)*1.5, sin(a)*1.5, 1.0), (cos(a)*2.4, sin(a)*2.4, .25)], .03, hx(0x8A8E96), 'metal', e, 6, 4)
    return e
def umbman(u):
    R = human(dict(skin=0x7C9CBE, cloth=cloth(0xD8B03A, 0xB88A20, 'plain', .5), seed=8)); hp = R['hp']; sculpt(lambda p: smax(np.minimum(np.abs(ell(p, (0, .12, .45), (1.16, 1.27, 1.15)))-.06, np.maximum(np.abs(p[:, 2]-.62+.28*p[:, 1]*.6+.05*np.hypot(p[:, 0], p[:, 1])**2)-.06, np.hypot(p[:, 0]/1.65, (p[:, 1]-.35)/1.95)-1)), .55-.28*p[:, 1]*.6-p[:, 2]-.35*ss(1.1, 1.9, np.hypot(p[:, 0], p[:, 1])), .04), (-1.9, -1.9, -.4), (1.9, 2.6, 1.9), .05, lambda p: mixc(hx(0xE8B820), hx(0xB88410), ss(.1, .8, fbm(p, 1.2))*.6), 'gloss', hp)
    if u: e = umb(R['tb']); e.location = (-.2, -3.5, 4.5); e.rotation_euler = (rad(78), 0, 0)
    return R
@foe
def z_umbrella(): return umbman(True)
@foe
def z_umbrella0(): return umbman(False)
@foe
def z_clock():
    R = human(dict(skin=0xA0A46E, cloth=cloth(0xC06A2A, 0xF0C890, 'check'), seed=9, ops=(52, 56), red=.9, iris=0xA03030, pup=.28)); hp = R['hp']; e = empty('ck', (0, 0, 2.35), hp); m = rx(pi/2); sculpt(lambda p: smax(cyl(p, (0, 0, 0), 1.05, .48, .14, m), -cyl(p, (0, -.5, 0), .86, .1, .02, m), .04), (-1.3, -.8, -1.3), (1.3, .8, 1.3), .04, lambda p: mixc(hx(0xB81E24), hx(0xF6F0E0), (p[:, 1] < -.36)*(np.hypot(p[:, 0], p[:, 2]) < .87)), 'gloss', e)
    for i in range(12): a = i*TAU/12; sculpt(lambda p: box(p, (sin(a)*.7, -.43, cos(a)*.7), (.025 if i % 3 else .05, .02, .07 if i % 3 else .11), .01, ry(a)), (sin(a)*.7-.2, -.5, cos(a)*.7-.2), (sin(a)*.7+.2, -.36, cos(a)*.7+.2), .018, hx(0x201820), 'gloss', e)
    for a, l, w in ((1.1, .5, .04), (-.35, .66, .03)): tube([(0, -.46, 0), (sin(a)*l, -.46, cos(a)*l)], w, hx(0x181018), 'gloss', e, 8, 1)
    sculpt(lambda p: tor(p, (0, -.46, 0), .93, .1, m), (-1.2, -.7, -1.2), (1.2, -.2, 1.2), .035, hx(0xD8B060), 'metal', e)
    for s in (-1, 1): sculpt(lambda p: smax(np.abs(ell((p-V(s*.7, 0, 1.02))@ry(s*.6), (0, 0, 0), (.48, .48, .42)))-.04, -((p-V(s*.7, 0, 1.02))@ry(s*.6))[:, 2], .03), (s*.7-.8, -.7, .4), (s*.7+.8, .7, 1.8), .04, hx(0xE0B448), 'metal', e); tube([(s*.45, 0, -.9), (s*.75, 0, -1.3)], .09, hx(0xD8B060), 'metal', e, 8, 1)
    tube([(-.35, 0, 1.0), (-.3, 0, 1.75), (.3, 0, 1.75), (.35, 0, 1.0)], .05, hx(0xD8B060), 'metal', e); ball((0, 0, 1.35), .16, hx(0xD0D0D8), 'metal', e, 16); R['anim'] = lambda f, eat: setattr(e, 'rotation_euler', (0, .09*sin(f*TAU*4), 0)); R['scale'] = .9; return R
def puffy(c, par, k=1.0):
    def d(p):
        L = [(0, 0, 0, 1.6), (-1.7, .1, -.15, 1.15), (1.8, .1, -.1, 1.2), (-.9, -.8, .1, 1.15), (.95, -.85, .05, 1.2), (.1, -1.1, -.35, 1.15), (-2.7, .1, -.45, .72), (2.9, .1, -.4, .75), (0, .9, .1, 1.3)]; q = None
        for x, y, z, r in L: e = ell(p, (x, y, z), (r, r*.9, r*.78)); q = e if q is None else smin(q, e, .25)
        return q-.16*fbm(p, 1.3, 0, 4)
    o = sculpt(d, (-4, -2.8, -1.9), (4.1, 2.7, 1.9), .07, hx(0xFAFCFF), 'cloud', par); o.location = c; return o
@foe
def z_cloud():
    R = human(dict(skin=0xA494C4, cloth=cloth(0x86A8D8, 0xEEF4FA, 'hstripe', .4), seed=10, ops=(10, 22), legs=False)); nightcap(R['hp'], cloth(0x3A66A8, 0xEFF4FF, 'star', .15)); R['lift'] = .3; o = puffy((0, 0, 1.5), R['root']); R['anim'] = lambda f, eat: o.location.__setattr__('z', 1.5+.12*sin(f*TAU)); return R
@foe
def z_snore():
    R = human(dict(skin=0x9088BC, cloth=cloth(0x4A4A86, 0xA8A0D8, 'dots'), seed=11, ops=(-50, -50))); hp = R['hp']; sculpt(lambda p: smax(ell(p, (0, .12, .5), (1.13, 1.23, 1.15))-.03*np.abs(np.sin(np.arctan2(p[:, 0], p[:, 1])*14)), .55-p[:, 2], .05), (-1.4, -1.4, .3), (1.4, 1.6, 2), .045, cloth(0x2E5A8A, pat='plain', dirt=.3), 'knit', hp)
    def mk(p): q = p.copy(); q[:, 0] = np.abs(q[:, 0]); b = np.abs(ell(p, (0, .08, .1), (1.06, 1.26, 1.1)))-.07; z = np.abs(p[:, 2]-.06)-(.16+.26*np.exp(-((q[:, 0]-.42)/.34)**4)*(p[:, 1] < 0)); return smax(b, z, .06)
    def mc(p): q = p.copy(); q[:, 0] = np.abs(q[:, 0])-.42; r = np.hypot(q[:, 0], q[:, 2]-.1); return mixc(hx(0x4A3A8A), hx(0xF2D060), ((np.abs(r-.2) < .035) & (q[:, 2] < .08) & (p[:, 1] < 0))*1.0)
    sculpt(mk, (-1.4, -1.6, -.6), (1.4, 1.6, .7), .035, mc, 'satin', hp); e = empty('sn', (-.05, -1.35, -.32), hp); o = ball((0, 0, 0), 1, hx(0xFFFFFF), 'bubble', e, 48); w = ball((0, 0, 0), .97, hx(0xBFE4FF), 'glass', e, 32); w.hide_render = True
    def an(f, eat): r = .35+.45*(.5-.5*cos(f*TAU)); o.scale = (r, r, r); o.location = (-r*.3, -r*.85, -r*.15)
    R['anim'] = an; return R
@foe
def z_milk():
    c = cloth(0xEDE8E0, 0x2A2428, 'cow', .35); R = human(dict(skin=0xC09A86, cloth=c, seed=12, iris=0x8A5A2A)); hp = R['hp']; sculpt(lambda p: smax(np.abs(ell(p, (0, .2, .3), (1.28, 1.36, 1.3)))-.1, -ell(p, (0, -1.5, -.1), (.98, 1.35, 1.15)), .08)-.02*fbm(p, 1.5), (-1.6, -1.6, -1.4), (1.6, 1.9, 1.9), .05, c, 'cloth', hp)
    for s in (-1, 1): sculpt(lambda p: chain(p, [((s*.6, .1, 1.35), .2), ((s*.95, .05, 1.75), .15), ((s*.95, -.05, 2.15), .04)], .05), (s*.8-.6, -.5, 1), (s*.8+.6, .6, 2.4), .04, lambda p: mixc(hx(0xE0D0A8), hx(0x6A5030), ss(1.8, 2.2, p[:, 2])), 'gloss', hp); sculpt(lambda p: smax(ell((p-V(s*1.55, .1, .85))@ry(s*.35), (0, 0, 0), (.58, .16, .32)), -ell((p-V(s*1.55, -.08, .85))@ry(s*.35), (0, 0, 0), (.42, .14, .2)), .04), (s*1.55-.8, -.3, .2), (s*1.55+.8, .5, 1.5), .035, lambda p: mixc(hx(0xEDE8E0), hx(0xE8A8A8), (p[:, 1] < .02)*.8), 'cloth', hp)
    e = empty('gl', (0, -3.15, .35), R['arms'][1]); ball((0, 0, 0), .01, hx(0xffffff), 'gloss', e, 8); m = None; sculpt(lambda p: smax(np.hypot(p[:, 0], p[:, 1])-(.44+.07*p[:, 2]), np.abs(p[:, 2]+.1)-.58, .04), (-.7, -.7, -.9), (.7, .7, .7), .04, hx(0xFBF8F0), 'gloss', e); sculpt(lambda p: smax(np.abs(np.hypot(p[:, 0], p[:, 1])-(.5+.07*p[:, 2]))-.03, np.abs(p[:, 2])-.78, .02), (-.8, -.8, -.9), (.8, .8, .9), .035, hx(0xffffff), 'glass', e); tube([(.1, 0, -.2), (.25, .1, 1.5)], .07, hx(0xD03040), 'gloss', e, 10, 1); return R
@foe
def z_ghost():
    R = human(dict(skin=0xB0B8C8, cloth=cloth(0xE8E6E0), seed=13)); [setattr(o, 'hide_render', True) for o in R['hp'].children_recursive]; R['m0'] = empty('x', par=R['hp']); R['m1'] = empty('x', par=R['hp']); tb = R['tb']
    def d(p):
        a = np.arctan2(p[:, 0], -p[:, 1]); arm = np.minimum(cap(p, (1.0, 0, 4.7), (1.15, -2.9, 4.6), .6, .42), cap(p, (-1.0, 0, 4.7), (-1.1, -2.9, 4.6), .6, .42)); q = smin(ell(p, (0, -.15, 7.0), (1.48, 1.55, 1.55)), cap(p, (0, 0, 5.2), (0, .1, .9), 1.25, 1.75), .8); q = smin(q, arm, .7)
        dr = np.minimum(box(p, (1.15, -2.1, 3.9), (.16, 1.0, .9), .12), box(p, (-1.1, -2.1, 3.9), (.16, 1.0, .9), .12)); q = smin(q, dr-.04*np.sin(p[:, 1]*9), .5); q = q-(.17*np.sin(a*8+np.sin(p[:, 2]*.9)*1.1)*ss(6.2, 1.2, p[:, 2])+.07*fbm(p*V(1, 1, .5), 1.2)); q = smax(q, .75+.22*np.sin(a*5)+.1*nz(p, 2)-p[:, 2], .06); return smax(q, -ell(p, (0, 0, .4), (1.45, 1.45, 1.0)), .05)
    s2 = hx(0xECEAE4); hol = lambda p: np.minimum(ell(p, (-.52, -1.55, 7.05), (.34, .6, .42)), ell(p, (.52, -1.55, 7.05), (.34, .6, .42))); mo = lambda p: ell(p, (0, -1.6, 6.1), (.24, .5, .3))
    sculpt(lambda p: smax(d(p), -np.minimum(hol(p), mo(p)), .05), (-2.5, -3.8, .4), (2.5, 2.3, 8.8), .065, lambda p: mixc(mixc(s2, s2*V(.68, .64, .58), ss(0, .8, fbm(p, .9))*.7+.6*ss(2, .8, p[:, 2])), hx(0x120C18), np.maximum(1-ss(-.02, .09, hol(p)), 1-ss(-.02, .09, mo(p)))), 'cloth', tb)
    for s in (-1, 1): eye((s*.52, -1.2, 7.02), .27, hx(0xE0B030), tb, (0, -1, -.05), .2, .4)
    bow(tb, (.1, -.2, 8.75), .95, 0xC83A52); R['armh'] = [setattr(c, 'hide_render', True) for m in R['arms'] for c in m.children_recursive]; return R
@foe
def z_music():
    R = human(dict(skin=0x8094C6, cloth=cloth(0x9A6AB0, 0xE4CCF0, 'hstripe'), seed=14, nose=.85, iris=0x7A4AC0)); hp = R['hp']; hc = hx(0x8A2E5A); N = 4200; q, n = onball(N, (0, .14, .33), (1.02, 1.13, 1.03), -.35, 1); k = ~((n[:, 1] < -.35) & (q[:, 2] < .92)) & (q[:, 2] > -.35); q = q[k]; T = V(0, .35, 1.55); t = np.linspace(0, 1, 7)[None, :, None]; P = q[:, None]*(1-t)+T*t; c = V(0, .14, .33); dd = P-c; l = np.linalg.norm(dd, axis=2, keepdims=True); P = c+dd/l*np.maximum(l, 1.08+.05*np.sin(t*pi)); hair(P, .02, hc, hp, .3, .8)
    q, n = onball(1500, (0, .35, 1.85), (.56, .56, .5)); u = np.cross(n, V(0, .3, 1)); hair(np.stack([q-u*.3, q+n*.05, q+u*.3], 1), .022, hc, hp, .3, .8); ball((0, .35, 1.85), (.53, .53, .47), hc*.5, 'satin', hp); e = empty('bx', (0, -2.75, 4.05), R['tb']); R['armup'] = -.12
    sculpt(lambda p: box(p, (0, 0, 0), (1.05, .75, .55), .08), (-1.3, -1, -.8), (1.3, 1, .8), .045, hx(0x7A3A1E), 'wood', e); sculpt(lambda p: np.minimum(box(p, (0, 0, .55), (1.12, .82, .07), .04), box(p, (0, 0, -.55), (1.12, .82, .08), .04)), (-1.3, -1, -.8), (1.3, 1, .8), .04, hx(0xD0A040), 'metal', e); cr = empty('cr', (1.1, 0, 0), e); tube([(0, 0, 0), (.3, 0, 0), (.3, 0, .6), (.6, 0, .6)], .06, hx(0xD0A040), 'metal', cr, 8, 1); ball((.7, 0, .6), .15, hx(0xB82838), 'gloss', cr, 14)
    d = empty('dn', (0, 0, .62), e); sculpt(lambda p: smax(np.hypot(p[:, 0], p[:, 1])-.62*np.clip(1-p[:, 2]/.85, 0, 1)-.07-.05*np.sin(np.arctan2(p[:, 1], p[:, 0])*9), -p[:, 2], .03)*.7, (-.9, -.9, -.1), (.9, .9, 1.1), .04, hx(0xF2A8C0), 'satin', d); ball((0, 0, 1.0), .18, hx(0xF0D0B8), 'skin', d, 16); ball((0, .04, 1.1), .18, hx(0x6A3018), 'satin', d, 16); tube([(-.05, 0, .7), (-.4, 0, 1.1), (-.1, 0, 1.45), (.3, 0, 1.15), (.05, 0, .7)], .045, hx(0xF0D0B8), 'skin', d, 8); R['anim'] = lambda f, eat: (setattr(cr, 'rotation_euler', (f*TAU, 0, 0)), setattr(d, 'rotation_euler', (0, 0, f*TAU))); return R
def sub(R, par, loc, k): R['root'].parent = par; R['root'].location = loc; R['root'].scale = (k, k, k); return R
def wood(par, a, b, r, c=0x9A6434): return tube([a, b], r, hx(c), 'wood', par, 16, 1)
@foe
def z_twins():
    W = empty('W'); T = {'root': W, 'yaw': -34, 'legs': [], 'arms': []}
    for x in (-1.9, 1.9):
        for y in (-1.5, 1.7): sculpt(lambda p: np.minimum(box(p, (x, y, 4.1), (.17, .17, 4.0), .06), ell(p, (x, y, 8.35), .3)), (x-.5, y-.5, 0), (x+.5, y+.5, 8.8), .055, hx(0x8E5A2E), 'wood', W)
        for z in (1.1, 4.5, 7.3): sculpt(lambda p: box(p, (x, .1, z), (.1, 1.6, .2), .05), (x-.3, -1.7, z-.4), (x+.3, 1.9, z+.4), .05, hx(0xA06A38), 'wood', W)
    for z in (4.5,): sculpt(lambda p: box(p, (0, .1, z+.25), (1.85, 1.6, .3), .14)-.03*fbm(p, 1), (-2.1, -1.8, z-.3), (2.1, 2, z+.8), .055, cloth(0xE4E0D6, 0x8AA6CC, 'stripe', .4), 'cloth', W); sculpt(lambda p: box(p, (0, -1.5, z), (1.9, .1, .2), .05), (-2.1, -1.8, z-.4), (2.1, -1.2, z+.4), .05, hx(0xA06A38), 'wood', W)
    for i in range(4): wood(W, (2.15, -.5, .9+i*.95), (2.15, .7, .9+i*.95), .09)
    A = human(dict(skin=0xB88E76, cloth=cloth(0xD0A040, 0xF4E0B0, 'dots'), seed=15, legs=False, hs=1.5)); nightcap(A['hp'], cloth(0xB8302C, 0xF0D080, 'star', .2), tall=.8); sub(A, W, (0, -.1, 3.75), .56); B = human(dict(skin=0x6EA692, cloth=cloth(0x3A7A8A, 0xC8E4E0, 'stripe'), seed=16, hs=1.5)); q, n = onball(1500, (0, .15, .45), (1.05, 1.15, 1.02), .0, 1); k = ~((n[:, 1] < -.5) & (q[:, 2] < 1.0)); fur(q[k], n[k]+V(0, 0, .2), .55, .024, hx(0xB8581E), B['hp'], .1, .45, 7); sub(B, W, (0, -.5, 0), .5)
    A['yaw'] = B['yaw'] = 0; T['anim'] = lambda f, eat: (pose(A, (f+.3) % 1, eat), pose(B, f, eat)); return T
@foe
def z_bed():
    W = empty('W'); T = {'root': W, 'yaw': -52, 'legs': [], 'arms': []}; wh = []
    for y, h in ((-3.2, 2.9), (3.2, 4.3)):
        for x in (-1.6, 1.6): sculpt(lambda p: np.minimum(box(p, (x, y, h/2+.5), (.16, .16, h/2), .05), ell(p, (x, y, h+.75), .3)), (x-.5, y-.5, .2), (x+.5, y+.5, h+1.2), .055, hx(0x8E5A2E), 'wood', W)
        sculpt(lambda p: smax(box(p, (0, y, h*.62+.3), (1.55, .1, h*.34), .05), -1+0*p[:, 0], .01), (-1.8, y-.3, .5), (1.8, y+.3, h+.9), .055, hx(0xA06A38), 'wood', W)
    sculpt(lambda p: np.minimum(box(p, (1.55, 0, 1.35), (.1, 3.2, .25), .05), box(p, (-1.55, 0, 1.35), (.1, 3.2, .25), .05)), (-1.8, -3.4, 1), (1.8, 3.4, 1.8), .06, hx(0xA06A38), 'wood', W); sculpt(lambda p: box(p, (0, 0, 1.85), (1.5, 3.05, .4), .2)-.03*fbm(p, 1), (-1.8, -3.3, 1.2), (1.8, 3.3, 2.5), .06, hx(0xE8E2D6), 'cloth', W)
    def qu(p): return box(p, (0, -1.1, 2.15), (1.72, 1.95, .55), .35)-.1*np.abs(np.sin(p[:, 0]*3))**.5*.7-.1*np.abs(np.sin(p[:, 1]*3))**.5*.7-.09*fbm(p, .9)+.0
    def qc(p): return mixc(hx(0x4A78B8), hx(0xE8EEF4), ((np.floor(p[:, 0]*3/pi)+np.floor(p[:, 1]*3/pi)) % 2)*1.0)*(1-.3*ss(0, .8, fbm(p, 1.1)))[:, None]
    sculpt(qu, (-2.1, -3.4, 1.2), (2.1, 1.1, 3.1), .06, qc, 'cloth', W); sculpt(lambda p: ell(p, (0, 2.5, 2.75), (1.35, .55, .75), rx(-.4))-.05*fbm(p, 1), (-1.7, 1.7, 1.8), (1.7, 3.4, 3.8), .06, hx(0xF2EEE6), 'cloth', W)
    for x in (-1.6, 1.6):
        for y in (-3.0, 3.0):
            e = empty('wh', (x, y, .55), W); wh.append(e); m = ry(pi/2); sculpt(lambda p: tor(p, (0, 0, 0), .42, .13, m), (-.3, -.7, -.7), (.3, .7, .7), .035, hx(0x201C22), 'satin', e); [tube([(0, -.4*cos(a), -.4*sin(a)), (0, .4*cos(a), .4*sin(a))], .04, hx(0xC8B070), 'metal', e, 8, 1) for a in (0, pi/3, 2*pi/3)]; ball((0, 0, 0), .12, hx(0xC8B070), 'metal', e, 12)
    A = human(dict(skin=0x92A870, cloth=cloth(0xB86A34, 0xF0D0A0, 'stripe'), seed=17, legs=False, ops=(12, 24))); nightcap(A['hp'], cloth(0x1E6A54, 0xF0D890, 'star', .2)); sub(A, W, (0, 1.0, .9), .84); A['yaw'] = 0
    T['anim'] = lambda f, eat: (pose(A, f, eat), [setattr(e, 'rotation_euler', (-f*TAU/3*2, 0, 0)) for e in wh]); T['scale'] = .86; return T
@foe
def z_boss():
    R = human(dict(skin=0x6E9A80, cloth=cloth(0x6A4A96, 0xC8A8E8, 'star', .6), seed=18, fat=1.15, hs=1.5, nose=1.35, old=1, ops=(20, 30))); hp = R['hp']; nightcap(hp, cloth(0x9E2228, 0xF0D080, 'plain', .2)); sculpt(lambda p: np.minimum(smax(np.abs(np.hypot(p[:, 0], p[:, 1]-.1)-1.28)-.05, np.abs(p[:, 2]-1.0)-.16, .03), np.minimum.reduce([cap(p, (1.28*sin(a), .1-1.28*cos(a), 1.1), (1.36*sin(a), .1-1.36*cos(a), 1.6), .17, .03) for a in np.arange(7)*TAU/7])), (-1.6, -1.5, .7), (1.6, 1.7, 1.8), .04, hx(0xE8B030), 'metal', hp); [ball((1.33*sin(a), .1-1.33*cos(a), 1.02), .1, hx(0xC8203A) if i % 2 else hx(0x2A6AD0), 'gloss', hp, 14) for i, a in enumerate(np.arange(14)*TAU/14)]
    tb = R['tb']
    def bib(u, v): x = (u-.5)*2.5*(.55+.45*np.sin(np.clip(v, .0, 1)*pi*.55)); z = 4.75-v*2.6; return x, -1.72-.75*np.sin(np.clip(v*.85+.05, 0, 1)*pi*.75)+.3*x*x*.6, z
    surf(bib, 26, 26, lambda u, v: mixc(mixc(hx(0xEFEAE0), hx(0x9A4A38), ss(.25, .6, nz(np.stack([u*5, v*5, u*0], 1)))*.6), hx(0xB83038), ((np.abs(u-.5) > .44) | (v > .93))*1.0), 'cloth', tb, .06); ball((0, -2.52, 3.3), (.34, .08, .36), hx(0xC02A2E), 'satin', tb); leaf(.4, .12, hx(0x2C6420), hx(0x6FA834), tb, rx(-1.2)@rz(.6), (0, -2.55, 3.65), vein=False)
    e = empty('fk', (0, -3.1, 0), R['arms'][0]); tube([(0, 0, -2.3), (0, 0, 1.6)], [.15, .11], hx(0xC4C8D0), 'metal', e, 12, 1); sculpt(lambda p: np.minimum(smin(box(p, (0, 0, 1.75), (.5, .07, .14), .06), cap(p, (0, 0, 1.3), (0, 0, 1.7), .12), .2), np.minimum.reduce([cap(p, (x, 0, 1.8), (x, 0, 2.75), .085, .05) for x in (-.45, -.15, .15, .45)])), (-.8, -.4, 1.1), (.8, .4, 3), .035, hx(0xC4C8D0), 'metal', e); e.rotation_euler = (.1, 0, .5)
    R['scale'] = .93; return R
@foe
def z_duke():
    R = human(dict(skin=0xA8A4C0, cloth=cloth(0x2A2A5E, 0xD8B860, 'stripe', .3), seed=19, fat=.25, ops=(54, 58), red=1.2, iris=0xB02030, pup=.24, nose=1.45, old=1, tilt=1, brow=0x181020)); hp = R['hp']; tb = R['tb']
    N = 2400; q, n = onball(N, (0, .15, .3), (1.02, 1.13, 1.03), -.5, .75); k = (q[:, 1] > -.35) | ((q[:, 1] > -.6) & (q[:, 2] > .2)); fur(q[k], n[k]*.4+V(0, .2, -1), .75, .018, hx(0x282030), hp, .2, .12, 7, .35)
    sculpt(lambda p: smin(smax(np.hypot(p[:, 0], p[:, 1]-.12)-(1.0+.1*(p[:, 2]-1)**2*.6), np.abs(p[:, 2]-1.75)-.95, .05), smax(np.hypot(p[:, 0], p[:, 1]-.12)-1.65, np.abs(p[:, 2]-.82-.13*np.abs(p[:, 0])**2*.5)-.06, .04), .08), (-1.9, -1.8, .5), (1.9, 2, 3.0), .05, hx(0x1C1830), 'satin', hp); sculpt(lambda p: smax(np.abs(np.hypot(p[:, 0], p[:, 1]-.12)-1.04)-.05, np.abs(p[:, 2]-1.12)-.18, .03), (-1.3, -1.3, .8), (1.3, 1.5, 1.5), .04, hx(0xC89A30), 'satin', hp)
    def cape(u, v): a = (u-.5)*4.1+pi; r = 1.35+1.15*v+.16*np.sin(u*34)*v; return np.sin(a)*r, -np.cos(a)*r*.95, 5.35-4.7*v+.12*np.sin(u*17)*v
    surf(cape, 90, 30, lambda u, v: mixc(hx(0x241A48), hx(0x6A1A34), ss(.55, .9, nz(np.stack([u*9, v*3, u*0], 1)))*.5), 'satin', tb, .08)
    for s in (-1, 1): surf(lambda u, v: (s*(.3+1.05*u), -.95+1.5*u*u-.1*v, 5.0+1.35*v*np.sin(u*pi*.62+.35)+.2*u), 14, 10, hx(0x7A1A30), 'satin', tb, .07)
    ball((0, -1.15, 4.75), (.2, .1, .24), hx(0xB81830), 'gloss', tb); e = empty('st', (0, -3.1, 0), R['arms'][0]); tube([(0, 0, -3.9), (0, 0, 2.6)], .1, hx(0x3A2418), 'wood', e, 12, 1); sculpt(lambda p: smax(ell(p, (0, 0, 3.3), (.85, .2, .85)), -ell(p, (-.42, 0, 3.5), (.68, .6, .68)), .05), (-1.1, -.4, 2.2), (1.1, .4, 4.3), .04, hx(0xE8C050), 'metal', e); ball((-.3, 0, 3.5), .2, hx(0xA8D8FF), 'glow', e, 16); R['scale'] = .93; return R
def build(k):
    reset(); R = Z[k](); s = R.get('scale', 1.0)*.98; R['root'].scale = (s, s, s); R['root'].location.z = R.get('lift', 0)*s; return R
