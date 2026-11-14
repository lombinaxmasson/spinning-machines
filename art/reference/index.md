# RotaryCraft 模型参考图鉴

由 `art/tools/convert_techne_to_bbmodel.py` 从上层目录的 `reference/RotaryCraft-1.7.10/Models/*.java` 生成。

## 说明

- 原版模型是 Techne 导出的 Java 盒子模型，这里转成了 Blockbench `.bbmodel`，仅用于对照形状和比例。
- 坐标已转换到 Minecraft 方块模型空间（Y 向上，底面在 y=0），在 Blockbench 里和游戏内朝向一致。
- 动画件只导出构造器里的初始姿态（phi=0）；转轴、齿轮、炮塔的运行时旋转不包含在内。
- 部分模型（管道、散热鳍、炮塔等）的最终朝向由 renderer 额外变换，这里只有模型自身空间里的原始姿态。
- 贴图是内嵌的占位棋盘格，不是原版贴图；`mirror` 标志已忽略（只影响贴图左右翻转，不影响几何）。
- UV 偏移保留自原 128×128（或 128×32）图集，方便你对照原纹理坐标重画；占位棋盘格不参与发布。
- 原版模型和贴图是 All-Rights-Reserved，转换结果只作参考，不要直接发布；请在 Blockbench 里按参考重画。
- 状态列：`[ ]` = 未重画，`[x]` = 已重画。直接改这个文件即可，重新生成时会保留状态。

## 通用机器（48）

