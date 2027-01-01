# 3D 角色工具：用距離場雕塑形狀，再交給 Cycles 算圖。1 單位 = 遊戲 10 單位；正面朝 -y，地面 z=0。
import bpy, math, numpy as np
from math import sin, cos, pi, radians as rad
from skimage import measure
from scipy.ndimage import map_coordinates
TAU = 2*pi
F = np.float32
def V(*a): return np.array(a, F)
def hx(c): # sRGB hex → 線性
    c = np.array([(c >> 16 & 255), (c >> 8 & 255), c & 255], F)/255
    return np.where(c <= .04045, c/12.92, ((c+.055)/1.055)**2.4).astype(F)
# ---------- 雜訊與距離場 ----------
_L = np.random.default_rng(7).random((32, 32, 32)).astype(F)
def nz(p, s=1.0, o=0.0):
    q = (p*s + 11.3 + o*7.7); return map_coordinates(_L, q.T % 32, order=1, mode='grid-wrap').astype(F)*2-1
def fbm(p, s=1.0, o=0.0, n=3): return sum(nz(p, s*2.1**i, o+i)*.5**i for i in range(n))
def ln(q): return np.sqrt((q*q).sum(1))
def rx(a): c, s = cos(a), sin(a); return np.array([[1,0,0],[0,c,-s],[0,s,c]], F)
def ry(a): c, s = cos(a), sin(a); return np.array([[c,0,s],[0,1,0],[-s,0,c]], F)
def rz(a): c, s = cos(a), sin(a); return np.array([[c,-s,0],[s,c,0],[0,0,1]], F)
def ell(p, c, r, m=None):
    q = p-V(*c); q = q@m if m is not None else q; r = V(*r) if np.ndim(r) else V(r, r, r); k0 = ln(q/r); k1 = ln(q/(r*r))+1e-6; return k0*(k0-1)/k1
def cap(p, a, b, ra, rb=None):
    rb = ra if rb is None else rb; a = V(*a); d = V(*b)-a; h = np.clip(((p-a)@d)/max(1e-9, float(d@d)), 0, 1); return ln(p-a-h[:, None]*d)-(ra+(rb-ra)*h)
def chain(p, pts, k=.0):
    d = None
    for (a, ra), (b, rb) in zip(pts, pts[1:]): e = cap(p, a, b, ra, rb); d = e if d is None else (smin(d, e, k) if k else np.minimum(d, e))
    return d
def box(p, c, h, r=.05, m=None):
    q = p-V(*c); q = q@m if m is not None else q; q = np.abs(q)-V(*h)+r; return ln(np.maximum(q, 0))+np.minimum(q.max(1), 0)-r
def cyl(p, c, r, h, e=.05, m=None):
    q = p-V(*c); q = q@m if m is not None else q; a = np.hypot(q[:, 0], q[:, 1])-r+e; b = np.abs(q[:, 2])-h+e; return np.hypot(np.maximum(a, 0), np.maximum(b, 0))+np.minimum(np.maximum(a, b), 0)-e
def tor(p, c, R, r, m=None):
    q = p-V(*c); q = q@m if m is not None else q; return np.hypot(np.hypot(q[:, 0], q[:, 1])-R, q[:, 2])-r
