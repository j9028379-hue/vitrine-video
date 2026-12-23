"""Compression et limitation de niveau pour une voix plus dense, sans changer débit ni hauteur."""
import hashlib,json,pathlib
import numpy as np
import soundfile as sf
from scipy.ndimage import maximum_filter1d
p=pathlib.Path(__file__).parent/'assets'
x,sr=sf.read(p/'voix-originale.mp3',dtype='float64',always_2d=True)
assert x.shape[1]==1
signal=x[:,0]
window=round(sr*.05)
sq=np.r_[0,np.cumsum(signal*signal)]
idx=np.arange(len(signal)); left=np.maximum(0,idx-window//2); right=np.minimum(len(signal),idx+window//2)
envelope=np.sqrt((sq[right]-sq[left])/np.maximum(1,right-left)+1e-15)
envelope_db=20*np.log10(envelope)
threshold=-32.0; ratio=4.0
reduction_db=-(1-1/ratio)*np.maximum(envelope_db-threshold,0)
compressed=signal*10**(reduction_db/20)
first_gain_db=-0.5-20*np.log10(np.max(np.abs(compressed)))
compressed*=10**(first_gain_db/20)
# Forte densification et limiteur anticipatif : le gain se réduit avant les crêtes,
# puis revient progressivement. Aucune modification temporelle ni tonale.
extra_gain_db=13.0
boosted=compressed*10**(extra_gain_db/20)
ceiling=10**(-0.5/20)
local_peak=maximum_filter1d(np.abs(boosted),size=round(sr*.01)|1)
required=np.minimum(1,ceiling/np.maximum(local_peak,1e-20))
gain=np.empty(len(boosted)); g=1.; release=1-np.exp(-1/(sr*.06))
for i,limit in enumerate(required):
    if limit<g:g=limit
    else:g+=release*(1-g)
    gain[i]=min(g,limit)
out=boosted*gain
assert np.max(np.abs(out))<1
sf.write(p/'voix-anglaise-dense-a-ecouter.wav',out,sr,subtype='PCM_24')
z,zsr=sf.read(p/'voix-anglaise-dense-a-ecouter.wav',dtype='float64'); assert len(z)==len(signal) and zsr==sr
rms=lambda v:float(20*np.log10(np.sqrt(np.mean(v*v))+1e-15)); peak=lambda v:float(20*np.log10(np.max(np.abs(v))+1e-15))
report={'source_file':'ElevenLabs_2026-12-23T09_27_12_Mike - Animation, Explainers & Gaming_pvc_s100_sim75_v4.mp3','source_drive_id':'1NvOZCOkUkZeyKEH7vLTo6dpTYG3L-Uyh','source_md5':hashlib.md5((p/'voix-originale.mp3').read_bytes()).hexdigest(),'output':'voix-anglaise-dense-a-ecouter.wav','sample_rate_hz':sr,'sample_count':len(signal),'duration_seconds':len(signal)/sr,'compression_threshold_dbfs':threshold,'compression_ratio':ratio,'compression_rms_window_ms':50,'compression_makeup_gain_db':first_gain_db,'additional_boost_before_limiter_db':extra_gain_db,'limiter_ceiling_dbfs':-0.5,'limiter_lookahead_window_ms':10,'limiter_release_ms':60,'peak_in_dbfs':peak(signal),'peak_out_dbfs':peak(z),'rms_in_dbfs':rms(signal),'rms_out_dbfs':rms(z),'rms_increase_db':rms(z)-rms(signal),'reference_vo_abonnement_rms_dbfs':-10.46,'speed_or_pitch_change':False,'samples_clipped':int(np.sum(np.abs(z)>=1)),'note':'Compression et limitation fortes pour approcher le niveau de la voix de référence, sans changer la vitesse ni la hauteur. Cela modifie la dynamique et peut relever le bruit de fond. Aucun échantillon écrêté.'}
(p/'mesures-audio.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
print(json.dumps(report,ensure_ascii=False,indent=2))
