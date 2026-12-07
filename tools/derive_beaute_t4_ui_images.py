#!/usr/bin/env python3
"""Create Android-only derivatives: orange-safe rounded screen corners and unselected Beauty T1 card."""
from __future__ import annotations
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "vitrine-video-app/src/main/assets/mockup/assets/images"

def rgb(path: Path):
    identify = subprocess.check_output(["identify", "-format", "%w %h", str(path)], text=True)
    w, h = map(int, identify.split())
    data = subprocess.check_output(["convert", str(path), "-alpha", "off", "-depth", "8", "RGB:-"])
    return w, h, data

def png_rgba(path: Path, w: int, h: int, data: bytearray):
    subprocess.run(["convert", "-size", f"{w}x{h}", "-depth", "8", "RGBA:-", str(path)],
                   input=bytes(data), check=True)

def rounded_mask(w, h, x, y, radius):
    cx = min(max(x, radius), w-1-radius)
    cy = min(max(y, radius), h-1-radius)
    dx,dy=x-cx,y-cy
    return dx*dx+dy*dy <= radius*radius

def rounded_derivative(source: Path, target: Path, radius=42):
    w,h,raw=rgb(source)
    rgba=bytearray(w*h*4)
    for y in range(h):
        for x in range(w):
            i=(y*w+x)*3; o=(y*w+x)*4
            rgba[o:o+3]=raw[i:i+3]
            rgba[o+3]=255 if rounded_mask(w,h,x,y,radius) else 0
    png_rgba(target,w,h,rgba)

def remove_card_outline(source: Path, target: Path):
    w,h,raw=rgb(source)
    pix=lambda x,y: tuple(raw[(y*w+x)*3:(y*w+x)*3+3])
    # Reference screenshot card border path (pixels in the original 861x1827 source).
    left,top,right,bottom,r=40.0,594.0,419.0,1098.0,40.0
    def sdf(x,y):
        cx=(left+right)/2; cy=(top+bottom)/2
        qx=abs(x-cx)-(right-left)/2+r
        qy=abs(y-cy)-(bottom-top)/2+r
        outside=(max(qx,0)**2+max(qy,0)**2)**0.5
        inside=min(max(qx,qy),0)
        return -(outside+inside-r)
    out=bytearray(raw)
    for y in range(480,1130):
        for x in range(15,445):
            p=pix(x,y)
            d=sdf(x,y)
            # The permanently highlighted border is the only saturated orange stroke within
            # this narrow rounded-rectangle band. Replace those pixels with the card's pale face;
            # all interior icons/text and the adjacent Avant/Après and T4 cards are outside it.
            if abs(d)<=16 and p[0]>205 and p[1]<180 and p[2]<130 and p[0]-p[1]>45:
                j=(y*w+x)*3
                out[j:j+3]=bytes((255,254,253))
    rgba=bytearray(w*h*4)
    for y in range(h):
        for x in range(w):
            i=(y*w+x)*3;o=(y*w+x)*4
            rgba[o:o+3]=out[i:i+3]
            rgba[o+3]=255 if rounded_mask(w,h,x,y,42) else 0
    png_rgba(target,w,h,rgba)

rounded_derivative(ASSETS/"home-reference.webp", ASSETS/"home-reference-android.png")
remove_card_outline(ASSETS/"beauty-ui/ecran-des-presentation-gabarit-reference.png",
                    ASSETS/"beauty-ui/ecran-des-presentation-gabarit-android.png")
print("Created alpha-corner Android derivatives; original artwork files remain unchanged.")