def smin(a, b, k): h = np.maximum(k-np.abs(a-b), 0)/k; return np.minimum(a, b)-h*h*k*.25
def smax(a, b, k): return -smin(-a, -b, k)
def mixc(a, b, t): t = np.clip(np.asarray(t, F), 0, 1); t = t[:, None] if t.ndim else t; return a+(b-a)*t
def ss(a, b, x): t = np.clip((x-a)/(b-a), 0, 1); return t*t*(3-2*t)
# ---------- 場景 ----------
M = {}
def reset():
    bpy.ops.wm.read_factory_settings(use_empty=True); M.clear(); s = bpy.context.scene; s.render.engine = 'CYCLES'; c = s.cycles
    c.samples = 28; c.use_denoising = True; c.denoiser = 'OPENIMAGEDENOISE'; c.use_adaptive_sampling = True; c.adaptive_threshold = .04; c.max_bounces = 6; c.transparent_max_bounces = 8; c.caustics_reflective = c.caustics_refractive = False
    s.render.film_transparent = True; s.render.threads_mode = 'FIXED'; s.render.threads = 2; s.render.use_persistent_data = True; s.view_settings.view_transform = 'AgX'; s.view_settings.look = 'AgX - Punchy'; s.view_settings.exposure = .8
    s.render.image_settings.file_format = 'PNG'; s.render.image_settings.color_mode = 'RGBA'
    w = bpy.data.worlds.new('w'); s.world = w; w.use_nodes = True; b = w.node_tree.nodes['Background']; b.inputs[0].default_value = (.50, .58, .85, 1); b.inputs[1].default_value = .38
    cam = bpy.data.cameras.new('c'); cam.type = 'ORTHO'; cam.ortho_scale = 13; o = bpy.data.objects.new('c', cam); s.collection.objects.link(o); a = rad(9); o.location = (0, -40*cos(a), 4.7+40*sin(a)); o.rotation_euler = (pi/2-a, 0, 0); s.camera = o
    def area(n, loc, size, e, col):
        l = bpy.data.lights.new(n, 'AREA'); l.size = size; l.energy = e; l.color = col; q = bpy.data.objects.new(n, l); s.collection.objects.link(q); q.location = loc
        from mathutils import Vector; q.rotation_euler = (Vector((0, 0, 4))-Vector(loc)).to_track_quat('-Z', 'Y').to_euler()
    area('key', (-4, -11, 17), 3.5, 2900, (1, .93, .82)); area('fill', (12, -12, 5), 9, 260, (.72, .8, 1)); area('rim', (8, 11, 11), 4, 2600, (.72, .82, 1)); area('rim2', (-9, 10, 7), 4, 1300, (1, .8, .7))
def empty(name, loc=(0, 0, 0), par=None):
    o = bpy.data.objects.new(name, None); bpy.context.scene.collection.objects.link(o); o.location = loc; o.parent = par; return o
def _nodes(m):
    m.use_nodes = True; t = m.node_tree; return t, t.nodes['Principled BSDF'], lambda k, **a: _n(t, k, a)
def _n(t, k, a):
    n = t.nodes.new(k)
    for q, v in a.items():
        if q.startswith('i_'): n.inputs[q[2:].replace('_', ' ')].default_value = v
        else: setattr(n, q, v)
    return n