| 状态 | 模型类 | 部件 | 备注 | 输出文件 |
| :---: | --- | ---: | --- | --- |
| [ ] | ModelAerosolizer | 11 |  | [ModelAerosolizer.bbmodel](models/ModelAerosolizer.bbmodel) |
| [ ] | ModelAirGun | 45 |  | [ModelAirGun.bbmodel](models/ModelAirGun.bbmodel) |
| [ ] | ModelBaitBox | 45 | 多轴旋转 ×4 | [ModelBaitBox.bbmodel](models/ModelBaitBox.bbmodel) |
| [ ] | ModelBigFurnace | 31 |  | [ModelBigFurnace.bbmodel](models/ModelBigFurnace.bbmodel) |
| [ ] | ModelBreeder | 28 | 多轴旋转 ×11 | [ModelBreeder.bbmodel](models/ModelBreeder.bbmodel) |
| [ ] | ModelBridge | 15 |  | [ModelBridge.bbmodel](models/ModelBridge.bbmodel) |
| [ ] | ModelCannon | 29 |  | [ModelCannon.bbmodel](models/ModelCannon.bbmodel) |
| [ ] | ModelCave | 22 |  | [ModelCave.bbmodel](models/ModelCave.bbmodel) |
| [ ] | ModelCCTV | 10 |  | [ModelCCTV.bbmodel](models/ModelCCTV.bbmodel) |
| [ ] | ModelComposter | 10 |  | [ModelComposter.bbmodel](models/ModelComposter.bbmodel) |
| [ ] | ModelCVT | 12 |  | [ModelCVT.bbmodel](models/ModelCVT.bbmodel) |
| [ ] | ModelDetector | 35 |  | [ModelDetector.bbmodel](models/ModelDetector.bbmodel) |
| [ ] | ModelDisplay | 10 |  | [ModelDisplay.bbmodel](models/ModelDisplay.bbmodel) |
| [ ] | ModelDomeEmitter | 26 |  | [ModelDomeEmitter.bbmodel](models/ModelDomeEmitter.bbmodel) |
| [ ] | ModelDryingBed | 40 |  | [ModelDryingBed.bbmodel](models/ModelDryingBed.bbmodel) |
| [ ] | ModelEMP | 14 | 多轴旋转 ×7 | [ModelEMP.bbmodel](models/ModelEMP.bbmodel) |
| [ ] | ModelExtractor | 39 |  | [ModelExtractor.bbmodel](models/ModelExtractor.bbmodel) |
| [ ] | ModelFillingStation | 8 |  | [ModelFillingStation.bbmodel](models/ModelFillingStation.bbmodel) |
| [ ] | ModelFin | 21 |  | [ModelFin.bbmodel](models/ModelFin.bbmodel) |
| [ ] | ModelFraction | 24 |  | [ModelFraction.bbmodel](models/ModelFraction.bbmodel) |
| [ ] | ModelFridge | 15 |  | [ModelFridge.bbmodel](models/ModelFridge.bbmodel) |
| [ ] | ModelFullBlock | 1 |  | [ModelFullBlock.bbmodel](models/ModelFullBlock.bbmodel) |
| [ ] | ModelGasCompressor | 6 |  | [ModelGasCompressor.bbmodel](models/ModelGasCompressor.bbmodel) |
| [ ] | ModelHarvester | 15 |  | [ModelHarvester.bbmodel](models/ModelHarvester.bbmodel) |
| [ ] | ModelHeater | 34 |  | [ModelHeater.bbmodel](models/ModelHeater.bbmodel) |
| [ ] | ModelHRay | 19 |  | [ModelHRay.bbmodel](models/ModelHRay.bbmodel) |
| [ ] | ModelIodide | 7 |  | [ModelIodide.bbmodel](models/ModelIodide.bbmodel) |
| [ ] | ModelItemCannon | 19 |  | [ModelItemCannon.bbmodel](models/ModelItemCannon.bbmodel) |
| [ ] | ModelLamp | 16 |  | [ModelLamp.bbmodel](models/ModelLamp.bbmodel) |
| [ ] | ModelLandmine | 12 |  | [ModelLandmine.bbmodel](models/ModelLandmine.bbmodel) |
| [ ] | ModelMonitor | 16 |  | [ModelMonitor.bbmodel](models/ModelMonitor.bbmodel) |
| [ ] | ModelObsidian | 7 |  | [ModelObsidian.bbmodel](models/ModelObsidian.bbmodel) |
| [ ] | ModelPipePump | 14 |  | [ModelPipePump.bbmodel](models/ModelPipePump.bbmodel) |
| [ ] | ModelProjector | 12 |  | [ModelProjector.bbmodel](models/ModelProjector.bbmodel) |
| [ ] | ModelPulseFurnace | 25 |  | [ModelPulseFurnace.bbmodel](models/ModelPulseFurnace.bbmodel) |
| [ ] | ModelReservoir | 5 |  | [ModelReservoir.bbmodel](models/ModelReservoir.bbmodel) |
| [ ] | ModelScreen | 14 |  | [ModelScreen.bbmodel](models/ModelScreen.bbmodel) |
| [ ] | ModelSmokeDetector | 2 |  | [ModelSmokeDetector.bbmodel](models/ModelSmokeDetector.bbmodel) |
| [ ] | ModelSolar | 18 |  | [ModelSolar.bbmodel](models/ModelSolar.bbmodel) |
| [ ] | ModelSonicBorer | 58 |  | [ModelSonicBorer.bbmodel](models/ModelSonicBorer.bbmodel) |
| [ ] | ModelSonicWeapon | 57 |  | [ModelSonicWeapon.bbmodel](models/ModelSonicWeapon.bbmodel) |
| [ ] | ModelSpawner | 16 |  | [ModelSpawner.bbmodel](models/ModelSpawner.bbmodel) |
| [ ] | ModelSpillway | 12 |  | [ModelSpillway.bbmodel](models/ModelSpillway.bbmodel) |
| [ ] | ModelSprinkler | 10 |  | [ModelSprinkler.bbmodel](models/ModelSprinkler.bbmodel) |
| [ ] | ModelSpyCam | 7 |  | [ModelSpyCam.bbmodel](models/ModelSpyCam.bbmodel) |
| [ ] | ModelVacuum | 37 |  | [ModelVacuum.bbmodel](models/ModelVacuum.bbmodel) |
| [ ] | ModelVanDeGraff | 9 |  | [ModelVanDeGraff.bbmodel](models/ModelVanDeGraff.bbmodel) |
| [ ] | ModelVLamp | 21 | 多轴旋转 ×1 | [ModelVLamp.bbmodel](models/ModelVLamp.bbmodel) |

## 动画机器（42）

