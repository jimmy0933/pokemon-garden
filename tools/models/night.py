# 花園夜景：標題與選單的背景。3D 場景加上天空（星星、銀河、月亮、雲）合成。
import sys, time
from props import *
from PIL import Image
DAY = len(sys.argv) > 3; OUT = 'day' if DAY else 'fg'; Q = float(sys.argv[1]); SPP = int(sys.argv[2]); reset(); s = bpy.context.scene; s.render.threads = 4
for o in list(s.objects):
    if o.type == 'LIGHT': bpy.data.objects.remove(o)
def put(k, x, y, sc, rot=0.0, z=None):
    """把道具搬進場景。"""
    b = set(s.objects); P[k](); e = empty(k, (x, y, hill(V(x), V(y))[0] if z is None else z)); e.rotation_euler = (0, 0, rot); e.scale = (sc,)*3
    for o in set(s.objects)-b-{e}:
        if o.parent is None: o.parent = e
        if o.type == 'LIGHT': o.data.energy *= sc*sc*3.5
    return e
def copy(e, x, y, sc, rot):
    def go(o, p):
        c = o.copy(); s.collection.objects.link(c); c.parent = p
        for k in o.children: go(k, c)
        return c
    c = go(e, None); c.location = (x, y, hill(V(x), V(y))[0]); c.scale = (sc,)*3; c.rotation_euler = (0, 0, rot)
def hill(x, y):
    x = np.asarray(x, F); y = np.asarray(y, F); p = P3(x, y); z = .5*nz(p, .07)+.25*nz(p, .2)+4*ss(45, 100, y)*(1+.8*np.sin(x*.045+1)); z += 17*ss(95, 190, y)*(.75+.45*np.sin(x*.026+2.2)+.2*np.sin(x*.07)); return (z+34*ss(190, 400, y)*(.7+.35*np.sin(x*.012+.6)+.18*np.sin(x*.031)+.1*nz(p, .03))).astype(F)
ny, nx = 420, 360; ys = np.concatenate([np.linspace(-4, 60, 200), np.linspace(60.5, 420, ny-200)]).astype(F); X = np.stack([np.linspace(-1, 1, nx)*(28+y*.72) for y in ys+8]).astype(F); Y = np.repeat(ys[:, None], nx, 1); x, y = X.ravel(), Y.ravel(); i = np.arange(ny*nx).reshape(ny, nx); pth = lambda x, y: np.abs(x-(13.5-(30-y)*.42+1.6*np.sin(y*.22)))/(1.5+.015*y)
pc = pth(x, y); c = mixc(H(0x35602C), H(0x5A8A3A), .5+fbm(P3(x, y), .1)); c = mixc(mixc(H(0xA08868), H(0x6A5440), .5+fbm(P3(x, y), .8)), c, np.maximum(ss(.75, 1.05, pc), ss(33, 35, y))); c = mixc(c, H(0x2A4A44), ss(60, 200, y)); obj(P3(x, y, hill(x, y)), np.stack([i[:-1, :-1], i[:-1, 1:], i[1:, 1:], i[1:, :-1]], -1).reshape(-1, 4), c, 'clay')
R = np.random.default_rng(4)
def lawn(n, y0, y1, h, r, c):
    y = y0+(y1-y0)*R.random(n)**1.5; x = R.uniform(-1, 1, n)*(26+y*.66); k = pth(x.astype(F), y.astype(F)) > 1; x, y = x[k], y[k]; n = len(x); z = hill(x, y); l = h*(1+y/45)*R.uniform(.5, 1.2, n); a = R.uniform(0, TAU, n); b = R.uniform(.1, .6, n); t = np.linspace(0, 1, 5)[None]; grassobj(np.stack([x[:, None]+(np.cos(a)*b*l)[:, None]*t**1.8, y[:, None]+(np.sin(a)*b*l)[:, None]*t**1.8, z[:, None]+l[:, None]*t], -1), r*(1+y/45), H(c)*.55, H(c)*1.5, None)