def mat(kind):
    """材質：顏色來自頂點色，這裡決定質感。"""
    if kind in M: return M[kind]
    m = bpy.data.materials.new(kind); M[kind] = m; t, b, N = _nodes(m); L = t.links.new; I = b.inputs
    col = N('ShaderNodeVertexColor', layer_name='Col'); tc = N('ShaderNodeTexCoord'); L(col.outputs[0], I['Base Color'])
    def bump(h, strength, dist=.05, prev=None):
        q = N('ShaderNodeBump', i_Strength=strength, i_Distance=dist); L(h, q.inputs['Height']); (L(prev.outputs[0], q.inputs['Normal']) if prev else None); L(q.outputs[0], I['Normal']); return q
    def noise(s, d=4): q = N('ShaderNodeTexNoise', i_Scale=s, i_Detail=d); L(tc.outputs['Object'], q.inputs['Vector']); return q
    def sss(w, r, s): I['Subsurface Weight'].default_value = w; I['Subsurface Radius'].default_value = r; I['Subsurface Scale'].default_value = s
    R = I['Roughness']; S = I['Specular IOR Level']
    if kind == 'skin': sss(.35, (1, .35, .2), .22); R.default_value = .46; a = bump(noise(9).outputs[0], .35, .05); v = N('ShaderNodeTexVoronoi', i_Scale=26.0); L(tc.outputs['Object'], v.inputs['Vector']); bump(v.outputs[0], .22, .025, a)
    elif kind == 'cloth':
        R.default_value = .92; S.default_value = .15; I['Sheen Weight'].default_value = .35; w1 = N('ShaderNodeTexWave', i_Scale=14.0, bands_direction='X'); w2 = N('ShaderNodeTexWave', i_Scale=14.0, bands_direction='Z'); L(tc.outputs['Object'], w1.inputs[0]); L(tc.outputs['Object'], w2.inputs[0])
        a = bump(noise(2.5).outputs[0], .5, .12); a = bump(w1.outputs[1], .16, .03, a); bump(w2.outputs[1], .16, .03, a)
    elif kind == 'knit':
        R.default_value = .95; S.default_value = .1; I['Sheen Weight'].default_value = .5; w1 = N('ShaderNodeTexWave', i_Scale=2.2, bands_direction='Z', i_Distortion=2.5, i_Detail=1.0); L(tc.outputs['Object'], w1.inputs[0]); w2 = N('ShaderNodeTexWave', i_Scale=5.0, bands_direction='X'); L(tc.outputs['Object'], w2.inputs[0])
        a = bump(w1.outputs[1], .3, .05); bump(w2.outputs[1], .2, .04, a)
    elif kind == 'petal': sss(.45, (.9, .6, .5), .25); R.default_value = .55; S.default_value = .3; I['Sheen Weight'].default_value = .2; bump(noise(7).outputs[0], .18, .04)
    elif kind == 'leaf': sss(.2, (.3, .8, .15), .15); R.default_value = .36; I['Coat Weight'].default_value = .25; I['Coat Roughness'].default_value = .25; bump(noise(6).outputs[0], .25, .05)
    elif kind == 'fruit': sss(.25, (1, .5, .3), .25); R.default_value = .27; I['Coat Weight'].default_value = .4; I['Coat Roughness'].default_value = .15; v = N('ShaderNodeTexVoronoi', i_Scale=8.0); L(tc.outputs['Object'], v.inputs['Vector']); bump(v.outputs[0], .12, .03)
    elif kind == 'peel': sss(.25, (1, .6, .2), .2); R.default_value = .4; v = N('ShaderNodeTexVoronoi', i_Scale=11.0); L(tc.outputs['Object'], v.inputs['Vector']); bump(v.outputs[0], .55, .05)
    elif kind == 'bark': R.default_value = .85; a = bump(noise(3, 8).outputs[0], .9, .16); bump(noise(16, 6).outputs[0], .5, .04, a)
    elif kind == 'wood': R.default_value = .5; w = N('ShaderNodeTexWave', i_Scale=1.2, bands_direction='X', i_Distortion=7.0, i_Detail=3.0, i_Detail_Scale=1.5); L(tc.outputs['Object'], w.inputs[0]); bump(w.outputs[1], .3, .04); mx = N('ShaderNodeMixRGB', blend_type='MULTIPLY'); mx.inputs[0].default_value = .45; L(col.outputs[0], mx.inputs[1]); L(w.outputs[0], mx.inputs[2]); L(mx.outputs[0], I['Base Color'])
    elif kind == 'clay': R.default_value = .8; bump(noise(9, 6).outputs[0], .35, .04)
    elif kind == 'metal': I['Metallic'].default_value = 1; R.default_value = .24; bump(noise(5).outputs[0], .06, .03)
    elif kind == 'gloss': R.default_value = .18; I['Coat Weight'].default_value = .5
    elif kind == 'satin': R.default_value = .42; I['Sheen Weight'].default_value = .3; bump(noise(1.6).outputs[0], .3, .1)
    elif kind == 'eye': R.default_value = .06; I['Coat Weight'].default_value = 1; I['Coat Roughness'].default_value = .01; sss(.15, (1, .4, .3), .08)
    elif kind == 'glow': L(col.outputs[0], I['Emission Color']); I['Emission Strength'].default_value = 1.6
    elif kind == 'glass': I['Base Color'].default_value = (1, 1, 1, 1); t.links.remove(I['Base Color'].links[0]); R.default_value = .02; I['Transmission Weight'].default_value = 1; I['IOR'].default_value = 1.33; I['Alpha'].default_value = .5
    elif kind == 'bubble':
        out = t.nodes['Material Output']; f = N('ShaderNodeLayerWeight', i_Blend=.32); tr = N('ShaderNodeBsdfTransparent'); gl = N('ShaderNodeBsdfGlossy', i_Roughness=.03); n = noise(.35, 2); r = N('ShaderNodeValToRGB'); e = r.color_ramp.elements; e[0].color = (.55, .8, 1, 1); e[1].color = (1, .6, .9, 1); e[0].position = .35; e[1].position = .62; L(n.outputs[0], r.inputs[0]); L(r.outputs[0], gl.inputs[0])
        em = N('ShaderNodeEmission', i_Strength=.35); L(r.outputs[0], em.inputs[0]); ad = N('ShaderNodeAddShader'); L(gl.outputs[0], ad.inputs[0]); L(em.outputs[0], ad.inputs[1]); mx = N('ShaderNodeMixShader'); L(f.outputs[1], mx.inputs[0]); L(tr.outputs[0], mx.inputs[1]); L(ad.outputs[0], mx.inputs[2]); L(mx.outputs[0], out.inputs[0])
    elif kind == 'cloud': sss(1, (1, 1, 1), .8); R.default_value = 1; S.default_value = 0; I['Emission Color'].default_value = (.8, .88, 1, 1); I['Emission Strength'].default_value = .18; bump(noise(1.2, 8).outputs[0], .8, .3)
    return m
