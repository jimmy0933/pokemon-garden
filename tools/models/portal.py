from plant import *
def portal():
    reset(); R = rig(0); b = R['b']; C = V(0, 0, 2.95)
    def d(p):
        a = np.arctan2(p[:, 2]-C[2], p[:, 0]/.62*1.0); r = np.hypot(p[:, 0]/.64, p[:, 2]-C[2]); ring = np.hypot((r-3.45)*.8, p[:, 1]*.62)-.5; st = np.abs(((a/TAU*17) % 1)-.5)*TAU*3.3/17; q = smax(ring, .05-st, .1)
        q = smin(q, smax(ring+.1, 0*ring-1, .02), .05); base = np.minimum(box(p, (0, .05, .22), (2.5, 1.0, .22), .1), box(p, (0, .05, .6), (2.0, .8, .2), .1)); base = smax(base, -(r-3.12)*.8, .05); return smin(q, base, .12)-.07*fbm(p, 1.3, 2, 4)
    def c(p): n = ss(.1, .8, fbm(p, 1.2, 5)); return mixc(mixc(hx(0x5A4A86), hx(0x9684C4), .5+.6*fbm(p, .8)), hx(0x4E7A3A), n*ss(3.5, .5, p[:, 2])*.9)
    sculpt(d, (-3.2, -1.3, -.05), (3.2, 1.3, 7.3), .045, c, 'clay', b)
    for a, k in ((pi/2, 1.35), (pi*.24, .8), (pi*.76, .8), (-.12, .75), (pi+.12, .75)):
        p0 = V(cos(a)*3.45*.64, -.72, C[2]+sin(a)*3.45); s = .42*k
        def star3(p): q = p-p0; t = np.arctan2(q[:, 0], q[:, 2]); r = np.hypot(q[:, 0], q[:, 2]); m = (t/TAU*5+.5) % 1-.5; R0 = s*(1.15-1.25*np.abs(m)*2*.55); return smax((r-R0)*.6, np.abs(q[:, 1])-.24*(1-r/(s*1.3)), .03)
        sculpt(star3, p0-s*1.6, p0+s*1.6, .03, hx(0xF0B838), 'metal', b)
    for x, h, r, cc in ((-2.2, 1.5, .28, 0x9A6AF0), (-2.6, .95, .2, 0x6AA0FF), (2.3, 1.3, .27, 0x6AA0FF), (2.7, .8, .19, 0xE07AD8)):
        m = ry(x*.12); sculpt(lambda p: np.max(np.stack([np.cos(k*TAU/6)*((p-V(x, -.6, .2))@m)[:, 0]+np.sin(k*TAU/6)*((p-V(x, -.6, .2))@m)[:, 1]+np.maximum(0, ((p-V(x, -.6, .2))@m)[:, 2]-h*.7)*.7-r for k in range(6)]+[-((p-V(x, -.6, .2))@m)[:, 2]-.2], 0), 0), (x-.9, -1.3, 0), (x+.9, .2, h+.9), .03, hx(cc), 'gloss', b)
    return R
if __name__ == '__main__': R = portal(); render('out/portalx0.png', 416, 26)