g = min(1, Q+.25); lawn(int(210000*g), -3, 62, .55, .032/g**.5, 0x5E9A40); lawn(int(60000*g), -3, 62, .8, .03/g**.5, 0x7AB04A)
# 籬笆
fx = np.arange(-46, 47, 1.5); fx = fx[np.abs(fx-7.2) > 2.2]; e = empty('f'); sb((0, 0, 1.25), (.42, .1, 1.35), lambda p: wood(0xD8C8B8)(p), 'bark', .05, None, .05, e); sculpt(lambda p: smax(box(p, (0, 0, 2.6), (.3, .1, .3), .04, ry(pi/4)), 2.5-p[:, 2], .03), (-.6, -.2, 2.4), (.6, .2, 3.2), .045, H(0xD0C0B0), 'bark', e); [copy(e, float(x), 15.2, 1, 0) for x in fx]; s.view_layers.update()
for a, b in ((-47, 4.6), (9.6, 47)): [tube([(x, 15.45, float(hill(V(x), V(15.4))[0])+z) for x in np.linspace(a, b, 40)], .14, H(0xB8A898), 'bark', None, 8, 1) for z in (.9, 2.0)]
for o in [e]+list(e.children): o.hide_render = True
# 小屋
h = empty('h', (17.5, 37, float(hill(V(17.5), V(36))[0])-.2)); pl = lambda p: H(0xD8C8B0)*(1+.2*fbm(p, 1.5))[:, None]; sb((0, 0, 3), (5.2, 3.6, 3), pl, 'clay', .05, None, .09, h); sculpt(lambda p: smax(np.abs(p[:, 0])*.86+(p[:, 2]-6)*.8-4.3, smax(np.abs(p[:, 1])-3.6, 5.8-p[:, 2], .02), .02), (-5.6, -3.8, 5.7), (5.6, 3.8, 11.8), .09, pl, 'clay', h)
for sd in (-1, 1):
    m = ry(sd*.82)
    for r in range(9): q = .35+r*.9; [sb((sd*q*cos(.82), -4.2+j*.95+(r % 2)*.45, 11.7-q*sin(.82)), (.56, .46, .09), H(0x8A4038)*R.uniform(.7, 1.25), 'bark', .04, m, .07, h) for j in range(9)]
sb((3, 1, 10.5), (.65, .65, 2), H(0x8A5A4A), 'bark', .05, None, .07, h); DW = wood(0x6A4028); sb((0, -3.65, 1.75), (1.05, .12, 1.75), DW, 'bark', .05, None, .05, h); [sb((x, -3.7, z), (.16, .2, hh), DW, 'bark', .04, None, .05, h) for x, z, hh in ((-5.1, 3, 3), (5.1, 3, 3))]; sb((0, -3.7, 6), (5.3, .2, .17), DW, 'bark', .04, None, .06, h)
for x, z, w in ((-3, 3.3, .95), (3, 3.3, .95), (0, 7.9, .8)):
    sb((x, -3.62, z), (w, .06, w), H(0xFFB848), 'glow', .02, None, .05, h); [sb((x+a*w, -3.72, z), (.1, .13, w+.1), DW, 'bark', .03, None, .05, h) for a in (-1, 0, 1)]; [sb((x, -3.72, z+a*w), (w+.1, .13, .1), DW, 'bark', .03, None, .05, h) for a in (-1, 0, 1)]; l = lit((17.5+x, 31.5, z), 210, (1, .62, .25), .6)
# 樹、路燈、花叢
P['maple'] = lambda: tree_((0xC83A1E, 0xE0701E, 0xE8A030), L=.42, W=.2, n=6500); P['sakura'] = lambda: tree_((0xF4A8C4, 0xFBD0DE, 0xFFE8EE), 0x5A3E38, 'petal', .3, .17, 9000)
T1 = put('maple', 29.5, 30, 2.0, .4); S1 = put('sakura', -27, 27, 1.9, 1.1); copy(S1, 36, 48, 1.9, 2); copy(T1, -40, 46, 2, 1); copy(S1, -8, 56, 1.5, 2.5); L1 = put('lamp', 3.9, 14, .78); L2 = put('lamp', -18.5, 9, .78); put('lamp', 23.8, 8.5, .8)
B1 = put('bush', 24.5, 13, .9); [copy(B1, x, y, k, r) for x, y, k, r in ((-22, 13, 1, 1), (-10, 12.6, .7, 2), (-32, 17, 1.2, .5), (30, 12, 1.1, 2), (9.5, 32, 1, .4), (27, 33, 1.1, 1.4), (-1, 32, 1.1, 2))]; put('tulip', -14.5, 11, .5); put('tulip', 15.5, 11.5, .55, .3); put('lavrow', 19.8, 11.5, .62); put('lavrow', -26, 9.5, .62); put('shroom', -20.5, 7, .3); put('rock', 11, 11.8, .42)
for c_, n, sd in ((0xF6F2EA, 130, 1), (0xF0A8C0, 110, 2), (0xB8A0F0, 110, 3)):
    q = rnd(n, (-34, 34, 0, 14), sd); q = q[pth(q[:, 0].astype(F), q[:, 1].astype(F)) > 1.2]; place(daisy(c_, st=1.1), q, .72, .2, hill)
