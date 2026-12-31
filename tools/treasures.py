# Sinh gói dữ liệu "treasures" (rương kho báu cho quần xã mới, dùng cùng Mine Treasure). Chạy: python3 tools/treasures.py
# Mọi phần thưởng ở đây là của Swift Tweaks; chỉ gọi tên bảng bùa chung và bảng điểm của Mine Treasure, không chép gì của gói đó.
import json, os, shutil
ROOT='src/main/resources/resourcepacks/'
NS='swifttweaks'
def write(pack, path, obj):
    p=ROOT+pack+'/data/'+NS+'/'+path+'.json'; os.makedirs(os.path.dirname(p),exist_ok=True)
    open(p,'w',encoding='utf8').write(json.dumps(obj,indent=2,ensure_ascii=False)+'\n')
def count(a,b): return {"type":"minecraft:set_count","count":a if a==b else {"type":"minecraft:uniform","min":a,"max":b}}
def chance(p): return {"type":"minecraft:random_chance","chance":p}
def total(lo=None,hi=None): return {"type":"minecraft:entity_scores","entity":"this","scores":{"mt.total":{k:v for k,v in (("min",lo),("max",hi)) if v is not None}}}
# Người chơi tắt đồ riêng của Mine Treasure thì đồ riêng ở đây cũng không ra.
CUSTOM={"type":"minecraft:int_value_check","value":{"type":"score","target":{"type":"minecraft:fixed","name":"$vanilla_mode"},"score":"mt.var"},"test":0}
def entry(name,weight,a=1,b=None,when=(),mod=()):
    e={"type":"minecraft:item","name":"minecraft:"+name,"weight":weight}
    m=([count(a,b or a)] if (b or a)!=1 else [])+list(mod)
    if m: e["modifier"]=m
    w=list(when)
    if w: e["condition"]=w[0] if len(w)==1 else {"type":"minecraft:all_of","terms":w}
    return e
def table(name,weight,when=()):
    e={"type":"minecraft:loot_table","value":name,"weight":weight}; w=list(when)
    if w: e["condition"]=w[0] if len(w)==1 else {"type":"minecraft:all_of","terms":w}
    return e
def level(a,b): return {"type":"minecraft:enchant_with_levels","levels":{"type":"minecraft:uniform","min":a,"max":b},"options":"#minecraft:on_random_loot"}
CHARM={'common':.02,'rare':.02,'epic':.035,'legendary':.1}
def chest(tier,entries):
    # Số lần bốc theo tiến độ đào và mục "Loot Table Rolls" trong cài đặt Mine Treasure, thêm theo May mắn.
    rolls={"type":"minecraft:binomial","n":{"type":"minecraft:storage","storage":"mt:settings","path":"3.initial"},
           "p":{"type":"minecraft:mul","inputs":[{"type":"minecraft:from_int","input":{"type":"score","target":"this","score":"mt.total"}},1e-06]}}
    return {"pools":[{"rolls":rolls,"bonus_rolls":{"type":"minecraft:uniform","min":1,"max":6},"entries":[table("mt:charms/"+tier,1,[chance(CHARM[tier])])]+entries}]}
def text(key,color=None): return {"translate":"swifttweaks.treasure."+key,"italic":False,**({"color":color} if color else {})}
def potion(key,color,effects):
    return [{"type":"minecraft:set_components","components":{"minecraft:max_stack_size":4,"minecraft:custom_name":text(key,"gold"),
        "minecraft:potion_contents":{"custom_color":color,"custom_effects":[{"id":"minecraft:"+i,"amplifier":a,"duration":s*20} for i,a,s in effects]}}}]
