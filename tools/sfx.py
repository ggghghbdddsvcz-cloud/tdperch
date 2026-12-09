import numpy as np, wave
from scipy.signal import butter,lfilter
R=22050; g=np.random.default_rng(7)
def t(d): return np.arange(int(R*d))/R
def sw(d,a,b): x=t(d); return np.sin(2*np.pi*np.cumsum(np.linspace(a,b,len(x)))/R)
def nz(d,lo,hi):
    b,a=butter(2,[lo/(R/2),hi/(R/2)],'band'); return lfilter(b,a,g.uniform(-1,1,len(t(d))))
def dec(x,k): return x*np.exp(-np.arange(len(x))/R*k)
def save(n,x):
    x=x.copy(); x[:20]*=np.linspace(0,1,20); x[-100:]*=np.linspace(1,0,100); x=x/np.abs(x).max()*0.85
    w=wave.open(f'app/src/main/res/raw/{n}.wav','wb'); w.setparams((1,2,R,0,'NONE','')); w.writeframes((x*32767).astype('<i2').tobytes())
save('h_flesh',dec(sw(.09,220,80),40)+dec(nz(.09,500,3000),70))
save('h_armor',dec(sum(sw(.14,f,f) for f in (1130,2710,3900)),38)*.5+dec(nz(.14,2000,8000),150))
save('h_shield',dec(sw(.16,900,1500)*(1+sw(.16,60,60)),22))
save('h_ice',dec(nz(.13,4000,9000),35)+dec(sw(.13,3100,2600),45)*.5)
save('h_goo',dec(sw(.12,300,90)*(1+.8*sw(.12,45,45)),28)+dec(nz(.12,200,900),40))
save('k_pop',dec(sw(.16,600,120),24)+dec(nz(.16,800,5000),45))
save('k_gel',dec(nz(.28,150,1200),12)+dec(sw(.28,260,50)*(1+sw(.28,28,20)),11))
save('k_air',dec(sw(.38,1400,260),6)+dec(nz(.38,1000,4000),14)*.4)
g2=dec(nz(.18,1800,7000),18); g2*=(sw(.18,55,55)>0); save('k_bug',g2+dec(sw(.18,180,90),30)*.5)
save('k_heavy',dec(sw(.45,130,35),8)+dec(nz(.45,80,900),9)*1.6)
save('k_ghost',(sw(.45,520,980)+sw(.45,527,995))*np.sin(np.pi*t(.45)/.45))