# 遠方的樹林
pine_ = put('pine', 0, 500, 1); [setattr(o, 'hide_render', o.data is not None and len(o.data.vertices if o.type == 'MESH' else []) < 200) for o in pine_.children]
tc = lambda c: (lambda d: H(c)*(1+.5*nz(d, 5))[:, None]); RT = empty('rt', (0, 500, 0)); sculpt(lambda p: ell(p, (0, 0, 5), (3.1, 3, 3.3))-.9*fbm(p, .8)-.3*fbm(p, 2.3), (-4.5, -4.5, .8), (4.5, 4.5, 9.8), .17, lambda p: H(0x2E5A3A)*(1+.5*fbm(p, 1.6))[:, None], 'clay', RT); tube([(0, 0, 0), (0, 0, 3)], .5, H(0x4A3830), 'bark', RT); CT = empty('ct', (0, 500, 0)); sculpt(lambda p: smax(np.hypot(p[:, 0], p[:, 1])-(11-p[:, 2])*.28-.5*np.abs(((p[:, 2]/1.6) % 1)-.5)-.35*fbm(p, 1.6), 1-p[:, 2], .1), (-4, -4, .8), (4, 4, 11.2), .15, lambda p: H(0x20483A)*(1+.5*fbm(p, 1.9))[:, None], 'clay', CT)
for _ in range(900):
    y = 62+360*R.random()**1.3; x = R.uniform(-1, 1)*(30+y*.66)
    if nz(P3(V(x), V(y)), .035, 5)[0] > -.18: copy(RT if R.random() < .6 else CT, x, y, R.uniform(.6, 1.15)*(1+y/420), R.uniform(0, 6))
# 燈光：月亮從右後上方，紫藍色天光
from mathutils import Vector
def sun(v, e, c, a): l = bpy.data.lights.new('s', 'SUN'); l.energy = e; l.color = c; l.angle = rad(a); o = bpy.data.objects.new('s', l); s.collection.objects.link(o); o.rotation_euler = Vector(v).to_track_quat('Z', 'Y').to_euler()
sun((.62, .45, .6), 2.6, (.66, .76, 1), 3); sun((-.5, -.7, .5), .55, (.85, .72, 1), 25); b = s.world.node_tree.nodes['Background']; b.inputs[0].default_value = (.30, .30, .72, 1); b.inputs[1].default_value = .55
if DAY:
    [bpy.data.objects.remove(o) for o in list(s.objects) if o.type == 'LIGHT']; sun((-.55, -.35, .62), 3.6, (1, .9, .74), 4); sun((.7, .3, .5), .6, (.7, .85, 1), 25); b.inputs[0].default_value = (.5, .68, 1, 1); b.inputs[1].default_value = .8
cam = s.camera; cam.data.type = 'PERSP'; cam.data.lens = 32; cam.data.clip_end = 2000; cam.location = (0, -34, 5.5); cam.rotation_euler = (pi/2+rad(5), 0, 0); W_, H_ = int(1380*Q), int(600*Q); s.render.resolution_x = W_; s.render.resolution_y = H_; s.render.filepath = f'nt/{OUT}.png'; s.cycles.samples = SPP; s.view_settings.exposure = .55; t = time.time(); bpy.ops.render.render(write_still=True); print('OK fg', time.time()-t)
# 距離圖，做霧氣
m = bpy.data.materials.new('d'); m.use_nodes = True; n = m.node_tree; o = n.nodes['Material Output']; cd = n.nodes.new('ShaderNodeCameraData'); mu = n.nodes.new('ShaderNodeMath'); mu.operation = 'DIVIDE'; mu.inputs[1].default_value = 460; em = n.nodes.new('ShaderNodeEmission'); n.links.new(cd.outputs['View Distance'], mu.inputs[0]); n.links.new(mu.outputs[0], em.inputs[0]); n.links.new(em.outputs[0], o.inputs[0]); s.view_layers[0].material_override = m; s.view_settings.view_transform = 'Raw'; s.view_settings.look = 'None'; s.view_settings.exposure = 0; s.cycles.samples = 4; s.cycles.use_denoising = False; s.render.filepath = 'nt/dd.png' if DAY else 'nt/d.png'; bpy.ops.render.render(write_still=True); print('OK d')
