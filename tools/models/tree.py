import os
from plant import *
def tree(n):
    reset(); R = rig(24); b = R['b']
    def base(p):
        a = np.arctan2(p[:, 1], p[:, 0]); z = p[:, 2]; r = np.hypot(p[:, 0], p[:, 1]); w = 1.12+.75*np.exp(-z/.55)*(1+.35*np.cos(a*5+.6))+.25*ss(3, 4.4, z); return smax((r-w)*.8, np.abs(z-2.2)-2.3, .1)-.05*np.sin(a*14+2*fbm(p, .7))-.05*fbm(p, 1.6)
    face(R, b, base, (-2.6, -2.6, -.15), (2.6, 2.6, 4.7), .055, lambda p: mixc(mixc(hx(0x6A4020), hx(0x9A6A3A), .5+.5*fbm(p*V(3, 3, .7), .9)), hx(0xC8986A), .55*np.exp(-ln((p-V(0, -1.2, 2.3))/V(.95, .8, .9))**4)), 'bark', dict(z=2.75, gap=.48, r=.34, md=.85, mw=.4, iris=0x5A3A1A, nose=.15, op=27 if n >= 5 else 8, tilt=4 if n >= 5 else -14, smile=1.2 if n >= 5 else -1.1, blush=.3))
    C = V(0, .1, 6.1); rad3 = (2.75, 2.4, 2.1); ball(C, (2.1, 1.8, 1.55), hx(0x17401A), 'leaf', b); sets = [((0x1F5A1C), (0x58982E), 420, 1.0), ((0x17481A), (0x35701F), 260, .86)]
    for c1, c2, N, k in sets: lf = leaf(1.05, .36, hx(c1), hx(c2), b, rx(-.45), curl=.5, nu=12, nv=7); q, m = fib(N, C, tuple(np.array(rad3)*k)); bump = 1+.13*np.sin(q[:, 0]*2.3)*np.cos(q[:, 2]*2.1); scatter(lf, (C+(q-C)*bump[:, None]), m+V(0, -.15, .25), 1.0, True, b)
    P = [(-1.2, -1.95, 6.9), (1.1, -2.1, 6.8), (0, -2.35, 5.9), (-2.1, -1.4, 5.7), (2.1, -1.5, 5.6), (-.2, -1.6, 7.8), (-1.15, -2.1, 4.95), (1.2, -2.15, 4.9), (2.0, -1.1, 7.2), (-2.2, -.9, 7.0)][:n]
    for i, c in enumerate(P):
        c = V(*c); ap = lambda p: smax(ell(p, c, (.56, .54, .5))-.02*np.cos(np.arctan2(p[:, 1]-c[1], p[:, 0]-c[0])*5), -ell(p, c+V(0, 0, .58), (.2, .2, .18)), .15); sculpt(ap, c-.8, c+.8, .045, lambda p: mixc(mixc(hx(0xB8141C), hx(0xE8482A), .5+.6*fbm(p, 1.5, i)), hx(0xF0C050), .55*ss(.15, .7, fbm(p*V(3, 3, .5), 1.4, i+3))), 'fruit', b); tube([tuple(c+V(0, 0, .35)), tuple(c+V(.08, .05, .75))], .05, hx(0x4A3018), 'bark', b, 8, 1); leaf(.5, .18, G1, G2, b, rx(.5)@rz(1.2)@rx(-.3), c+V(.08, 0, .65), nu=10, nv=7)
    return R
if __name__ == '__main__':
    import sys
    for n in map(int, sys.argv[1:]):
        R = tree(n); ppose(R, 0); render(f'out/tree{n}x0.png', 416, 22)
