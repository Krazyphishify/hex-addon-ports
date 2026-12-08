#!/usr/bin/env python3
"""Error-position driven renamer. Reads Kotlin compiler errors (file:line:col Unresolved reference 'X'),
tries candidate replacements per position across iterations. State in fix_state.json.
usage: fixloop.py <errors.txt> <src root> <state.json>"""
import json, re, sys, os
CANDS = {
 'world': ['level()', 'level'], 'dataTracker': ['entityData'], 'pos': ['blockPos', 'position()', 'clickedPos'],
 'stack': ['item', 'itemInHand'], 'multiply': ['scale', 'multiply'], 'Settings': ['Properties'],
 'styled': ['withStyle'], 'spawnEntity': ['addFreshEntity'], 'isOf': ['`is`'], 'vertex': ['addVertex'],
 'pitch': ['xRot'], 'yaw': ['yRot'], 'with': ['setValue'], 'setBlockState': ['setBlockAndUpdate', 'setBlock'],
 'ofCenter': ['atCenterOf'], 'markDirty': ['setChanged'], 'push': ['pushPose'], 'pop': ['popPose'], 'peek': ['last()'],
 'anglesSignature': ['signature.toAnglesString'], 'startDir': ['orientation'], 'angles': ['signature.toList()'],
 'negate': ['reverse()'], 'getStackInHand': ['getItemInHand'], 'getStack': ['getItem'], 'cuboid': ['box'],
 'POSITIVE_X': ['XP'], 'POSITIVE_Y': ['YP'], 'POSITIVE_Z': ['ZP'], 'NEGATIVE_X': ['XN'], 'NEGATIVE_Y': ['YN'], 'NEGATIVE_Z': ['ZN'],
 'time': ['gameTime'], 'registryKey': ['dimension()'], 'velocity': ['deltaMovement'], 'setStack': ['setItem'],
 'setPosition': ['setPos'], 'maxCount': ['stacksTo'], 'isSameItemSameTags': ['isSameItemSameComponents'],
 'cachedState': ['blockState'], 'TAU': ['TWO_PI'], 'translationKey': ['descriptionId', 'name'], 'textRenderer': ['font'],
 'spawnParticles': ['sendParticles'], 'sendContentUpdates': ['broadcastChanges'], 'isPressed': ['isDown'],
 'fromAngles': ['fromAngleString'], 'formatted': ['withStyle'], 'writeUuid': ['writeUUID'], 'readUuid': ['readUUID'],
 'readString': ['readUtf'], 'writeString': ['writeUtf'], 'getPlayerByUuid': ['getPlayerByUUID'],
 'defaultState': ['defaultBlockState()'], 'serverWorld': ['serverLevel()'], 'entityName': ['scoreboardName'],
 'standingEyeHeight': ['eyeHeight'], 'squaredDistanceTo': ['distanceToSqr'], 'updateListeners': ['sendBlockUpdated'],
 'stateManager': ['stateDefinition'], 'isReplaceable': ['canBeReplaced()'], 'expand': ['inflate'],
 'getOrEmpty': ['getOptional'], 'getAllMatches': ['getRecipesFor'], 'listAllOfType': ['getAllRecipesFor'],
 'maxCountPerStack': ['maxStackSize'], 'blockPos': ['blockPosition()', 'clickedPos', 'blockPos'],
 'Vec3d': ['Vec3'], 'Box': ['AABB'], 'MathHelper': ['Mth'], 'Text': ['Component'], 'Identifier': ['ResourceLocation'],
 'getWorld': ['level', 'getLevel'], 'isClient': ['isClientSide'], 'random': ['random'], 'server': ['server'],
 'inventory': ['inventory', 'container'], 'uuidAsString': ['stringUUID'], 'eyePos': ['eyePosition'],
 'rotationVector': ['lookAngle'], 'mainHandStack': ['mainHandItem'], 'offHandStack': ['offhandItem'],
 'isSneaking': ['isShiftKeyDown'], 'playerManager': ['playerList'], 'block': ['block'], 'fluid': ['fluidState', 'type'],
 'getBlockState': ['getBlockState'], 'boundingBox': ['boundingBox'], 'isAlive': ['isAlive'],
 'getEntitiesByClass': ['getEntitiesOfClass'], 'getOtherEntities': ['getEntities'], 'giveItemStack': ['addItem'],
 'dropStack': ['spawnAtLocation'], 'dropItem': ['drop'], 'playSoundFromEntity': ['playSound'],
 'customName': ['customName'], 'hasCustomName': ['hasCustomName'], 'isEmpty': ['isEmpty'],
 'increment': ['grow'], 'decrement': ['shrink'], 'copyWithCount': ['copyWithCount'], 'item': ['item'],
 'getPlayers': ['players'], 'players': ['players()'], 'emitGameEvent': ['gameEvent'],
 'readNbt': ['readNbt'], 'writeNbt': ['writeNbt'], 'red': ['r'], 'green': ['g'], 'blue': ['b'],
 'transformation': ['pose'], 'fromNbt': ['fromNBT'], 'getEntityById': ['getEntity'], 'getEntity': ['getEntity'],
 'createNbt': ['saveWithoutMetadata'], 'toNbt': ['save'], 'keys': ['keySet()'], 'ids': ['keySet()'],
 'getId': ['getKey'], 'entrySet': ['entrySet()'], 'isSpectator': ['isSpectator'], 'raycast': ['pick', 'clip'],
 'squaredLength': ['lengthSqr()'], 'normalize': ['normalize'], 'length': ['length'], 'crossProduct': ['cross'],
 'dotProduct': ['dot'], 'lerp': ['lerp'], 'subtract': ['subtract'], 'horizontalLength': ['horizontalDistance()'],
}
OVERRIDES = {
 'finishUsing': 'finishUsingItem', 'useOnBlock': 'useOn', 'appendTooltip': 'appendHoverText', 'getMaxUseTime': 'getUseDuration',
 'getUseAction': 'getUseAnimation', 'onStoppedUsing': 'releaseUsing', 'usageTick': 'onUseTick', 'hasGlint': 'isFoil',
 'postHit': 'hurtEnemy', 'getOutlineShape': 'getShape', 'onStateReplaced': 'onRemove', 'onPlaced': 'setPlacedBy',
 'appendProperties': 'createBlockStateDefinition', 'getPlacementState': 'getStateForPlacement', 'getRenderType': 'getRenderShape',
 'randomDisplayTick': 'animateTick', 'scheduledTick': 'tick', 'neighborUpdate': 'neighborChanged',
 'getComparatorOutput': 'getAnalogOutputSignal', 'hasComparatorOutput': 'hasAnalogOutputSignal', 'canPathfindThrough': 'isPathfindable',
 'createBlockEntity': 'newBlockEntity', 'onBreak': 'playerWillDestroy', 'getStateForNeighborUpdate': 'updateShape',
 'initDataTracker': 'defineSynchedData', 'readCustomDataFromNbt': 'readAdditionalSaveData', 'writeCustomDataToNbt': 'addAdditionalSaveData',
 'createSpawnPacket': 'getAddEntityPacket', 'onEntityHit': 'onHitEntity', 'onBlockHit': 'onHitBlock', 'buildGeometry': 'render',
 'readNbt': 'loadAdditional', 'writeNbt': 'saveAdditional', 'toUpdatePacket': 'getUpdatePacket', 'toInitialChunkDataNbt': 'getUpdateTag',
 'getTexture': 'getTextureLocation', 'canPlaceAt': 'canSurvive', 'onEntityCollision': 'entityInside', 'onSteppedOn': 'stepOn',
 'isTranslucent': 'propagatesSkylightDown', 'getOpacity': 'getLightBlock', 'onUse': 'useWithoutItem', 'useOnEntity': 'interactLivingEntity',
 'onCraft': 'onCraftedBy', 'isItemBarVisible': 'isBarVisible', 'getItemBarStep': 'getBarWidth', 'getItemBarColor': 'getBarColor',
 'getTranslationKey': 'getDescriptionId', 'canMine': 'canAttackBlock', 'getMiningSpeedMultiplier': 'getDestroySpeed',
 'onClicked': 'overrideOtherStackedOnMe', 'onStackClicked': 'overrideStackedOnOther', 'interact': 'interact', 'damage': 'hurt',
 'isAttackable': 'isAttackable', 'collidesWith': 'canCollideWith', 'isCollidable': 'canBeCollidedWith', 'handleStatus': 'handleEntityEvent',
 'onTrackedDataSet': 'onSyncedDataUpdated', 'getType': 'getRenderType', 'shouldRender': 'shouldRender', 'move': 'move',
 'hasNoGravity': 'isNoGravity', 'getNameForStat': 'getName', 'getRenderBoundingBox': 'getRenderBoundingBox',
}
errs, root, statef = sys.argv[1], sys.argv[2], sys.argv[3]
state = json.load(open(statef)) if os.path.exists(statef) else {}
edits = {}
for line in open(errs):
    m = re.match(r"e: (\S+?):(\d+):(\d+) Unresolved reference '([^']+)'", line)
    if m:
        f, ln, col, name = m.group(1), int(m.group(2)), int(m.group(3)), m.group(4)
        key = f"{f}:{ln}:{col}"
        st = state.get(key)
        if st is None:
            if name not in CANDS: continue
            st = {'orig': name, 'idx': 0}
        else:
            if st.get('cur') != name: continue
            st['idx'] += 1
            if st['idx'] >= len(CANDS[st['orig']]): continue
        cand = CANDS[st['orig']][st['idx']]
        st['cur'] = re.sub(r'[`()]', '', cand).split('.')[0]
        state[key] = st
        edits.setdefault(f, []).append((ln, col, name, cand))
    m = re.match(r"e: (\S+?):(\d+):(\d+) '([^']+)' overrides nothing", line)
    if m and m.group(4) in OVERRIDES:
        edits.setdefault(m.group(1), []).append((int(m.group(2)), int(m.group(3)), m.group(4), OVERRIDES[m.group(4)]))
n = 0
for f, es in edits.items():
    p = os.path.join(root, f)
    lines = open(p).read().split('\n')
    for ln, col, name, cand in sorted(es, key=lambda e: (e[0], -e[1])):
        l = lines[ln - 1]
        i = col - 1
        if l[i:i + len(name)] == name:
            lines[ln - 1] = l[:i] + cand + l[i + len(name):]; n += 1
        else:
            j = l.find(name, max(0, i - 2))
            if j >= 0 and abs(j - i) < 4:
                lines[ln - 1] = l[:j] + cand + l[j + len(name):]; n += 1
    open(p, 'w').write('\n'.join(lines))
json.dump(state, open(statef, 'w'))
print("edits applied:", n)
