"""Check production artifacts after ./gradlew build (Python 3.11+)."""

import json
import tomllib
from hashlib import sha256
from pathlib import Path
from zipfile import ZipFile

MOD = 'smarthome_appliances'
LIGHTS = {'lamp', 'led_panel', 'smooth_led_panel'}
COLORS = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
DESCRIPTORS = {'fabric.mod.json', 'META-INF/mods.toml', 'META-INF/neoforge.mods.toml'}
VERSION = next(line.split('=')[1].strip() for line in Path('gradle.properties').read_text().splitlines() if line.startswith('modVersion'))


def check(game, part):
    modern = game == '1.21.1'
    fabric = part == 'fabric'
    loader = 'neoforge' if modern and not fabric else part
    jar = Path(f'projects/{part}/versions/{game}/build/libs/{MOD}-{part}-{game}-{VERSION}.jar')
    with ZipFile(jar) as archive:
        names = set(archive.namelist())
        assert len(names) == len(archive.namelist())
        assert not any('/template/' in n or '.cache/' in n for n in names)
        descriptor = 'fabric.mod.json' if fabric else ('META-INF/neoforge.mods.toml' if modern else 'META-INF/mods.toml')
        assert names & DESCRIPTORS == {descriptor}
        raw = archive.read(descriptor).decode()
        assert '${' not in raw
        assert 'pack.png' in names and json.loads(archive.read('pack.mcmeta'))['pack']['pack_format'] == (34 if modern else 15)
        for language in ('en_us', 'uk_ua'):
            assert json.loads(archive.read(f'assets/{MOD}/lang/{language}.json'))
        if fabric:
            meta = json.loads(raw)
            assert meta['id'] == MOD and meta['version'] == VERSION
            assert meta['depends']['minecraft'] == game and meta['depends']['java'] == ('>=21' if modern else '>=17')
            assert {'fabric-api', 'fabricloader', 'fabric-language-kotlin', 'broccolium'} <= meta['depends'].keys()
            for kind in ('main', 'client', 'fabric-datagen'):
                assert meta['entrypoints'][kind][0]['value'].replace('.', '/') + '.class' in names
            assert meta['accessWidener'] in names
            nested = [entry['file'] for entry in meta['jars']]
        else:
            meta = tomllib.loads(raw)
            assert meta['modLoader'] == 'kotlinforforge' and meta['mods'][0]['modId'] == MOD
            assert meta['mods'][0]['version'] == VERSION
            deps = {d['modId']: d['versionRange'] for d in meta['dependencies'][MOD]}
            assert deps.keys() == {loader, 'minecraft', 'broccolium'}
            assert deps['minecraft'] == f'[{game},{game[:-1]}2)'
            assert 'META-INF/accesstransformer.cfg' in names
            nested = [entry['path'] for entry in json.loads(archive.read('META-INF/jarjar/metadata.json'))['jars']]
        assert len(nested) == 1 and f'broccolium-{part}-{game}-' in nested[0] and nested[0] in names
        classes = 'site/siredvin/smarthome/'
        entry = archive.read(classes + ('FabricMod' if fabric else 'ForgeMod') + '.class')
        assert int.from_bytes(entry[6:8], 'big') == (65 if modern else 61)
        if not fabric:
            assert (b'Lnet/neoforged/fml/common/Mod;' if modern else b'Lnet/minecraftforge/fml/common/Mod;') in entry
            assert b'EventBusSubscriber;' in archive.read(classes + 'ForgeModClient.class')
        assert (classes + 'common/item/ColoredRecipe.class' in names) == (not modern)
        assert classes + 'client/render/SmartScrewdriverRenderingLayer.class' in names
        assert classes + 'common/blockentity/SwitchBlockEntity.class' in names
        for block in LIGHTS | {'switch'}:
            assert f'assets/{MOD}/blockstates/{block}.json' in names
        for item in LIGHTS | {'switch', 'smart_screwdriver'}:
            assert f'assets/{MOD}/models/item/{item}.json' in names
        for tag in ('block', 'item'):
            path = f'data/{MOD}/tags/{tag if modern else tag + "s"}/light_block.json'
            assert set(json.loads(archive.read(path))['values']) == {f'{MOD}:{block}' for block in LIGHTS}
        folder = f'data/{MOD}/' + ('recipe/' if modern else 'recipes/')
        recipes = {Path(n).stem: json.loads(archive.read(n)) for n in names if n.startswith(folder) and n.endswith('.json')}
        assert len(recipes) == 99 and {'lamp', 'led_panel', 'switch'} <= recipes.keys()
        for color in COLORS:
            for pattern in ('lamp_{}', 'lamp_{}_8', 'led_panel_{}', 'led_panel_{}_8', 'smooth_led_panel_{}', 'led_panel_{}_back'):
                recipe = recipes[pattern.format(color)]
                result = recipe['result']
                count = 8 if pattern.endswith('_8') else 1
                assert result.get('count', 1) == count
                item = 'lamp' if pattern.startswith('lamp') else 'smooth_led_panel' if pattern.startswith('smooth') else 'led_panel'
                assert result['id' if modern else 'item'] == f'{MOD}:{item}'
                if modern:
                    assert result['components']['minecraft:block_state']['color'] == color
                else:
                    assert recipe['type'] == MOD + ':colored' and recipe['color'] == color
                if pattern.startswith('smooth') or pattern.endswith('back'):
                    ingredient, = recipe['ingredients']
                    kind = 'components' if modern else 'nbt'
                    assert ingredient['fabric:type' if fabric else 'type'] == f'{loader}:{kind}'
                    source = 'led_panel' if item == 'smooth_led_panel' else 'smooth_led_panel'
                    assert ingredient.get('base', ingredient)['items' if modern and not fabric else 'item'] == f'{MOD}:{source}'
                    if modern:
                        assert ingredient['components'] == {'minecraft:block_state': {'color': color}}
                    elif color == 'white':
                        assert 'nbt' not in ingredient
                    elif fabric:
                        assert ingredient['nbt']['BlockStateTag']['color'] == color
                    else:
                        assert f'color:"{color}"' in ingredient['nbt']
                else:
                    assert recipe['ingredients'] == [{'item': f'{MOD}:{item}'}] * count + [{'item': f'minecraft:{color}_dye'}]
    print(jar.name, sha256(jar.read_bytes()).hexdigest(), len(recipes), 'recipes', nested[0])


if __name__ == '__main__':
    if not __debug__:
        raise SystemExit('Run without -O: verification needs assertions')
    for version in ('1.20.1', '1.21.1'):
        for module in ('fabric', 'forge'):
            check(version, module)
