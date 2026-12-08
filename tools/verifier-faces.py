#!/usr/bin/env python3
"""Repère deux défauts d'affichage dans les modèles de blocs :
  1. faces superposées (même plan, même sens, pixels différents) : le jeu scintille entre les deux ;
  2. "uvlock" sur un modèle à atlas : les UV tournent hors de leur zone, des faces deviennent invisibles.
Usage : python3 tools/verifier-faces.py   (bibliothèque standard uniquement)
"""
import json,glob,os,collections,zlib,struct,sys
os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','src','main','resources','assets','dungeon_defenders'))
def load(p):
    d=open(p,'rb').read(); i=8; idat=b''; pal=None; trns=None
    while i<len(d):
        n=struct.unpack('>I',d[i:i+4])[0]; t=d[i+4:i+8]; c=d[i+8:i+8+n]; i+=12+n
        if t==b'IHDR': w,h,bd,ct=struct.unpack('>IIBB',c[:10])
        elif t==b'IDAT': idat+=c
        elif t==b'PLTE': pal=c
        elif t==b'tRNS': trns=c
    raw=zlib.decompress(idat); ch={0:1,2:3,3:1,4:2,6:4}[ct]
    stride=(w*ch*bd+7)//8; bpp=max(1,ch*bd//8); prev=bytearray(stride); out=[]; k=0
    for y in range(h):
        f=raw[k]; line=bytearray(raw[k+1:k+1+stride]); k+=1+stride
        for x in range(stride):
            a=line[x-bpp] if x>=bpp else 0; b=prev[x]; c=prev[x-bpp] if x>=bpp else 0
            if f==1: line[x]=(line[x]+a)&255
            elif f==2: line[x]=(line[x]+b)&255
            elif f==3: line[x]=(line[x]+(a+b)//2)&255
            elif f==4:
                pa,pb,pc=abs(b-c),abs(a-c),abs(a+b-2*c)
                line[x]=(line[x]+(a if pa<=pb and pa<=pc else b if pb<=pc else c))&255
        prev=line
        row=[]
        for x in range(w):
            if bd==8: v=line[x*ch:x*ch+ch]
            else: v=[(line[x*bd//8]>>(8-bd-(x*bd)%8))&((1<<bd)-1)]
            if ct==6: row.append(tuple(v))
            elif ct==3:
                idx=v[0]; al=trns[idx] if trns and idx<len(trns) else 255; row.append((*pal[idx*3:idx*3+3],al))
            elif ct==2: row.append((*v,255))
            elif ct==4: row.append((v[0],)*3+(v[1],))
            else: row.append((v[0],)*3+(255,))
        out.append(row)
    return w,h,out

AX={'west':(0,0),'east':(0,1),'down':(1,0),'up':(1,1),'north':(2,0),'south':(2,1)}
def rot(e):
    r=e.get('rotation')
    if not r: return None
    if r.get('angle',0)==0 and not any(r.get(k,0) for k in 'xyz'): return None
    return json.dumps(r,sort_keys=True)
cache={}
def tex(m,ref):
    while ref.startswith('#'): ref=m['textures'][ref[1:]]
    if ref not in cache:
        p='textures/'+ref.split(':')[-1]+'.png'
        cache[ref]=load(p) if os.path.exists(p) else None
    return cache[ref]
def color(m,e,d,pt):
    fc=e['faces'][d]; lo=[min(a,b) for a,b in zip(e['from'],e['to'])];hi=[max(a,b) for a,b in zip(e['from'],e['to'])]
    fr=lambda k:(pt[k]-lo[k])/(hi[k]-lo[k])
    u,v={'up':lambda:(fr(0),fr(2)),'down':lambda:(fr(0),1-fr(2)),'north':lambda:(1-fr(0),1-fr(1)),'south':lambda:(fr(0),1-fr(1)),'west':lambda:(fr(2),1-fr(1)),'east':lambda:(1-fr(2),1-fr(1))}[d]()
    for _ in range(fc.get('rotation',0)//90): u,v=v,1-u
    r=fc.get('uv') or [0,0,16,16]
    t=tex(m,fc['texture'])
    if not t: return None
    w,h,p=t
    if h>w and h%w==0: h=w
    x=int((r[0]+(r[2]-r[0])*u)/16*w); y=int((r[1]+(r[3]-r[1])*v)/16*h)
    return p[min(max(y,0),h-1)][min(max(x,0),w-1)]
hits=[f[len('models/block/'):-5] for f in sorted(glob.glob('models/block/**/*.json',recursive=True))]
res={}
for n in hits:
    m=json.load(open(f'models/block/{n}.json')); els=m.get('elements') or []; faces=[]
    for i,e in enumerate(els):
        lo=[min(a,b) for a,b in zip(e['from'],e['to'])];hi=[max(a,b) for a,b in zip(e['from'],e['to'])]
        for d in e.get('faces',{}):
            a,s=AX[d]; faces.append((i,d,hi[a] if s else lo[a],lo,hi,rot(e)))
    bad=0.0; pairs=0
    for x in range(len(faces)):
        for y in range(x+1,len(faces)):
            A,B=faces[x],faces[y]
            if A[0]==B[0] or A[1]!=B[1] or A[5]!=B[5] or abs(A[2]-B[2])>0.009: continue
            a,s=AX[A[1]]; o=[k for k in range(3) if k!=a]
            ov=[(max(A[3][k],B[3][k]),min(A[4][k],B[4][k])) for k in o]
            if any(h-l<0.05 for l,h in ov): continue
            diff=tot=0
            for u in range(12):
              for v in range(12):
                pt=[0,0,0]; pt[a]=A[2]
                for k,(l,h),t in zip(o,ov,(u,v)): pt[k]=l+(h-l)*(t+0.5)/12
                q=list(pt); q[a]+=0.02 if s else -0.02
                if any(rot(e)==A[5] and all(min(e['from'][k],e['to'][k])<q[k]<max(e['from'][k],e['to'][k]) for k in range(3)) for e in els): continue
                c1=color(m,els[A[0]],A[1],pt); c2=color(m,els[B[0]],B[1],pt)
                if c1 is None or c2 is None: continue
                tot+=1
                if sum(abs(p-r) for p,r in zip(c1,c2))>24: diff+=1
            if diff>3:
                area=1
                for l,h in ov: area*=h-l
                bad+=area*diff/144; pairs+=1
    if bad>=1: res[n]=(pairs,round(bad))

print(f"{len(res)} modèle(s) avec des faces superposées qui scintillent (paires, px² visibles) :")
for k,v in sorted(res.items(),key=lambda kv:-kv[1][1]): print(f"  {k} : {v[0]} paire(s), {v[1]} px²")

bad=[]
for f in sorted(glob.glob('blockstates/*.json')):
    s=json.load(open(f)); entries=[]
    for v in (s.get('variants') or {}).values(): entries+=v if isinstance(v,list) else [v]
    for p in s.get('multipart',[]): a=p['apply']; entries+=a if isinstance(a,list) else [a]
    for e in entries:
        if not (e.get('uvlock') and e['model'].startswith('dungeon_defenders:')): continue
        path='models/'+e['model'].split(':')[1]+'.json'
        if not os.path.exists(path): continue
        m=json.load(open(path))
        if m.get('elements') and m.get('texture_size',[16,16])!=[16,16]:
            bad.append(os.path.basename(f)[:-5]); break
print(f"\n{len(bad)} état(s) de bloc avec uvlock sur un modèle à atlas (faces invisibles selon l'orientation) :")
print("  "+", ".join(bad))
sys.exit(1 if res or bad else 0)
