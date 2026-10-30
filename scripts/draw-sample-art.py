from PIL import Image, ImageDraw
from pathlib import Path
# Original integer-grid sample art; no external artwork or fonts.
root=Path(__file__).resolve().parents[1]/'src/main/resources/assets'
def sprite(name,draw):
 im=Image.new('RGBA',(32,32)); d=ImageDraw.Draw(im);draw(d);p=root/'trash'/f'{name}.png';p.parent.mkdir(parents=True,exist_ok=True);im.save(p)
def banana(d):
 d.polygon([(14,5),(18,5),(17,13),(24,21),(28,21),(27,25),(22,25),(16,19),(12,25),(5,27),(3,24),(8,21),(12,14)],fill='#433e32')
 d.polygon([(14,7),(16,7),(15,14),(23,23),(26,23),(23,24),(15,17),(11,24),(5,25),(10,21),(13,14)],fill='#e7bc55')
 d.line([(15,8),(14,15),(9,22)],fill='#fff0a3',width=2)
 d.polygon([(15,15),(18,19),(16,23),(13,25),(12,23)],fill='#f6db80')
def bottle(d):
 d.rectangle((13,3,19,6),fill='#183b54');d.rectangle((14,3,18,4),fill='#5ba8c3')
 d.polygon([(12,7),(20,7),(20,10),(23,13),(23,27),(21,29),(11,29),(9,27),(9,13),(12,10)],fill='#264b62')
 d.polygon([(13,8),(19,8),(19,11),(21,14),(21,26),(20,27),(12,27),(11,26),(11,14),(13,11)],fill='#b8dbe0')
 d.rectangle((13,12,14,25),fill='#eef3e7');d.rectangle((11,17,21,21),fill='#6f9eaf');d.line((12,23,20,23),fill='#e5f1ec',width=1)
def wrapper(d):
 d.polygon([(5,7),(9,8),(11,6),(14,8),(17,6),(21,8),(25,6),(26,25),(23,26),(20,24),(17,26),(14,24),(10,26),(6,24)],fill='#393b50')
 d.polygon([(7,10),(24,9),(24,23),(8,23)],fill='#a47775');d.rectangle((8,12,22,20),fill='#d4b097')
 d.rectangle((12,14,19,17),fill='#f1dfba');d.line((7,8,23,8),fill='#e2cbb2');d.line((8,24,23,24),fill='#796073')
for name,draw in [('banana-peel',banana),('plastic-bottle',bottle),('snack-wrapper',wrapper)]:sprite(name,draw)
# One matched shallow-frontal bin system. Category text/symbols are JavaFX nodes.
for name,color,light in [('green','#267853','#68b380'),('blue','#236caa','#63acdb'),('gray','#536776','#9eaeb8'),('amber','#b97c21','#f3bd55')]:
 im=Image.new('RGBA',(64,64));d=ImageDraw.Draw(im)
 d.polygon([(8,17),(56,17),(53,61),(11,61)],fill='#102b3b');d.rectangle((12,19,51,58),fill=color)
 d.rectangle((15,23,18,56),fill=light);d.rectangle((48,21,51,57),fill='#193b4a')
 d.polygon([(9,5),(55,5),(61,17),(60,23),(4,23),(3,17)],fill='#112d3c')
 d.polygon([(11,7),(53,7),(58,17),(6,17)],fill=light);d.rectangle((7,18,57,20),fill=color)
 d.polygon([(15,10),(49,10),(52,15),(12,15)],fill='#071b29')
 p=root/'bins'/f'{name}.png';p.parent.mkdir(parents=True,exist_ok=True);im.resize((32,32),Image.Resampling.NEAREST).save(p)