def obj(vs, fs, col, kind, par=None, smooth=True, name='o'):
    vs = np.asarray(vs, F); fs = np.asarray(fs, np.int32); me = bpy.data.meshes.new(name); k = fs.shape[1]; me.vertices.add(len(vs)); me.vertices.foreach_set('co', vs.ravel()); me.loops.add(fs.size); me.loops.foreach_set('vertex_index', fs.ravel()); me.polygons.add(len(fs)); me.polygons.foreach_set('loop_start', np.arange(0, fs.size, k, dtype=np.int32)); me.update(calc_edges=True)
    c = np.ones((len(vs), 4), F); c[:, :3] = np.clip(col, 0, 1); at = me.color_attributes.new('Col', 'FLOAT_COLOR', 'POINT'); at.data.foreach_set('color', c.ravel()); me.materials.append(mat(kind)); (me.shade_smooth() if smooth else None)
    o = bpy.data.objects.new(name, me); bpy.context.scene.collection.objects.link(o); o.parent = par; return o
def sculpt(fn, lo, hi, h, col, kind, par=None, off=(0, 0, 0)):
    """fn(p) 是距離場；col 是線性色或 col(p)。"""
    lo = V(*lo); hi = V(*hi); n = np.ceil((hi-lo)/h).astype(int)+1; g = np.stack(np.meshgrid(*[lo[i]+np.arange(n[i])*h for i in range(3)], indexing='ij'), -1).reshape(-1, 3).astype(F)
    d = np.concatenate([fn(q) for q in np.array_split(g, max(1, len(g)//400000))]).reshape(n); d[[0, -1]] = np.maximum(d[[0, -1]], h); d[:, [0, -1]] = np.maximum(d[:, [0, -1]], h); d[:, :, [0, -1]] = np.maximum(d[:, :, [0, -1]], h)
    v, f, _, _ = measure.marching_cubes(d, 0.0); v = (v*h+lo).astype(F); c = col(v) if callable(col) else np.tile(col, (len(v), 1)); return obj(v-V(*off), f[:, ::-1], c, kind, par)
def surf(fn, nu, nv, col, kind, par=None, thick=.03, wrap=False):
    u, v = np.meshgrid(np.linspace(0, 1, nu, dtype=F), np.linspace(0, 1, nv, dtype=F), indexing='ij'); u = u.ravel(); v = v.ravel(); p = np.stack(fn(u, v), 1); i = np.arange(nu*nv).reshape(nu, nv); f = np.stack([i[:-1, :-1], i[1:, :-1], i[1:, 1:], i[:-1, 1:]], -1).reshape(-1, 4); c = col(u, v) if callable(col) else np.tile(col, (len(u), 1))
    o = obj(p, f, c, kind, par)
    if thick: m = o.modifiers.new('s', 'SOLIDIFY'); m.thickness = thick; m.offset = 0
    return o
def leafshape(L, W, curl=.3, cup=.25, tip=1.6, wav=0.0, root=.08):
    """葉子／花瓣：沿 -y 長出去，末端往上翹 curl，兩側內凹 cup。"""
    def f(u, v):
        s = v*2-1; w = W*(np.sin(pi*np.clip(u, 0, 1)**(1/tip)).clip(0)**.8*(1-root)+root*(1-u)); x = s*w; a = u*curl*2; y = -(np.sin(a)/(curl*2) if abs(curl) > 1e-3 else u)*L; z = ((1-np.cos(a))/(curl*2) if abs(curl) > 1e-3 else 0*u)*L+cup*w*s*s+wav*np.sin(u*17+s*2)*np.abs(s)*w; return x, y, z
    return f
def leaf(L, W, c1, c2, par=None, m=None, loc=(0, 0, 0), kind='leaf', curl=.3, cup=.25, tip=1.6, wav=0.0, vein=True, nu=34, nv=17, thick=.03, c3=None):
    g = leafshape(L, W, curl, cup, tip, wav)
    def fn(u, v):
        x, y, z = g(u, v); s = np.abs(v*2-1)
        if vein: z = z-.05*W*np.exp(-(s*9)**2)+.022*W*np.sin((u*9-s*2.2)*TAU*.8)*(1-s)*np.sin(pi*u)
        p = np.stack([x, y, z], 1); p = p@(m.T if m is not None else np.eye(3, dtype=F))+V(*loc); return p[:, 0], p[:, 1], p[:, 2]
    def col(u, v):
        s = np.abs(v*2-1); c = mixc(c1, c2, u); c = mixc(c, c3, ss(.5, 1, u)*ss(0, 1, s)) if c3 is not None else c
        if vein: c = mixc(c, np.minimum(c2*1.7+.02, 1), .55*np.exp(-(s*13)**2)+.22*(np.sin((u*9-s*2.2)*TAU*.8) > .86))
        return c*(1+.16*nz(np.stack([u*6, v*6, u*0+L*3], 1), 1.0)[:, None])
    return surf(fn, nu, nv, col, kind, par, thick)
def tube(pts, r, col, kind, par=None, n=14, sm=6):
    P = np.array(pts, F); R = np.array(r if np.ndim(r) else [r]*len(P), F)
    if sm > 1 and len(P) > 2:
        from scipy.interpolate import CubicSpline
        t = np.arange(len(P)); q = np.linspace(0, len(P)-1, (len(P)-1)*sm+1); P = CubicSpline(t, P)(q).astype(F); R = np.interp(q, t, R).astype(F)
    T = np.gradient(P, axis=0); T /= np.linalg.norm(T, axis=1)[:, None]; u = np.cross(T[0], V(.3, 1, .2)); u /= np.linalg.norm(u); vs = []
    for p, t, a in zip(P, T, R):
        u = u-t*(u@t); u /= np.linalg.norm(u); w = np.cross(t, u); k = np.arange(n)/n*TAU; vs.append(p+a*(np.cos(k)[:, None]*u+np.sin(k)[:, None]*w))
    m = len(P); vs = np.concatenate(vs+[P[:1], P[-1:]]); i = np.arange(m*n).reshape(m, n); j = np.roll(i, -1, 1); f = np.stack([i[:-1], j[:-1], j[1:], i[1:]], -1).reshape(-1, 4); e0 = np.stack([j[0], i[0], np.full(n, m*n), np.full(n, m*n)], -1); e1 = np.stack([i[-1], j[-1], np.full(n, m*n+1), np.full(n, m*n+1)], -1)
    tri = np.concatenate([f[:, [0, 1, 2]], f[:, [0, 2, 3]], e0[:, :3], e1[:, :3]]); c = col(vs) if callable(col) else np.tile(col, (len(vs), 1)); return obj(vs, tri, c, kind, par)
def ball(c, r, col, kind, par=None, n=32, m=None):
    r = V(*r) if np.ndim(r) else V(r, r, r); a = np.linspace(0, pi, n//2+1); b = np.linspace(0, TAU, n+1); A, B = np.meshgrid(a, b, indexing='ij'); d = np.stack([np.sin(A)*np.cos(B), np.sin(A)*np.sin(B), np.cos(A)], -1).reshape(-1, 3).astype(F); i = np.arange((n//2+1)*(n+1)).reshape(n//2+1, n+1); f = np.stack([i[:-1, :-1], i[1:, :-1], i[1:, 1:], i[:-1, 1:]], -1).reshape(-1, 4)
    p = d*r; p = p@m.T if m is not None else p; return obj(p+V(*c), f, col(d) if callable(col) else np.tile(col, (len(d), 1)), kind, par)
def eye(c, r, iris, par, look=(0, -1, 0), red=.0, pup=.42, iw=.62):
    g = V(*look); g = g/np.linalg.norm(g)
    def col(d):
        a = np.arccos(np.clip(d@g, -1, 1)); w = mixc(hx(0xF4EEE6), hx(0xC9736A), np.clip(ss(.7, 1.5, a)*.55+red*(.35+.9*np.abs(nz(d, 9.0))*ss(.6, 1.2, a)), 0, 1)); st = nz(d, 14.0)*.25+1; ic = mixc(iris*1.35, iris*.45, ss(iw*.55, iw, a))*st[:, None]
        q = mixc(ic, w, ss(iw*.95, iw*1.08, a)); return mixc(hx(0x0A0608), q, ss(iw*pup*.9, iw*pup*1.1, a))
    return ball(c, r, col, 'eye', par, 72)
def lid(c, r, col, par, kind='skin', up=True, op=40, roll=0, k=1.1):
    """眼皮：繞著眼球轉的半球殼。op 是睜開角度（負的是閉上）。回傳可轉動的節點。"""
    e = empty('lid', c, par); n = 40; u = np.linspace(0, 1, n//2, dtype=F); t = np.linspace(0, TAU, n+1, dtype=F); A, B = np.meshgrid(u*pi/2, t, indexing='ij'); d = np.stack([np.sin(A)*np.cos(B), np.sin(A)*np.sin(B), np.cos(A)], -1).reshape(-1, 3); q = d*r*(k+.05*ss(.75, 1, u)[:, None].repeat(n+1, 1).reshape(-1, 1)); (q.__setitem__((slice(None), 2), -q[:, 2]) if not up else None)
    i = np.arange((n//2)*(n+1)).reshape(n//2, n+1); f = np.stack([i[:-1, :-1], i[1:, :-1], i[1:, 1:], i[:-1, 1:]], -1).reshape(-1, 4); o = obj(q, f, col(q+V(*c)) if callable(col) else np.tile(col, (len(q), 1)), kind, e); m = o.modifiers.new('s', 'SOLIDIFY'); m.thickness = .035*r/.3
    e['up'] = up; e['roll'] = rad(roll); setlid(e, op); return e
def setlid(e, op): e.rotation_euler = ((-1 if e['up'] else 1)*rad(op), e['roll'], 0)
def hair(P, r, col, par=None, rough=.45, tip=.25, var=.35):
    """P: (根數, 節點數, 3)。"""
    P = np.asarray(P, F); N, K, _ = P.shape; h = bpy.data.hair_curves.new('h'); h.add_curves([K]*N); h.attributes['position'].data.foreach_set('vector', P.ravel()); a = h.attributes.get('radius') or h.attributes.new('radius', 'FLOAT', 'POINT'); R = np.ones((N, K), F)*(r if np.ndim(r) else np.full(N, r, F))[:, None]*np.linspace(1, tip, K); a.data.foreach_set('value', R.ravel().astype(F))
    m = bpy.data.materials.new('hair'); t, b, Q = _nodes(m); hi = Q('ShaderNodeHairInfo'); mx = Q('ShaderNodeMixRGB'); mx.inputs[1].default_value = (*(np.clip(col*(1-var), 0, 1)), 1); mx.inputs[2].default_value = (*(np.clip(col*(1+var), 0, 1)), 1); t.links.new(hi.outputs['Random'], mx.inputs[0]); t.links.new(mx.outputs[0], b.inputs['Base Color']); b.inputs['Roughness'].default_value = rough; b.inputs['Specular IOR Level'].default_value = .4
    h.materials.append(m); o = bpy.data.objects.new('h', h); bpy.context.scene.collection.objects.link(o); o.parent = par; return o
def scatter(src, pos, nrm, sc=1.0, spin=True, par=None):
    """把同一個零件大量貼到表面，零件的 +z 對齊法線。"""
    from mathutils import Matrix
    for i, (p, n) in enumerate(zip(pos, nrm)):
        o = src.copy(); bpy.context.scene.collection.objects.link(o); o.parent = par; n = n/np.linalg.norm(n); u = np.cross(V(0, 0, 1) if abs(n[2]) < .95 else V(0, 1, 0), n); u /= np.linalg.norm(u); w = np.cross(n, u); m = np.stack([u, w, n], 1)@rz(RNG.uniform(0, TAU) if spin else 0); k = (sc[i] if np.ndim(sc) else sc*RNG.uniform(.85, 1.12)); q = Matrix(np.vstack([np.hstack([m*k, np.array(p).reshape(3, 1)]), [0, 0, 0, 1]]).tolist()); o.matrix_basis = q
    bpy.data.objects.remove(src)
def fib(n, c, r, lo=-1.0, hi=1.0):
    i = np.arange(n)+.5; z = lo+(hi-lo)*i/n; a = i*2.39996; s = np.sqrt(1-z*z); d = np.stack([s*np.cos(a), s*np.sin(a), z], 1).astype(F); r = V(*r) if np.ndim(r) else V(r, r, r); q = d/r; return V(*c)+d*r, q/np.linalg.norm(q, axis=1)[:, None]
RNG = np.random.default_rng(3)
def fur(root, nrm, L, r, col, par, grav=.25, jit=.35, K=5, rough=.6, var=.25):
    """從表面長出來的短毛。"""
    root = np.asarray(root, F); d = nrm+RNG.normal(0, jit, nrm.shape); d /= np.linalg.norm(d, axis=1)[:, None]; t = np.linspace(0, 1, K)[None, :, None]; l = L*(RNG.uniform(.6, 1.1, len(root)))[:, None, None]; P = root[:, None]+d[:, None]*t*l; P[:, :, 2] -= (grav*l*t*t)[:, :, 0]; cu = RNG.normal(0, .18, (len(root), 1, 3))*l*t*t; return hair(P+cu, r, col, par, rough, .4, var)
def onball(n, c, r, lo=-1.0, hi=1.0):
    z = RNG.uniform(lo, hi, n); a = RNG.uniform(0, TAU, n); s = np.sqrt(1-z*z); d = np.stack([s*np.cos(a), s*np.sin(a), z], 1).astype(F); r = V(*r) if np.ndim(r) else V(r, r, r); q = d/r; return V(*c)+d*r, q/np.linalg.norm(q, axis=1)[:, None]
def render(path, px=384, spp=None):
    s = bpy.context.scene; s.render.resolution_x = s.render.resolution_y = px; s.render.filepath = path; s.cycles.samples = spp or s.cycles.samples; bpy.ops.render.render(write_still=True)