| 状态 | 模型类 | 部件 | 备注 | 输出文件 |
| :---: | --- | ---: | --- | --- |
| [ ] | ModelAggregator | 29 |  | [ModelAggregator.bbmodel](models/Animated/ModelAggregator.bbmodel) |
| [ ] | ModelBeamMirror | 7 |  | [ModelBeamMirror.bbmodel](models/Animated/ModelBeamMirror.bbmodel) |
| [ ] | ModelBedrockBreaker | 51 |  | [ModelBedrockBreaker.bbmodel](models/Animated/ModelBedrockBreaker.bbmodel) |
| [ ] | ModelBedrockBreakerV | 47 |  | [ModelBedrockBreakerV.bbmodel](models/Animated/ModelBedrockBreakerV.bbmodel) |
| [ ] | ModelBelt | 28 |  | [ModelBelt.bbmodel](models/Animated/ModelBelt.bbmodel) |
| [ ] | ModelBevel | 18 |  | [ModelBevel.bbmodel](models/Animated/ModelBevel.bbmodel) |
| [ ] | ModelCentrifuge | 31 | 多轴旋转 ×11 | [ModelCentrifuge.bbmodel](models/Animated/ModelCentrifuge.bbmodel) |
| [ ] | ModelChunkLoader | 25 |  | [ModelChunkLoader.bbmodel](models/Animated/ModelChunkLoader.bbmodel) |
| [ ] | ModelCoil | 48 |  | [ModelCoil.bbmodel](models/Animated/ModelCoil.bbmodel) |
| [ ] | ModelCompactor | 25 |  | [ModelCompactor.bbmodel](models/Animated/ModelCompactor.bbmodel) |
| [ ] | ModelCrystallizer | 29 |  | [ModelCrystallizer.bbmodel](models/Animated/ModelCrystallizer.bbmodel) |
| [ ] | ModelDefoliator | 28 |  | [ModelDefoliator.bbmodel](models/Animated/ModelDefoliator.bbmodel) |
| [ ] | ModelDistillery | 11 |  | [ModelDistillery.bbmodel](models/Animated/ModelDistillery.bbmodel) |
| [ ] | ModelDistribClutch | 34 |  | [ModelDistribClutch.bbmodel](models/Animated/ModelDistribClutch.bbmodel) |
| [ ] | ModelFan | 21 |  | [ModelFan.bbmodel](models/Animated/ModelFan.bbmodel) |
| [ ] | ModelFertilizer | 28 |  | [ModelFertilizer.bbmodel](models/Animated/ModelFertilizer.bbmodel) |
| [ ] | ModelFlywheel | 35 |  | [ModelFlywheel.bbmodel](models/Animated/ModelFlywheel.bbmodel) |
| [ ] | ModelFriction | 19 |  | [ModelFriction.bbmodel](models/Animated/ModelFriction.bbmodel) |
| [ ] | ModelGearbox | 28 | 含 ModelGearboxBase 的 11 个基础部件；多轴旋转 ×1 | [ModelGearbox.bbmodel](models/Animated/ModelGearbox.bbmodel) |
| [ ] | ModelGearbox16 | 51 | 含 ModelGearboxBase 的 11 个基础部件；多轴旋转 ×1 | [ModelGearbox16.bbmodel](models/Animated/ModelGearbox16.bbmodel) |
| [ ] | ModelGearbox4 | 35 | 含 ModelGearboxBase 的 11 个基础部件；多轴旋转 ×1 | [ModelGearbox4.bbmodel](models/Animated/ModelGearbox4.bbmodel) |
| [ ] | ModelGearbox8 | 41 | 含 ModelGearboxBase 的 11 个基础部件；多轴旋转 ×1 | [ModelGearbox8.bbmodel](models/Animated/ModelGearbox8.bbmodel) |
| [ ] | ModelGrinder | 69 | 含独立贴图 pass 64x32 | [ModelGrinder.bbmodel](models/Animated/ModelGrinder.bbmodel) |
| [ ] | ModelGrindstone | 21 |  | [ModelGrindstone.bbmodel](models/Animated/ModelGrindstone.bbmodel) |
| [ ] | ModelHighGear | 27 | 多轴旋转 ×1 | [ModelHighGear.bbmodel](models/Animated/ModelHighGear.bbmodel) |
| [ ] | ModelHydraulicPump | 44 |  | [ModelHydraulicPump.bbmodel](models/Animated/ModelHydraulicPump.bbmodel) |
| [ ] | ModelHydraulicTurbine | 21 |  | [ModelHydraulicTurbine.bbmodel](models/Animated/ModelHydraulicTurbine.bbmodel) |
| [ ] | ModelLavaMaker | 33 | 多轴旋转 ×18 | [ModelLavaMaker.bbmodel](models/Animated/ModelLavaMaker.bbmodel) |
| [ ] | ModelLawnSprinkler | 9 | 多轴旋转 ×2 | [ModelLawnSprinkler.bbmodel](models/Animated/ModelLawnSprinkler.bbmodel) |
| [ ] | ModelMagnetizer | 25 |  | [ModelMagnetizer.bbmodel](models/Animated/ModelMagnetizer.bbmodel) |
| [ ] | ModelMirror | 15 |  | [ModelMirror.bbmodel](models/Animated/ModelMirror.bbmodel) |
| [ ] | ModelMultiClutch | 42 |  | [ModelMultiClutch.bbmodel](models/Animated/ModelMultiClutch.bbmodel) |
| [ ] | ModelPileDriver | 42 | 含独立贴图 pass 64x32 | [ModelPileDriver.bbmodel](models/Animated/ModelPileDriver.bbmodel) |
| [ ] | ModelPump | 17 |  | [ModelPump.bbmodel](models/Animated/ModelPump.bbmodel) |
| [ ] | ModelRadar | 15 | 多轴旋转 ×3 | [ModelRadar.bbmodel](models/Animated/ModelRadar.bbmodel) |
| [ ] | ModelRam | 14 |  | [ModelRam.bbmodel](models/Animated/ModelRam.bbmodel) |
| [ ] | ModelSplitter | 26 |  | [ModelSplitter.bbmodel](models/Animated/ModelSplitter.bbmodel) |
| [ ] | ModelSplitter2 | 27 |  | [ModelSplitter2.bbmodel](models/Animated/ModelSplitter2.bbmodel) |
| [ ] | ModelWetter | 18 |  | [ModelWetter.bbmodel](models/Animated/ModelWetter.bbmodel) |
| [ ] | ModelWinder | 20 | 含独立贴图 pass 64x32 | [ModelWinder.bbmodel](models/Animated/ModelWinder.bbmodel) |
| [ ] | ModelWoodcutter | 102 |  | [ModelWoodcutter.bbmodel](models/Animated/ModelWoodcutter.bbmodel) |
| [ ] | ModelWorm | 50 | 多轴旋转 ×4 | [ModelWorm.bbmodel](models/Animated/ModelWorm.bbmodel) |