def gear(key,item,lines,enchants,attributes=(),dye=None):
    comp={"minecraft:repair_cost":0,"minecraft:unbreakable":{},"minecraft:custom_name":text(key,"gold"),
        "minecraft:lore":[{"text":" "}]+[text("%s.%d"%(key,i),"gray") for i in range(lines)],"minecraft:custom_data":{"swifttweaks_treasure":key}}
    if dye is not None: comp["minecraft:dyed_color"]=dye
    mods=[{"type":"minecraft:set_components","components":comp},{"type":"minecraft:set_enchantments","enchantments":enchants}]
    if attributes:
        mods.append({"type":"minecraft:set_attributes","modifiers":[{"id":"swifttweaks:%s_%d"%(key,i),"attribute":"minecraft:"+a,"amount":v,"operation":o,"slot":s} for i,(a,v,o,s) in enumerate(attributes)]})
    return {"pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"minecraft:"+item,"modifier":mods}]}]}
def enchantment(items,slot,effects,name): return {"description":{"translate":"enchantment.swifttweaks."+name},"supported_items":items,"weight":1,"max_level":1,
    "min_cost":{"base":1000,"per_level_above_first":0},"max_cost":{"base":1000,"per_level_above_first":0},"anvil_cost":8,"slots":[slot],"effects":effects}
def flags(**f): return {"type":"minecraft:entity_properties","entity":"this","predicate":{"minecraft:flags":f}}
def u(a,b): return {"type":"minecraft:uniform","min":a,"max":b}
XP=lambda a,b,w=2: entry('experience_bottle',w,a,b)
def end(gearkey,potionkey,color,effects,box):
    return [table(NS+':treasure/gear/'+gearkey,1,[chance(.5),CUSTOM,total(600000)]),
        entry('potion',2,1,2,[CUSTOM],potion(potionkey,color,effects)),
        entry('enchanted_golden_apple',1,1,2), entry('golden_apple',2,2,4), entry('diamond_block',1,1,2), entry('netherite_scrap',1,2,4),
        entry('netherite_ingot',1,1,1,[chance(.3)]), entry('totem_of_undying',1), entry(box+'_shulker_box',1,1,1,[chance(.5)])]
B={}
B['sulfur_caves']={
 'common':[entry('sulfur',3,4,8),entry('cinnabar',3,4,8),entry('sulfur_spike',3,2,5),entry('raw_copper',2,3,6),entry('raw_iron',2,2,4),entry('gunpowder',2,2,5),entry('slime_ball',2,1,3),
   entry('glow_lichen',2,2,4),entry('spider_eye',1,1,3),XP(3,7),entry('iron_pickaxe',1,1,1,[chance(.2),total(hi=599999)],[level(8,16)]),entry('honey_bottle',1,1,2)],
 'rare':[entry('potent_sulfur',2,1,2),entry('sulfur_bricks',2,8,16),entry('cinnabar_bricks',2,8,16),entry('gold_ingot',3,2,4),entry('redstone',3,5,10),entry('lapis_lazuli',2,4,8),
   entry('amethyst_shard',2,3,6),entry('slime_block',1,1,2),entry('sulfur_cube_bucket',1,1,1,[chance(.5)]),XP(3,8,3),entry('diamond',1,1,2,[chance(.4)]),entry('iron_boots',1,1,1,[chance(.5),total(hi=699999)],[level(12,22)])],
 'epic':[entry('diamond',2,2,4),entry('gold_block',2,1,3),entry('potent_sulfur',2,2,4),entry('tnt',2,6,12),entry('slime_block',2,4,8),entry('golden_apple',2,2,3),XP(8,16,2),entry('fire_charge',2,6,12),
   entry('music_disc_bounce',1,1,1,[chance(.4)]),entry('sulfur_cube_spawn_egg',1,1,1,[CUSTOM,chance(.2),total(700000)]),entry('diamond_boots',1,1,1,[chance(.6)],[level(18,30)]),
   entry('potion',1,1,1,[CUSTOM],potion('sulfur_potion',0xD8E04A,[('jump_boost',2,60),('resistance',0,60),('fire_resistance',0,60)])),entry('netherite_scrap',1,1,2)],
 'legendary':[entry('music_disc_bounce',1),entry('slime_block',2,8,16),entry('gold_block',3,3,6)]+end('sulfur_boots','sulfur_potion',0xD8E04A,[('jump_boost',2,60),('resistance',0,60),('fire_resistance',0,60)],'yellow')}
B['dappled_forest']={
 'common':[entry('poplar_log',3,3,6),entry('orange_poplar_leaves',2,3,6),entry('red_poplar_leaves',2,3,6),entry('yellow_poplar_leaves',2,3,6),entry('poplar_sapling',2,1,2),entry('apple',2,2,4),
   entry('sweet_berries',2,3,6),entry('brown_mushroom',1,1,3),entry('red_mushroom',1,1,3),entry('leather',2,1,3),entry('bread',2,2,4,[total(hi=599999)]),XP(2,5),entry('stone_axe',1,1,1,[chance(.3),total(hi=599999)],[level(6,12)])],
 'rare':[entry('poplar_log',3,8,16),entry('honeycomb',2,2,5),entry('pumpkin',2,2,4),entry('pumpkin_pie',2,3,6),entry('emerald',3,2,4),entry('gold_ingot',2,2,4),entry('rabbit_foot',1,1,2),entry('name_tag',1),
   entry('saddle',1),XP(3,8,3),entry('iron_axe',1,1,1,[chance(.6),total(hi=699999)],[level(12,22)]),entry('diamond',1,1,2,[chance(.4)]),entry('campfire',1,1,2)],
 'epic':[entry('emerald',3,6,12),entry('golden_carrot',3,4,8),entry('golden_apple',2,2,3),entry('diamond',2,2,4),entry('gold_block',2,1,3),XP(8,16,2),entry('cake',1),entry('bee_nest',1),
   entry('diamond_axe',1,1,1,[chance(.6)],[level(18,30)]),entry('fox_spawn_egg',1,1,1,[CUSTOM,chance(.2),total(700000)]),entry('netherite_scrap',1,1,2),
   entry('potion',1,1,1,[CUSTOM],potion('dappled_potion',0xE68E30,[('speed',1,90),('haste',1,90),('saturation',0,3)]))],
 'legendary':[entry('emerald_block',2,2,4),entry('poplar_log',3,48,64),entry('golden_carrot',2,12,24)]+end('autumn_axe','dappled_potion',0xE68E30,[('speed',1,90),('haste',1,90),('saturation',0,3)],'orange')}
B['pale_garden']={
 'common':[entry('pale_oak_log',3,3,6),entry('pale_moss_block',3,3,6),entry('pale_hanging_moss',2,2,4),entry('closed_eyeblossom',2,1,3),entry('resin_clump',3,3,6),entry('pale_oak_sapling',2,1,2),
   entry('bone',2,2,4),entry('string',2,2,4),entry('candle',1,1,3),XP(2,5),entry('soul_lantern',1,1,2),entry('iron_sword',1,1,1,[chance(.2),total(hi=599999)],[level(8,16)])],
 'rare':[entry('resin_brick',3,6,12),entry('chiseled_resin_bricks',2,4,8),entry('open_eyeblossom',2,2,4),entry('ender_pearl',2,1,3),entry('gold_ingot',3,2,4),entry('emerald',2,2,4),entry('white_candle',1,2,4),
   entry('phantom_membrane',1,1,3),XP(3,8,3),entry('diamond',1,1,2,[chance(.4)]),entry('iron_chestplate',1,1,1,[chance(.5),total(hi=699999)],[level(12,22)])],
 'epic':[entry('resin_block',3,3,6),entry('ender_pearl',2,4,8),entry('diamond',2,2,4),entry('golden_apple',2,2,3),entry('gold_block',2,1,3),XP(8,16,2),entry('skeleton_skull',1),entry('creaking_heart',1),
   entry('creaking_spawn_egg',1,1,1,[CUSTOM,chance(.2),total(700000)]),entry('diamond_chestplate',1,1,1,[chance(.5)],[level(18,30)]),entry('netherite_scrap',1,1,2),
   entry('potion',1,1,1,[CUSTOM],potion('pale_potion',0xC9CFC9,[('night_vision',0,120),('regeneration',1,30),('resistance',1,30)]))],
 'legendary':[entry('resin_block',3,12,24),entry('wither_skeleton_skull',1,1,1,[chance(.6)]),entry('gold_block',2,3,6)]+end('resin_chestplate','pale_potion',0xC9CFC9,[('night_vision',0,120),('regeneration',1,30),('resistance',1,30)],'light_gray')}
B['cherry_grove']={
 'common':[entry('cherry_log',3,3,6),entry('cherry_leaves',2,3,6),entry('pink_petals',3,4,8),entry('cherry_sapling',2,1,2),entry('honey_bottle',2,1,3),entry('pink_dye',2,2,4),entry('sugar',2,2,4),
   entry('bone_meal',2,3,6),entry('bamboo',1,3,6),entry('pink_tulip',1,1,3),XP(3,7),entry('iron_leggings',1,1,1,[chance(.2),total(hi=599999)],[level(8,16)])],
 'rare':[entry('pink_petals',2,12,24),entry('honeycomb',3,3,6),entry('gold_ingot',3,2,4),entry('emerald',2,2,4),entry('amethyst_shard',2,3,6),entry('pink_candle',1,2,4),entry('cake',1),
   entry('book',2,1,1,(),[level(12,22)]),XP(3,8,3),entry('diamond',1,1,2,[chance(.4)]),entry('firework_rocket',2,4,8)],
 'epic':[entry('golden_apple',2,2,3),entry('golden_carrot',2,4,8),entry('diamond',2,2,4),entry('honey_block',2,3,6),entry('gold_block',2,1,3),XP(8,16,2),entry('book',2,1,1,(),[level(20,32)]),
   entry('diamond_leggings',1,1,1,[chance(.5)],[level(18,30)]),entry('bee_spawn_egg',1,1,1,[CUSTOM,chance(.2),total(700000)]),entry('netherite_scrap',1,1,2),
   entry('potion',1,1,1,[CUSTOM],potion('cherry_potion',0xF5A6C8,[('regeneration',1,30),('health_boost',1,120),('slow_falling',0,60)]))],
 'legendary':[entry('cherry_log',3,48,64),entry('honey_block',2,8,16),entry('book',2,1,2,(),[level(30,40)])]+end('petal_leggings','cherry_potion',0xF5A6C8,[('regeneration',1,30),('health_boost',1,120),('slow_falling',0,60)],'pink')}
ICE={
 'common':[entry('ice_crystal',3,2,4),entry('icicle',3,2,5),entry('packed_ice',3,3,6),entry('brittle_ice',2,3,6),entry('ice_ball',2,1,3),entry('snowball',2,4,8),entry('raw_iron',2,2,4),entry('coal',2,3,6),
   entry('calcite',2,4,8),XP(3,7),entry('leather_boots',1,1,1,[chance(.3)],[level(8,16)]),entry('arrow',1,4,8)],
 'rare':[entry('packed_ice_bricks',2,8,16),entry('blue_ice',2,2,4),entry('ice_ball',2,3,6),entry('ice_crystal',2,4,8),entry('gold_ingot',3,2,4),entry('redstone',2,5,10),entry('lapis_lazuli',2,4,8),
   entry('glow_ink_sac',1,2,4),XP(3,8,3),entry('diamond',1,1,2,[chance(.4)]),entry('iron_pickaxe',1,1,1,[chance(.6),total(hi=699999)],[level(12,22)])],
 'epic':[entry('blue_ice',3,8,16),entry('diamond',2,2,4),entry('golden_apple',2,2,3),entry('gold_block',2,1,3),XP(8,16,2),entry('ice_ball',2,8,16),entry('music_disc_flurry',1,1,1,[chance(.4)]),
   entry('frostbite_spawn_egg',1,1,1,[CUSTOM,chance(.2),total(700000)]),entry('diamond_pickaxe',1,1,1,[chance(.6)],[level(18,30)]),entry('netherite_scrap',1,1,2),
   entry('potion',1,1,1,[CUSTOM],potion('ice_potion',0x6FC6FF,[('strength',0,90),('absorption',1,90),('water_breathing',0,90)]))],
 'legendary':[entry('music_disc_flurry',1),entry('blue_ice',3,24,40),entry('ice_ball',2,12,16)]+end('crystal_pickaxe','ice_potion',0x6FC6FF,[('strength',0,90),('absorption',1,90),('water_breathing',0,90)],'light_blue')}
def armor(points,tough,slot): return [('armor',points,'add_value',slot),('armor_toughness',tough,'add_value',slot)]
PROT={"minecraft:protection":u(2,5),"minecraft:projectile_protection":u(1,4),"minecraft:blast_protection":u(1,4)}
GEAR={
 'sulfur_boots':gear('sulfur_boots','leather_boots',2,PROT,armor(3,2.5,'feet')+[('bounciness',.8,'add_value','feet'),('fall_damage_multiplier',-.8,'add_multiplied_total','feet')],0xD8D34A),
 'autumn_axe':gear('autumn_axe','diamond_axe',2,{"swifttweaks:autumn_wind":1,"minecraft:sharpness":u(3,6),"minecraft:efficiency":u(4,6)}),
 'resin_chestplate':gear('resin_chestplate','leather_chestplate',2,{"swifttweaks:stillness":1,**PROT},armor(8,2.5,'chest'),0xE0702A),
 'petal_leggings':gear('petal_leggings','leather_leggings',2,{"swifttweaks:petal_fall":1,**PROT},armor(6,2.5,'legs'),0xF5A6C8)}
ENCH={
 # Đánh trúng: có lúc gió lá thổi, mình nhanh nhẹn, địch yếu đi.
 'autumn_wind':enchantment('#minecraft:enchantable/weapon','mainhand',{"minecraft:post_attack":[
   {"enchanted":"attacker","affected":"attacker","requirements":chance(.3),"effect":{"type":"minecraft:all_of","effects":[
     {"type":"minecraft:apply_mob_effect","to_apply":"minecraft:speed","min_duration":4,"max_duration":4,"min_amplifier":1,"max_amplifier":1},
     {"type":"minecraft:apply_mob_effect","to_apply":"minecraft:haste","min_duration":4,"max_duration":4,"min_amplifier":1,"max_amplifier":1}]}},
   {"enchanted":"attacker","affected":"victim","requirements":chance(.3),"effect":{"type":"minecraft:all_of","effects":[
     {"type":"minecraft:apply_mob_effect","to_apply":"minecraft:weakness","min_duration":4,"max_duration":4,"min_amplifier":0,"max_amplifier":0},
     {"type":"minecraft:spawn_particles","particle":{"type":"minecraft:orange_poplar_leaves"},"horizontal_position":{"type":"in_bounding_box"},"vertical_position":{"type":"in_bounding_box"},"horizontal_velocity":{},"vertical_velocity":{}}]}}]},'autumn_wind'),
 # Khom người: đứng im như con Creaking, đỡ thêm gần một nửa sát thương.
 'stillness':enchantment('#minecraft:enchantable/chest_armor','chest',{"minecraft:damage_protection":[{"effect":{"type":"minecraft:add","value":10},
   "requirements":{"type":"minecraft:all_of","terms":[flags(is_sneaking=True),{"type":"minecraft:damage_source_properties","predicate":{"tags":[{"id":"#minecraft:bypasses_invulnerability","expected":False}]}}]}}]},'stillness'),
 # Khom người lúc đang rơi: rơi chậm như cánh hoa.
 'petal_fall':enchantment('#minecraft:enchantable/leg_armor','legs',{"minecraft:tick":[{"requirements":flags(is_sneaking=True,is_on_ground=False),
   "effect":{"type":"minecraft:all_of","effects":[{"type":"minecraft:apply_mob_effect","to_apply":"minecraft:slow_falling","min_duration":.5,"max_duration":.5,"min_amplifier":0,"max_amplifier":0},
     {"type":"minecraft:spawn_particles","particle":{"type":"minecraft:cherry_leaves"},"horizontal_position":{"type":"in_bounding_box"},"vertical_position":{"type":"in_bounding_box"},"horizontal_velocity":{},"vertical_velocity":{}}]}}]},'petal_fall')}
TIERS=['common','rare','epic','legendary']
def advancement(biome,icon,gearkey,gearitem):
    show=lambda key,frame,icon,args: {"icon":{"id":"minecraft:"+icon},"title":{"translate":"advancement.swifttweaks.%s.title"%key},"description":{"translate":"advancement.swifttweaks.%s.description"%key},"frame":frame}
    first={"parent":"mt:display/_stats/common/1","display":show(biome,"task",icon,None),
      "criteria":{t:{"trigger":"minecraft:player_generates_container_loot","conditions":{"loot_tables":"%s:treasure/%s/%s"%(NS,biome,t)}} for t in TIERS},"requirements":[TIERS]}
    item={"parent":NS+":treasure/"+biome,"display":show(gearkey,"challenge",gearitem,None),
      "criteria":{"got":{"trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":"minecraft:"+gearitem,"predicates":{"minecraft:custom_data":'{swifttweaks_treasure:"%s"}'%gearkey}}]}}}}
    return first,item
