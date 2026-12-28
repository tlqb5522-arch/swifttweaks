"""Sinh ba gói dữ liệu về dân làng trong src/main/resources/resourcepacks/. Chạy: python3 tools/villages.py"""
import json, os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/resourcepacks')
shutil.rmtree(R, ignore_errors=True)
def w(pack, path, o):
    p = os.path.join(R, pack, path); os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8', newline='\n') as f: f.write(json.dumps(o, indent=2, ensure_ascii=False) + '\n')
def pack(n, text): w(n, 'pack.mcmeta', {'pack': {'description': text, 'min_format': 90, 'max_format': 9999}})
def trade(p, path, o): w(p, f'data/swifttweaks/villager_trade/{path}.json', o)
def tag(p, path, values): w(p, f'data/{path}.json', {'values': values})
def lives_in(where): return {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:predicates': {'minecraft:villager/variant': where}}}
opt = lambda i: {'id': i, 'required': False}
ST, MC = 'swifttweaks:', 'minecraft:'

# ---- Sách theo vùng ----
# Thường: cấp 1 đến 3. Đặc sản: cấp cao nhất, luôn có. Sách vùng khác: cấp 3 và 4, giá gấp đôi.
COMMON = {
    'desert': 'fire_protection thorns infinity quick_charge piercing multishot',
    'jungle': 'feather_falling projectile_protection power mynethersdelight:poaching',
    'plains': 'punch smite bane_of_arthropods density breach',
    'savanna': 'knockback sweeping_edge lunge farmersdelight:backstabbing',
    'snow': 'aqua_affinity looting frost_walker luck_of_the_sea lure',
    'swamp': 'depth_strider respiration loyalty impaling riptide',
    'taiga': 'blast_protection fire_aspect flame channeling',
}
SPECIAL = {'desert': ('efficiency', 5), 'jungle': ('unbreaking', 3), 'plains': ('protection', 4), 'savanna': ('sharpness', 5), 'snow': ('silk_touch', 1), 'swamp': ('mending', 1), 'taiga': ('fortune', 3)}
PRICE = {1: (12, 16), 3: (14, 16), 4: (18, 18), 5: (20, 20)}      # giá thấp nhất, cộng thêm ngẫu nhiên
CURSES = ['binding_curse', 'vanishing_curse']                      # chỉ gặp ở sách vùng khác
def enchants(names): return [opt(n) if ':' in n else MC + n for n in names]
B = 'village_books'
pack(B, 'Sách phù phép theo vùng của dân làng')
def book(where, modifier, count, xp, double=None):
    return {'wants': {'id': 'minecraft:emerald', 'count': count}, 'additional_wants': {'id': 'minecraft:book'}, 'gives': {'id': 'minecraft:enchanted_book'}, 'max_uses': 12, 'reputation_discount': 0.2, **({'xp': xp} if xp else {}),
        'merchant_predicate': lives_in(MC + where), **({'double_trade_price_enchantments': double} if double else {}),
        'given_item_modifier': [modifier, {'type': 'minecraft:filtered', 'item_filter': {'items': 'minecraft:enchanted_book', 'predicates': {'minecraft:stored_enchantments': [{}]}}, 'on_fail': {'type': 'minecraft:discard'}}]}
def random_book(options): return {'type': 'minecraft:enchant_randomly', 'include_additional_cost_component': True, 'only_compatible': False, 'options': options}
XP = {1: None, 2: 5, 3: 10, 4: 15, 5: 30}
levels = {i: [] for i in XP}
for r in COMMON:
    E = f'swifttweaks/tags/enchantment/village/{r}/'
    names = COMMON[r].split(); others = [x for o in COMMON if o != r for x in COMMON[o].split()]
    tag(B, E + 'common', enchants(names)); tag(B, E + 'far', enchants(others + CURSES)); tag(B, E + 'far_special', enchants([SPECIAL[o][0] for o in SPECIAL if o != r]))
    for lv in (1, 2, 3):
        trade(B, f'librarian/{lv}/{r}', book(r, random_book(f'#{ST}village/{r}/common'), 0, XP[lv])); levels[lv].append(f'{ST}librarian/{lv}/{r}')
    for lv, t in ((3, 'far'), (4, 'far_special')):
        trade(B, f'librarian/{lv}/{r}_far', book(r, random_book(f'#{ST}village/{r}/{t}'), 0, XP[lv], f'#{ST}village/{r}/{t}')); levels[lv].append(f'{ST}librarian/{lv}/{r}_far')
    e, top = SPECIAL[r]; lo, more = PRICE[top]
    trade(B, f'librarian/5/{r}', book(r, {'type': 'minecraft:set_enchantments', 'enchantments': {MC + e: top}}, {'type': 'minecraft:add', 'inputs': [lo, {'type': 'minecraft:uniform', 'min': 0, 'max': more}]}, XP[5])); levels[5].append(f'{ST}librarian/5/{r}')
for lv, v in levels.items(): tag(B, f'minecraft/tags/villager_trade/librarian/level_{lv}', v)
# Sách bất kỳ của game chỉ còn cho dân làng kiểu lạ của mod khác.
for lv in (1, 2, 3, 4):
    n = 'emerald_book_and_enchanted_book' if lv == 4 else 'emerald_and_book_enchanted_book'
    o = book('plains', random_book('#minecraft:tradeable'), 0, XP[lv], '#minecraft:double_trade_price'); o['merchant_predicate'] = {'type': 'minecraft:inverted', 'term': lives_in([MC + r for r in COMMON])}
    w(B, f'data/minecraft/villager_trade/librarian/{lv}/{n}.json', o)

# ---- Nông dân mua cây của Garden Delight: mỗi vùng ba loại, ở cấp 1, 2, 3 ----
F = 'garden_buyers'
pack(F, 'Nông dân mua nông sản của Garden Delight')
CROPS = {
    'desert': [('sesame_seeds', 28), ('dragon_fruit', 8), ('cassava', 16)],
    'jungle': [('banana', 14), ('turmeric', 18), ('jackfruit', 3)],
    'plains': [('mung_beans', 26), ('green_onion', 20), ('yardlong_beans', 14)],
    'savanna': [('purple_sugarcane', 20), ('guava', 10), ('bottle_gourd', 6)],
    'snow': [('kale', 16), ('white_radish', 14), ('mustard_greens', 16)],
    'swamp': [('water_spinach', 20), ('lotus_root', 10), ('taro', 16)],
    'taiga': [('strawberry', 16), ('mustard_greens', 16), ('tea_leaves', 22)],
}
buy = {1: [], 2: [], 3: []}
for r, crops in CROPS.items():
    for lv, (crop, count) in enumerate(crops, 1):
        trade(F, f'farmer/{lv}/{r}_{crop}', {'wants': {'id': 'gardendelight:' + crop, 'count': count}, 'gives': {'id': 'minecraft:emerald'}, 'max_uses': 16 if lv == 1 else 12, 'reputation_discount': 0.05, 'xp': (2, 10, 20)[lv - 1], 'merchant_predicate': lives_in(MC + r)})
        buy[lv].append(f'{ST}farmer/{lv}/{r}_{crop}')
for lv, v in buy.items(): tag(F, f'minecraft/tags/villager_trade/farmer/level_{lv}', v)

# ---- Làng rừng nhiệt đới, đầm lầy của Repurposed Structures: cứ mỗi ô lớn có quần xã đó thì đặt một làng (OnePerArea) ----
V = 'more_villages'
pack(V, 'Làng rừng nhiệt đới và đầm lầy dày hơn')
for i, (kind, spacing) in enumerate((('jungle', 40), ('swamp', 40))):
    w(V, f'data/swifttweaks/worldgen/structure_set/{kind}_villages.json', {
        'structures': [{'structure': 'repurposed_structures:village_' + kind, 'weight': 1}],
        'placement': {'type': ST + 'one_per_area', 'salt': 731905264 + i, 'spacing': spacing, 'separation': 12, 'biomes': f'#repurposed_structures:has_structure/villages/{kind}',
                      'avoid': ['minecraft:villages', 'repurposed_structures:villages_overworld']}})
