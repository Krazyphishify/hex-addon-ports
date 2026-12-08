import re,glob,sys
OV={'appendTooltip':'appendHoverText','createBlockEntity':'newBlockEntity','writeCustomDataToNbt':'addAdditionalSaveData','readCustomDataFromNbt':'readAdditionalSaveData',
'initDataTracker':'defineSynchedData','toUpdatePacket':'getUpdatePacket','toInitialChunkDataNbt':'getUpdateTag','onTrackedDataSet':'onSyncedDataUpdated',
'getPlacementState':'getStateForPlacement','getMaxUseTime':'getUseDuration','appendProperties':'createBlockStateDefinition','randomDisplayTick':'animateTick',
'isItemBarVisible':'isBarVisible','getItemBarStep':'getBarWidth','getItemBarColor':'getBarColor','getStateForNeighborUpdate':'updateShape','getOutlineShape':'getShape',
'finishUsing':'finishUsingItem','createSpawnPacket':'getAddEntityPacket','useOnEntity':'interactLivingEntity','usageTick':'onUseTick','onStoppedUsing':'releaseUsing',
'onStateReplaced':'onRemove','onStackClicked':'overrideStackedOnOther','onPlaced':'setPlacedBy','onEntityHit':'onHitEntity','onBreak':'playerWillDestroy','onBlockHit':'onHitBlock',
'handleStatus':'handleEntityEvent','getUseAction':'getUseAnimation','getMaxCountPerStack':'getMaxStackSize','getComparatorOutput':'getAnalogOutputSignal','canPathfindThrough':'isPathfindable',
'getDragInWater':'getWaterInertia','tryPickup':'tryPickup','getOutput':'getResultItem','craft':'assemble','fits':'canCraftInDimensions','getSerializer':'getSerializer',
'tryFillWithFluid':'placeLiquid','getHitSound':'getDefaultHitGroundSoundEvent','size':'getContainerSize','canPlayerUse':'stillValid','getStack':'getItem','setStack':'setItem','removeStack':'removeItem','clear':'clearContent'}
CALL=[(r'\.get\(([A-Z][A-Z_]+|[A-Za-z]+\.[A-Z][A-Z_]+)\)',r'.getValue(\1)'),(r'\.with\(([A-Z][A-Z_]*|[A-Za-z]+\.[A-Z][A-Z_]+),',r'.setValue(\1,'),
(r'Properties\.copy\(',r'Properties.ofFullCopy('),(r'Fluids\.WATER\.getStill\(',r'Fluids.WATER.getSource('),(r'\.getTickRate\(',r'.getTickDelay('),
(r'Containers\.spawn\(',r'Containers.dropContents('),(r'AbstractContainerMenu\.calculateComparatorOutput\(',r'AbstractContainerMenu.getRedstoneSignalFromContainer('),
(r'\bctx\.side\b','ctx.clickedFace'),(r'\bctx\.level\(\)','ctx.level'),(r'\bctx\.blockPosition\(\)','ctx.clickedPos'),(r'\bctx\.blockPos\b','ctx.clickedPos'),(r'\bctx\.horizontalPlayerFacing\b','ctx.horizontalDirection'),
(r'\bdataTracker\.','entityData.'),(r'\.startTracking\(',r'.define('),(r'DataTracker\.registerData\(','SynchedEntityData.defineId('),(r'\.level\(\)\?','.level?'),(r'\bthis\.level\(\)!!','this.level!!')]
files=sys.argv[1:] or glob.glob('**/*.kt',recursive=True)
for p in files:
    s=open(p).read(); o=s
    for a,b in OV.items():
        s=re.sub(r'(override fun (?:<[^>]*> )?)'+a+r'\(',r'\g<1>'+b+'(',s)
        s=re.sub(r'super\.'+a+r'\(','super.'+b+'(',s)
    for a,b in CALL: s=re.sub(a,b,s)
    if s!=o: open(p,'w').write(s); print('changed',p)