def pack(name,desc,biomes):
    shutil.rmtree(ROOT+name,ignore_errors=True); os.makedirs(ROOT+name)
    open(ROOT+name+'/pack.mcmeta','w',encoding='utf8').write(json.dumps({"pack":{"description":desc,"min_format":90,"max_format":9999}},indent=2,ensure_ascii=False)+'\n')
    for b,(tiers,icon,g,item) in biomes.items():
        for t in TIERS: write(name,'loot_table/treasure/%s/%s'%(b,t),chest(t,tiers[t]))
        a,i=advancement(b,icon,g,item); write(name,'advancement/treasure/'+b,a); write(name,'advancement/treasure/'+g,i)
pack('treasures','Rương kho báu cho quần xã mới (cần Mine Treasure)',{'sulfur_caves':(B['sulfur_caves'],'sulfur','sulfur_boots','leather_boots'),'dappled_forest':(B['dappled_forest'],'poplar_sapling','autumn_axe','diamond_axe'),
  'pale_garden':(B['pale_garden'],'open_eyeblossom','resin_chestplate','leather_chestplate'),'cherry_grove':(B['cherry_grove'],'pink_petals','petal_leggings','leather_leggings')})
for k,v in GEAR.items(): write('treasures','loot_table/treasure/gear/'+k,v)
# Phù phép nằm trong dữ liệu chính của mod, luôn nạp: tắt tính năng hay gỡ Mine Treasure thì đồ đã có vẫn đọc được.
for k,v in ENCH.items():
    p='src/main/resources/data/'+NS+'/enchantment/'+k+'.json'; os.makedirs(os.path.dirname(p),exist_ok=True)
    open(p,'w',encoding='utf8').write(json.dumps(v,indent=2,ensure_ascii=False)+'\n')
# Hang băng chỉ có từ 26.4.
pack('treasures_ice','Rương kho báu Hang động băng (cần Mine Treasure, 26.4)',{'ice_caves':(ICE,'ice_crystal','crystal_pickaxe','diamond_pickaxe')})
write('treasures_ice','loot_table/treasure/gear/crystal_pickaxe',gear('crystal_pickaxe','diamond_pickaxe',2,{"minecraft:efficiency":u(5,7),"minecraft:fortune":u(3,4)},[('attack_damage',4,'add_value','mainhand'),('attack_speed',-2.8,'add_value','mainhand'),('block_interaction_range',2,'add_value','mainhand'),('mining_efficiency',10,'add_value','mainhand')]))
