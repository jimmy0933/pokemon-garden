# 戰場地面：地形用高度圖，草是一根一根的毛髮曲線。1 單位 = 遊戲 10 單位，俯角 55 度。
from plant import *
from mathutils import Vector
from scipy.spatial import cKDTree
PH = rad(55); SP, CP = sin(PH), cos(PH)
def setup(wu, hu, px, cx=0.0, cy=0.0, threads=4):
    """wu×hu：畫面涵蓋的遊戲單位；px：每單位幾個像素。"""
    reset(); s = bpy.context.scene; s.render.threads = threads; s.render.resolution_x = round(wu*px); s.render.resolution_y = round(hu*px); c = s.camera; c.data.ortho_scale = max(wu, hu)/10; c.data.clip_end = 400
    d = V(0, -CP, SP); c.location = tuple(V(cx, cy, 0)+d*150); c.rotation_euler = (pi/2-PH, 0, 0)
    for o in [o for o in s.objects if o.type == 'LIGHT']: bpy.data.objects.remove(o)
    def sun(v, e, col, ang): l = bpy.data.lights.new('s', 'SUN'); l.energy = e; l.color = col; l.angle = rad(ang); q = bpy.data.objects.new('s', l); s.collection.objects.link(q); q.rotation_euler = Vector(v).to_track_quat('Z', 'Y').to_euler()
    sun((-.75, .25, .62), 3.1, (1, .9, .76), 5); sun((.8, .5, .5), .8, (.6, .72, 1), 20); s.world.node_tree.nodes['Background'].inputs[1].default_value = .5
def shot(path, spp=24): s = bpy.context.scene; s.render.filepath = path; s.cycles.samples = spp; bpy.ops.render.render(write_still=True)
def water(c):
    if 'water' in M: return
    m = mat('gloss').copy(); M['water'] = m; t = m.node_tree; b = t.nodes['Principled BSDF']; b.inputs['Roughness'].default_value = .07; tc = t.nodes.new('ShaderNodeTexCoord'); n = t.nodes.new('ShaderNodeTexNoise'); n.inputs['Scale'].default_value = .55; n.inputs['Detail'].default_value = 4; n.inputs['Distortion'].default_value = 1.2; q = t.nodes.new('ShaderNodeBump'); q.inputs['Strength'].default_value = .5; q.inputs['Distance'].default_value = .35; t.links.new(tc.outputs['Object'], n.inputs['Vector']); t.links.new(n.outputs[0], q.inputs['Height']); t.links.new(q.outputs[0], b.inputs['Normal'])
P3 = lambda x, y, z=0: np.stack([x, y, x*0+z], 1).astype(F)
def cells(x, y, size, seed, jit=.42):
    """鋪石：回傳每點到縫的距離、屬於哪一塊、亂數。"""
    r = np.random.default_rng(seed); x0, x1, y0, y1 = x.min()-size*2, x.max()+size*2, y.min()-size*2, y.max()+size*2; gx, gy = np.meshgrid(np.arange(x0, x1, size), np.arange(y0, y1, size*.8)); gx = gx+(np.arange(gx.shape[0]) % 2)[:, None]*size*.5; p = np.stack([gx.ravel(), gy.ravel()], 1)+r.uniform(-jit, jit, (gx.size, 2))*size*.7
    d, i = cKDTree(p).query(np.stack([x, y], 1), k=2); return (d[:, 1]-d[:, 0]), i[:, 0], r.random(len(p))[i[:, 0]]
