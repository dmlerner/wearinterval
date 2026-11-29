#!/usr/bin/env python3
from PIL import Image, ImageDraw, ImageFont
import os

# Create app icon with interval timer design
def create_icon(size):
    img = Image.new('RGBA', (size, size), (0, 0, 0, 255))
    draw = ImageDraw.Draw(img)
    
    # Draw circular progress ring
    padding = size // 8
    draw.ellipse([padding, padding, size-padding, size-padding], 
                 outline=(0, 255, 0, 255), width=size//12)
    
    # Draw partial progress arc (blue)
    draw.arc([padding+size//20, padding+size//20, 
              size-padding-size//20, size-padding-size//20], 
             start=-90, end=45, fill=(0, 150, 255, 255), width=size//15)
    
    # Draw center number
    try:
        font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", size//3)
    except:
        font = ImageFont.load_default()
    
    text = "60"
    bbox = draw.textbbox((0, 0), text, font=font)
    text_width = bbox[2] - bbox[0]
    text_height = bbox[3] - bbox[1]
    draw.text((size//2 - text_width//2, size//2 - text_height//2), 
              text, fill=(0, 255, 0, 255), font=font)
    
    return img

# Create icons for different densities
sizes = {
    'mdpi': 48,
    'hdpi': 72,
    'xhdpi': 96,
    'xxhdpi': 144,
    'xxxhdpi': 192
}

base_path = 'app/src/main/res'

for density, size in sizes.items():
    dir_path = f'{base_path}/mipmap-{density}'
    os.makedirs(dir_path, exist_ok=True)
    
    # Round icon
    icon = create_icon(size)
    icon.save(f'{dir_path}/ic_launcher.png')
    icon.save(f'{dir_path}/ic_launcher_round.png')

print("Icons created successfully!")