#!/usr/bin/env python3
"""
HideArmor+  -  Geyser mapping generator (by GalaxyModz)

Makes an "invisible twin" for every armor / wearable item in your existing Geyser custom item
mappings (format_version 2). The twin is only used while the item is hidden with /hidearmor
(it carries the custom_model_data string "hidearmor"). It keeps the same name and inventory icon,
but it has no attachable, so Bedrock draws nothing on the body.

Usage:
  python3 make_hidden_mappings.py OUT.json  MAPPING.json [MAPPING.json ...]  [--models wearables.txt] [--tag hidearmor]

  - Every definition whose Java item is an armor piece (…_helmet, …_chestplate, …_leggings, …_boots,
    elytra, turtle_helmet) gets a twin automatically.
  - Wearables on other items (hats on paper, etc.): put their item_model ids, one per line, in a text file
    and pass it with --models.
"""
import json, sys, argparse

ARMOR_SUFFIX = ('_helmet', '_chestplate', '_leggings', '_boots')
ARMOR_ITEMS = {'minecraft:elytra', 'minecraft:turtle_helmet'}

def is_armor(java_item):
    return java_item in ARMOR_ITEMS or java_item.endswith(ARMOR_SUFFIX)

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('out'); ap.add_argument('mappings', nargs='+')
    ap.add_argument('--models', help='text file with extra wearable item_model ids (one per line)')
    ap.add_argument('--tag', default='hidearmor'); ap.add_argument('--priority', type=int, default=100)
    a = ap.parse_args()
    extra = set()
    if a.models:
        extra = {l.strip() for l in open(a.models, encoding='utf-8') if l.strip() and not l.startswith('#')}
    out = {'format_version': 2, 'items': {}}
    seen = set(); n = 0
    for f in a.mappings:
        data = json.load(open(f, encoding='utf-8'))
        if data.get('format_version') != 2:
            print(f'skip {f}: only format_version 2 is supported'); continue
        for java_item, defs in data.get('items', {}).items():
            for d in defs:
                if d.get('type') != 'definition' or 'model' not in d: continue
                if not (is_armor(java_item) or d['model'] in extra): continue
                bid = d['bedrock_identifier'] + '_hidden'
                if bid in seen: continue
                seen.add(bid)
                twin = {k: v for k, v in d.items() if k not in ('predicate', 'priority')}
                twin['bedrock_identifier'] = bid
                twin['predicate'] = {'type': 'match', 'property': 'custom_model_data', 'value': a.tag, 'index': 0}
                twin['priority'] = a.priority
                out['items'].setdefault(java_item, []).append(twin); n += 1
    json.dump(out, open(a.out, 'w', encoding='utf-8'), indent=1)
    print(f'{n} hidden twins written to {a.out}')

if __name__ == '__main__':
    main()