def field(kind, x, y, c, seed):
    """高度、顏色、材質。"""
    p = P3(x, y); n1 = fbm(p, .12, seed); n2 = fbm(p, .9, seed+3); n3 = fbm(p, 3.1, seed+5, 2); k = lambda q: np.ones(len(x), F)*q
    if kind == 'grass': return .5*n1+.12*n2, mixc(c*.32, hx(0x3A2A1A)*.9, ss(.1, .8, n2))*(1+.3*n3)[:, None], 'clay'
    if kind in ('stone', 'moss'):
        e, i, r = cells(x, y, 2.3, seed); g = ss(.06, .42, e); z = g*(.42+.2*r)+.05*n2*g+.03*n3; q = c*(.72+.5*r)[:, None]*(1+.22*n2+.16*n3)[:, None]; dirt = mixc(hx(0x2A2420), c*.28, .4); q = mixc(dirt, q, ss(.02, .3, e))
        if kind == 'moss': q = mixc(q, hx(0x4C7A30), ss(.15, .7, fbm(p, .5, seed+9))*.85)
        return z, q, 'clay'
    if kind == 'slab':
        e, i, r = cells(x+.5*n2, y+.5*n3*.3, 7.5, seed, .5); g = ss(.0, .09, e); u = np.floor((x*10+372)/84); r2 = (np.sin(u*57.3+seed)*43758.5) % 1; return .07*n2+.05*n3+.12*g, mixc(c*.35, c*(.88+.24*r2)[:, None]*(1+.16*n1+.17*n2+.14*n3)[:, None], g), 'clay'
    if kind == 'brick':
        w, h = 2.4, 1.15; row = np.floor(y/h); u = x/w+.5*(row % 2); dx = np.abs((u % 1)-.5)*w; dy = np.abs((y/h % 1)-.5)*h; e = np.minimum(w/2-dx, h/2-dy); r = (np.sin(np.floor(u)*12.9+row*78.2)*43758.5) % 1; g = ss(.05, .2, e); return g*(.25+.1*r)+.04*n3*g, mixc(hx(0xA89888)*.55, c*(.65+.6*r)[:, None]*(1+.2*n3+.15*n2)[:, None], g), 'clay'
    if kind == 'sand': w = np.sin(y*2.6+x*.35+3.2*fbm(p, .16, seed)); return .6*n1+.09*w+.05*n2, c*(1+.1*w+.12*n2+.1*n3)[:, None], 'clay'
    if kind == 'snow': return .9*n1+.14*n2, mixc(c, np.minimum(c*1.25, .95), .5+.5*n2), 'snow'
    if kind == 'wood':
        h = 1.75; r0 = np.floor(y/h); r = (np.sin(r0*78.2+3)*43758.5) % 1; u = x/16+r; j = np.abs((u % 1)-.5)*16; e = np.minimum(h/2-np.abs((y/h % 1)-.5)*h, 8-j); g = ss(.02, .14, e); gr = np.sin(y*9+4*fbm(P3(x*.12, y*1.3), 1.0, seed)+r*30); nail = np.exp(-(((np.abs(8-j)-.5)/.14)**2+((np.abs((y/h % 1)-.5)*h-.45)/.14)**2)); return g*.3+.03*gr*g+.02*n3, mixc(hx(0x1A0E08), mixc(c*(.7+.5*r)[:, None], c*.5, ss(.1, 1, gr)*.6)*(1+.15*n3)[:, None], g*(1-.8*nail)), 'clay'
    if kind in ('rock', 'moon'):
        rid = 1-np.abs(fbm(p, .3, seed+2)); z = .9*n1+.5*rid+.16*n2+.06*n3; q = c*(.55+.45*rid+.25*n2+.15*n3)[:, None]
        if kind == 'moon':
            r = np.random.default_rng(seed); z = .5*n1+.1*n2+.04*n3; q = c*(.9+.2*n2+.14*n3)[:, None]
            for _ in range(int(len(np.unique(np.floor(x/10)))*(9 if y.max()-y.min() > 20 else .9))): a, b, R = r.uniform(x.min(), x.max()), r.uniform(y.min(), y.max()), r.uniform(.5, 1)**2*3.2; d = np.hypot(x-a, y-b)/R; z += R*.22*(np.exp(-((d-1)/.22)**2)-.8*ss(1, .2, d)); q *= (1-.25*ss(1, .5, d))[:, None]
        return z, q, 'clay'
    if kind == 'cloud': b = sum(np.abs(nz(p, .28*2**i, seed+i))*.5**i for i in range(4)); return 2.6*(1-b)-1, mixc(c, hx(0xFFFFFF), ss(.25, .95, 1-b)), 'cloud'
    if kind == 'water': return 0*x, c*(.5+.25*n1)[:, None], 'water'