## 传动 / 轴（5）

| 状态 | 模型类 | 部件 | 备注 | 输出文件 |
| :---: | --- | ---: | --- | --- |
| [ ] | ModelClutch | 15 |  | [ModelClutch.bbmodel](models/Animated/ShaftOnly/ModelClutch.bbmodel) |
| [ ] | ModelCross | 24 |  | [ModelCross.bbmodel](models/Animated/ShaftOnly/ModelCross.bbmodel) |
| [ ] | ModelShaft | 13 |  | [ModelShaft.bbmodel](models/Animated/ShaftOnly/ModelShaft.bbmodel) |
| [ ] | ModelShaftV | 12 |  | [ModelShaftV.bbmodel](models/Animated/ShaftOnly/ModelShaftV.bbmodel) |
| [ ] | ModelVClutch | 21 |  | [ModelVClutch.bbmodel](models/Animated/ShaftOnly/ModelVClutch.bbmodel) |

## 引擎（9）

| 状态 | 模型类 | 部件 | 备注 | 输出文件 |
| :---: | --- | ---: | --- | --- |
| [ ] | ModelAC | 16 |  | [ModelAC.bbmodel](models/Engine/ModelAC.bbmodel) |
| [ ] | ModelCombustion | 9 |  | [ModelCombustion.bbmodel](models/Engine/ModelCombustion.bbmodel) |
| [ ] | ModelDC | 11 |  | [ModelDC.bbmodel](models/Engine/ModelDC.bbmodel) |
| [ ] | ModelHydro | 8 |  | [ModelHydro.bbmodel](models/Engine/ModelHydro.bbmodel) |
| [ ] | ModelJet | 65 | 含独立贴图 pass 64x32 | [ModelJet.bbmodel](models/Engine/ModelJet.bbmodel) |
| [ ] | ModelMicroTurbine | 64 |  | [ModelMicroTurbine.bbmodel](models/Engine/ModelMicroTurbine.bbmodel) |
| [ ] | ModelPerformance | 30 |  | [ModelPerformance.bbmodel](models/Engine/ModelPerformance.bbmodel) |
| [ ] | ModelSteam | 23 |  | [ModelSteam.bbmodel](models/Engine/ModelSteam.bbmodel) |
| [ ] | ModelWind | 24 |  | [ModelWind.bbmodel](models/Engine/ModelWind.bbmodel) |

## 炮塔（6）

| 状态 | 模型类 | 部件 | 备注 | 输出文件 |
| :---: | --- | ---: | --- | --- |
| [ ] | ModelAAGun | 18 |  | [ModelAAGun.bbmodel](models/Turret/ModelAAGun.bbmodel) |
| [ ] | ModelFlameTurret | 31 |  | [ModelFlameTurret.bbmodel](models/Turret/ModelFlameTurret.bbmodel) |
| [ ] | ModelFreezeGun | 24 |  | [ModelFreezeGun.bbmodel](models/Turret/ModelFreezeGun.bbmodel) |
| [ ] | ModelLaserGun | 21 |  | [ModelLaserGun.bbmodel](models/Turret/ModelLaserGun.bbmodel) |
| [ ] | ModelMultiCannon | 33 |  | [ModelMultiCannon.bbmodel](models/Turret/ModelMultiCannon.bbmodel) |
| [ ] | ModelRailGun | 25 | 多轴旋转 ×1 | [ModelRailGun.bbmodel](models/Turret/ModelRailGun.bbmodel) |