def grid(kind, x0, x1, y0, y1, res, c, seed, z0=0.0, shape=None, tint=None):
    nx, ny = int((x1-x0)*res), int((y1-y0)*res); X, Y = np.meshgrid(np.linspace(x0, x1, nx, dtype=F), np.linspace(y0, y1, ny, dtype=F), indexing='ij'); x = X.ravel(); y = Y.ravel(); z, q, m = field(kind, x, y, c, seed); (water(c) if m == 'water' else None); (snowmat() if m == 'snow' else None)
    if tint: q, z = tint(x, y, q, z)
    if shape: z = shape(x, y, z)
    i = np.arange(nx*ny).reshape(nx, ny); return obj(P3(x, y, z+z0), np.stack([i[:-1, :-1], i[1:, :-1], i[1:, 1:], i[:-1, 1:]], -1).reshape(-1, 4), q, m)
def snowmat():
    if 'snow' in M: return
    m = mat('clay').copy(); M['snow'] = m; b = m.node_tree.nodes['Principled BSDF'].inputs; b['Subsurface Weight'].default_value = .5; b['Subsurface Radius'].default_value = (.5, .7, 1); b['Subsurface Scale'].default_value = .3; b['Roughness'].default_value = .6; b['Sheen Weight'].default_value = .3
def blades(n, x0, x1, y0, y1, h, c1, c2, seed, z=None, r=.045, lean=(0, 0), par=None):
    """草：每根五個節點，往不同方向彎。"""
    R = np.random.default_rng(seed); x = R.uniform(x0, x1, n); y = R.uniform(y0, y1, n); z0 = z(x.astype(F), y.astype(F)) if z else 0*x; l = h*R.uniform(.55, 1.2, n)*(1+.3*nz(P3(x, y), .5, seed)); a = R.uniform(0, TAU, n); b = R.uniform(.15, .75, n); dx = np.cos(a)*b+lean[0]; dy = np.sin(a)*b+lean[1]; t = np.linspace(0, 1, 5)[None]; Q = np.stack([x[:, None]+(dx*l)[:, None]*t**1.8, y[:, None]+(dy*l)[:, None]*t**1.8, z0[:, None]+l[:, None]*(t-.25*(b[:, None]*t)**2)-.05], -1)
    return hair(Q, r*R.uniform(.7, 1.25, n), mixc(c1, c2, .5), par, .5, .12, .0) if 0 else grassobj(Q, r*R.uniform(.7, 1.25, n), c1, c2, par)
def grassobj(Q, r, c1, c2, par):
    o = hair(Q, r, c1, par, .48, .1, .3); t = o.data.materials[0].node_tree; b = t.nodes['Principled BSDF']; mx = t.nodes['Mix (Legacy)'] if 'Mix (Legacy)' in t.nodes else [q for q in t.nodes if q.type == 'MIX_RGB'][0]
    mx.inputs[1].default_value = (*c1, 1); mx.inputs[2].default_value = (*c2, 1); hi = [q for q in t.nodes if q.type == 'HAIR_INFO'][0]; m2 = t.nodes.new('ShaderNodeMixRGB'); m2.blend_type = 'MULTIPLY'; m2.inputs[0].default_value = 1; rp = t.nodes.new('ShaderNodeValToRGB'); rp.color_ramp.elements[0].color = (.5, .55, .5, 1); rp.color_ramp.elements[1].color = (1.7, 1.6, 1.35, 1); t.links.new(hi.outputs['Intercept'], rp.inputs[0]); t.links.new(mx.outputs[0], m2.inputs[1]); t.links.new(rp.outputs[0], m2.inputs[2]); t.links.new(m2.outputs[0], b.inputs['Base Color']); b.inputs['Subsurface Weight'].default_value = 0; return o
