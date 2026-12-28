package net.mt1006.mocap.test;

import net.minecraft.server.level.ServerLevel;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.mocap.playing.playable.SceneFile;
import net.mt1006.mocap.mocap.files.SceneData;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
//?} elif <1.21.3 {
/*import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
*///?} elif >=1.21.3 && <26.2 {
/*import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
*///?}
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
//? if >=1.21.11 {
import net.minecraft.world.entity.monster.skeleton.Skeleton;
//?} elif <1.21.11 {
/*import net.minecraft.world.entity.monster.Skeleton;
*///?}
import net.minecraft.world.entity.projectile.FishingHook;
//? if >=1.21.11 {
import net.minecraft.world.item.Item;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.utils.FakePlayer;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/** Tests for problems reported by players. */
public class MocapReportedBugsTest extends MocapTestBase
{
	@Override protected void runTests()
	{
		//? if >=1.21.11 {
		command("gamerule spawn_mobs false");
		//?} elif <1.21.11 {
		/*command("gamerule doMobSpawning false");
		*///?}
		command("kill @e[type=!player]");

		test("furnace", this::testFurnace);
		test("itemUse", this::testItemUse);
		test("chestContents", this::testChestContents);
		test("signText", this::testSignText);
		test("containers", this::testContainers);
		test("hoppersAndCauldrons", this::testHoppersAndCauldrons);
		test("entityData", this::testEntityData);
		test("effectsWater", this::testEffectsWater);
		test("effectsSand", this::testEffectsSand);
		test("effectsRedstone", this::testEffectsRedstone);
		test("effectsButton", this::testEffectsButton);
		test("effectsPiston", this::testEffectsPiston);
		test("effectsPlacedRedstone", this::testEffectsPlacedRedstone);
		test("effectsOthers", this::testEffectsOthers);
		test("defaultHitting", this::testDefaultHitting);
		test("physicsPath", this::testPhysicsPath);
		test("blockTrackingDistance", this::testBlockTrackingDistance);
		//? if >=1.20.6 {
		test("playerScale", this::testPlayerScale);
		//?}
		test("hiddenEntities", this::testHiddenEntities);
		test("allowEveryone", this::testAllowEveryone);
		test("explosion", this::testExplosion);
		test("fishing", this::testFishing);
		test("stepSounds", this::testStepSounds);
		test("mobEquipment", this::testMobEquipment);
		test("delayedEquipment", this::testDelayedEquipment);
		test("hitting", this::testHitting);
		//? if >=1.21.11 {
		test("spear", this::testSpear);
		//?}
		test("deduplication", this::testDeduplication);
		test("army", this::testArmy);
		test("changeDimension", this::testChangeDimension);
		test("teleport", this::testTeleport);
		test("standStill", this::testStandStill);
		test("moddedVehicle", this::testModdedVehicle);
		test("loopState", this::testLoopState);
		test("jumpOverObstacles", this::testJumpOverObstacles);
		test("actorSettings", this::testActorSettings);
		test("quotedNbt", this::testQuotedNbt);
		test("swingWithoutHit", this::testSwingWithoutHit);
		test("itemPickup", this::testItemPickup);
		test("itemDuplication", this::testItemDuplication);
		test("armyNames", this::testArmyNames);
		//? if >=1.21.8 {
		test("happyGhast", this::testHappyGhast);
		//?}
	}

	/** Things that change during the recording should be like at the beginning in every round. */
	private void testLoopState()
	{
		resetPosition();
		command("clear @s");
		command("effect clear @s");
		command("mocap recording start");
		ctx.waitTicks(20);
		command("item replace entity @s armor.chest with iron_chestplate");
		command("item replace entity @s weapon.mainhand with iron_sword");
		run((server) -> player(server).setShiftKeyDown(true));
		run((server) -> player(server).setGlowingTag(true));
		run((server) -> player(server).setArrowCount(3));
		ctx.waitTicks(20);
		save("loop_state");
		run((server) -> { player(server).setShiftKeyDown(false); player(server).setGlowingTag(false); player(server).setArrowCount(0); });
		command("clear @s");

		command("mocap playback modifiers set time loop true");
		//? if >=1.20.6 {
		command("mocap playback modifiers set transformations scale of_player 2.0");
		//?}
		command("mocap playback start loop_state");
		List<String> states = new java.util.ArrayList<>();
		for (int i = 0; i < 220; i++)
		{
			ctx.waitTick();
			//? if >=1.21.8 {
			String state = server((server) -> player(server).level().players().stream().filter((p) -> p != player(server)).findFirst()
					.map((p) -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST) + " " + p.getMainHandItem() + " sneak=" + p.isShiftKeyDown() + " glow=" + p.isCurrentlyGlowing() + " arrows=" + p.getArrowCount() + " size=" + p.getScale()).orElse("no actor"));
			//?} elif <1.20.6 {
			/*String state = server((server) -> player(server).serverLevel().players().stream().filter((p) -> p != player(server)).findFirst()
					.map((p) -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST) + " " + p.getMainHandItem() + " sneak=" + p.isShiftKeyDown() + " glow=" + p.isCurrentlyGlowing() + " arrows=" + p.getArrowCount()).orElse("no actor"));
			*///?} elif >=1.20.6 && <1.21.8 {
			/*String state = server((server) -> player(server).serverLevel().players().stream().filter((p) -> p != player(server)).findFirst()
					.map((p) -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST) + " " + p.getMainHandItem() + " sneak=" + p.isShiftKeyDown() + " glow=" + p.isCurrentlyGlowing() + " arrows=" + p.getArrowCount() + " size=" + p.getScale()).orElse("no actor"));
			*///?}
			if (states.isEmpty() || !states.get(states.size() - 1).endsWith(state)) { states.add(i + ": " + state); }
		}
		states.forEach((state) -> System.out.println("loopState: " + state));
		command("mocap playback modifiers reset");
		command("mocap playback stop_all");
		//? if >=1.21.1 {
		check(states.stream().filter((state) -> state.contains(": 0 minecraft:air 0 minecraft:air sneak=false glow=false arrows=0 size=2.0")).count() >= 3, "actor should be like at the beginning again in every round");
		//?} elif <1.20.6 {
		/*check(states.stream().filter((state) -> state.contains(": 0 air 0 air sneak=false glow=false arrows=0")).count() >= 3, "actor should be like at the beginning again in every round");
		*///?} elif =1.20.6 {
		/*check(states.stream().filter((state) -> state.contains(": 0 air 0 air sneak=false glow=false arrows=0 size=2.0")).count() >= 3, "actor should be like at the beginning again in every round");
		*///?}
	}

	/** Vehicles added by mods are unknown to mocap, just like cows, but it should record them if players steer them. */
	private void testModdedVehicle()
	{
		resetPosition();
		run((server) ->
		{
			for (int i = 0; i < 2; i++) // nobody rides the second one
			{
				//? if >=26.2 {
				var cow = new net.minecraft.world.entity.animal.cow.Cow(net.minecraft.world.entity.EntityTypes.COW, player(server).level())
				//?} elif <1.21.8 {
				/*var cow = new net.minecraft.world.entity.animal.Cow(net.minecraft.world.entity.EntityType.COW, player(server).serverLevel())
				*///?} elif >=1.21.8 && <1.21.11 {
				/*var cow = new net.minecraft.world.entity.animal.Cow(net.minecraft.world.entity.EntityType.COW, player(server).level())
				*///?} elif >=1.21.11 && <26.2 {
				/*var cow = new net.minecraft.world.entity.animal.cow.Cow(net.minecraft.world.entity.EntityType.COW, player(server).level())
				*///?}
				{
					@Override public net.minecraft.world.entity.LivingEntity getControllingPassenger()
					{
						return getFirstPassenger() instanceof net.minecraft.world.entity.LivingEntity entity ? entity : null;
					}
				};
				cow.setPos(player(server).position().add(3.0 * i, 0.0, 0.0));
				cow.setNoAi(true);
				cow.addTag("modded_vehicle_" + i);
				//? if >=1.21.8 {
				player(server).level().addFreshEntity(cow);
				//?} elif <1.21.8 {
				/*player(server).serverLevel().addFreshEntity(cow);
				*///?}
			}
		});
		ctx.waitTicks(3);
		command("mocap recording start");
		ctx.waitTicks(5);
		//? if >=1.21.10 {
		run((server) -> player(server).startRiding(findCow(server, "modded_vehicle_0"), true, true));
		//?} elif <1.21.10 {
		/*run((server) -> player(server).startRiding(findCow(server, "modded_vehicle_0"), true));
		*///?}
		for (int i = 0; i < 20; i++)
		{
			run((server) -> findCow(server, "modded_vehicle_0").teleportRelative(0.0, 0.0, 0.2));
			ctx.waitTick();
		}
		run((server) -> player(server).stopRiding());
		ctx.waitTicks(20);
		Vec3 end = server((server) -> findCow(server, "modded_vehicle_0").position());
		save("modded_vehicle");
		command("kill @e[type=cow]");
		ctx.waitTicks(25);

		command("mocap playback start modded_vehicle");
		ctx.waitTicks(10);
		String vehicle = server((server) ->
		{
			//? if >=1.21.8 {
			Entity ridden = player(server).level().players().stream().filter((player) -> player != player(server))
			//?} elif <1.21.8 {
			/*Entity ridden = player(server).serverLevel().players().stream().filter((player) -> player != player(server))
			*///?}
					.map(Entity::getVehicle).filter((entity) -> entity != null).findFirst().orElse(null);
			return ridden != null ? net.minecraft.world.entity.EntityType.getKey(ridden.getType()).toString() : "nothing";
		});
		check(vehicle.equals("minecraft:cow"), "actor should ride a cow, but rides " + vehicle);
		ctx.waitTicks(20);
		//? if >=26.2 {
		List<Vec3> cows = server((server) -> player(server).level().getEntities(net.minecraft.world.entity.EntityTypes.COW, Entity::isAlive)
		//?} elif <1.21.8 {
		/*List<Vec3> cows = server((server) -> player(server).serverLevel().getEntities(net.minecraft.world.entity.EntityType.COW, Entity::isAlive)
		*///?} elif >=1.21.8 && <26.2 {
		/*List<Vec3> cows = server((server) -> player(server).level().getEntities(net.minecraft.world.entity.EntityType.COW, Entity::isAlive)
		*///?}
				.stream().map((cow) -> cow.position()).toList());
		System.out.println("moddedVehicle: cows " + cows + ", recorded one ended at " + end);
		check(cows.size() == 1, "only the cow that was ridden should be recorded, and it should stay after dismounting");
		check(cows.get(0).distanceTo(end) < 0.1, "cow should be where the player left it");
	}

	private Entity findCow(net.minecraft.server.MinecraftServer server, String tag)
	{
		//? if >=26.2 {
		return player(server).level().getEntities(net.minecraft.world.entity.EntityTypes.COW, (cow) -> cow.entityTags().contains(tag)).get(0);
		//?} elif <1.21.8 {
		/*return player(server).serverLevel().getEntities(net.minecraft.world.entity.EntityType.COW, (cow) -> cow.getTags().contains(tag)).get(0);
		*///?} elif >=1.21.8 && <26.1 {
		/*return player(server).level().getEntities(net.minecraft.world.entity.EntityType.COW, (cow) -> cow.getTags().contains(tag)).get(0);
		*///?} elif =26.1 {
		/*return player(server).level().getEntities(net.minecraft.world.entity.EntityType.COW, (cow) -> cow.entityTags().contains(tag)).get(0);
		*///?}
	}

	/** "using furnaces break mocap recordings", "the instance where i used the furnace freezes" */
	private void testFurnace()
	{
		resetPosition();
		BlockPos pos = blockAt(2, 0, 0);
		//? if >=1.21.8 {
		run((server) -> player(server).level().setBlockAndUpdate(pos, Blocks.FURNACE.defaultBlockState()));
		//?} elif <1.21.8 {
		/*run((server) -> player(server).serverLevel().setBlockAndUpdate(pos, Blocks.FURNACE.defaultBlockState()));
		*///?}

		command("mocap recording start");
		ctx.waitTicks(3);
		useOnBlock(ItemStack.EMPTY, pos);
		ctx.waitTicks(3);
		run((server) -> player(server).closeContainer());
		ctx.waitTicks(3);
		run((server) -> player(server).teleportTo(player(server).getX(), player(server).getY(), player(server).getZ() + 3.0));
		ctx.waitTicks(60);
		save("furnace");

		Vec3 end = server((server) -> player(server).position());
		command("mocap playback start furnace");
		ctx.waitTicks(20);
		check(fakePlayers().size() == 1, "actor should still be playing after using furnace");
		check(fakePlayers().get(0).position().distanceTo(end) < 0.1, "actor should move after using furnace");
		setAir(pos);
	}

	/** "stripping logs are not tracked", "i dont see when another person puts lava down" */
	private void testItemUse()
	{
		resetPosition();
		// the server stops for a moment at the first playback, then the blocks aren't restored yet
		command("mocap recording start");
		ctx.waitTicks(5);
		save("item_use_warm_up");
		command("mocap playback start item_use_warm_up");
		ctx.waitTicks(40);
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		BlockPos log = blockAt(2, 0, 0), water = blockAt(-3, 0, 0);
		//? if >=1.21.8 {
		run((server) -> player(server).level().setBlockAndUpdate(log, Blocks.OAK_LOG.defaultBlockState()));
		//?} elif <1.21.8 {
		/*run((server) -> player(server).serverLevel().setBlockAndUpdate(log, Blocks.OAK_LOG.defaultBlockState()));
		*///?}

		command("mocap recording start");
		ctx.waitTicks(10);
		useOnBlock(new ItemStack(Items.IRON_AXE), log);
		ctx.waitTicks(3);
		run((server) ->
		{
			//? if >=1.21.8 {
			player(server).teleportTo(player(server).level(), water.getX() + 0.5, water.getY(), water.getZ() - 0.5, Set.of(), 0.0f, 60.0f, true);
			//?} elif <1.21.3 {
			/*player(server).teleportTo(player(server).serverLevel(), water.getX() + 0.5, water.getY(), water.getZ() - 0.5, Set.of(), 0.0f, 60.0f);
			*///?} elif >=1.21.3 && <1.21.8 {
			/*player(server).teleportTo(player(server).serverLevel(), water.getX() + 0.5, water.getY(), water.getZ() - 0.5, Set.of(), 0.0f, 60.0f, true);
			*///?}
			ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
			player(server).setItemInHand(InteractionHand.MAIN_HAND, bucket);
			//? if >=1.21.8 {
			player(server).gameMode.useItem(player(server), player(server).level(), bucket, InteractionHand.MAIN_HAND);
			//?} elif <1.21.8 {
			/*player(server).gameMode.useItem(player(server), player(server).serverLevel(), bucket, InteractionHand.MAIN_HAND);
			*///?}
		});
		ctx.waitTicks(10);
		save("item_use");
		check(blockIs(log, Blocks.STRIPPED_OAK_LOG), "log should be stripped while recording");
		BlockPos placedWater = server((server) -> BlockPos.betweenClosedStream(water.offset(-2, -1, -2), water.offset(2, 1, 2))
				//? if >=1.21.8 {
				.filter((p) -> player(server).level().getFluidState(p).isSource()).map(BlockPos::immutable).findFirst().orElse(null));
				//?} elif <1.21.8 {
				/*.filter((p) -> player(server).serverLevel().getFluidState(p).isSource()).map(BlockPos::immutable).findFirst().orElse(null));
				*///?}
		check(placedWater != null, "water should be placed while recording");

		command("mocap playback start item_use");
		for (int i = 0; i < 5 && !blockIs(log, Blocks.OAK_LOG); i++) { ctx.waitTick(); } // restoring can be a tick late when the game is busy
		check(blockIs(log, Blocks.OAK_LOG), "log should be restored on playback start");
		//? if >=1.21.8 {
		check(server((server) -> !player(server).level().getFluidState(placedWater).isSource()), "water should be removed on playback start");
		//?} elif <1.21.8 {
		/*check(server((server) -> !player(server).serverLevel().getFluidState(placedWater).isSource()), "water should be removed on playback start");
		*///?}
		ctx.waitTicks(22);
		check(blockIs(log, Blocks.STRIPPED_OAK_LOG), "log should be stripped in playback");
		check(blockIs(placedWater, Blocks.WATER), "water should be placed in playback");
		setAir(log);
		setAir(placedWater);
		ctx.waitTicks(60); // until the water disappears
	}

	/** "is there anyway to make the mocap recoded people put things in chests/furnaces", "chests won't drop their items on the ground" */
	private void testChestContents()
	{
		resetPosition();
		command("kill @e[type=item]");
		BlockPos chest = blockAt(2, 0, 0), broken = blockAt(-2, 0, 0);
		run((server) ->
		{
			player(server).level().setBlockAndUpdate(broken, Blocks.BARREL.defaultBlockState());
			container(server, broken).setItem(3, new ItemStack(Items.EMERALD, 7));
		});

		command("mocap recording start");
		//? if >=1.21.4 {
		ctx.waitTicks(3);
		//?} elif <1.21.4 {
		/*ctx.waitTicks(20); // server may run ahead of the test here, so there has to be a lot of time between the changes
		*///?}
		run((server) -> server(player(server)).setBlockAndUpdate(chest.below(), Blocks.STONE.defaultBlockState()));
		useOnBlock(new ItemStack(Items.CHEST), chest.below(), Direction.UP);
		//? if >=1.21.4 {
		ctx.waitTicks(10);
		//?} elif <1.21.4 {
		/*ctx.waitTicks(20);
		*///?}
		useOnBlock(ItemStack.EMPTY, chest);
		ctx.waitTicks(2);
		run((server) -> container(server, chest).setItem(5, new ItemStack(Items.DIAMOND, 12)));
		//? if >=1.21.4 {
		ctx.waitTicks(10);
		//?} elif <1.21.4 {
		/*ctx.waitTicks(30);
		*///?}
		run((server) -> container(server, chest).setItem(6, new ItemStack(Items.APPLE)));
		ctx.waitTicks(2);
		run((server) -> player(server).closeContainer());
		ctx.waitTicks(2);
		run((server) -> player(server).gameMode.destroyBlock(broken));
		ctx.waitTicks(5);
		save("chest_contents");
		command("kill @e[type=item]");
		check(blockIs(chest, Blocks.CHEST), "chest should be placed while recording");

		for (int i = 0; i < 2; i++)
		{
			command("mocap playback start chest_contents");
			check(blockIs(chest, Blocks.AIR), "chest should be removed on playback start");
			check(countEntities("item") == 0, "removed chest shouldn't drop items, run " + i);
			check(server((server) -> container(server, broken).getItem(3).getCount()) == 7, "items should be restored in the broken block, run " + i);
			//? if >=1.21.4 {
			ctx.waitTicks(8);
			//?} elif <1.21.4 {
			/*// server may run ahead of the test after a lag spike, so it waits for the changes instead of counting ticks
			waitFor((server) -> player(server).level().getBlockState(chest).is(Blocks.CHEST));
			*///?}
			check(server((server) -> container(server, chest).isEmpty()), "placed chest should be empty at first");
			//? if >=1.21.4 {
			ctx.waitTicks(12);
			check(server((server) -> container(server, chest).getItem(5).getCount()) == 12, "items should be put into the chest");
			//?} elif <1.21.4 {
			/*waitFor((server) -> container(server, chest).getItem(5).getCount() == 12);
			*///?}
			check(server((server) -> container(server, chest).getItem(6).isEmpty()), "the second item should be put later");
			//? if >=1.21.4 {
			ctx.waitTicks(25);
			check(server((server) -> container(server, chest).getItem(6).is(Items.APPLE)), "the second item should be put into the chest");
			//?} elif <1.21.4 {
			/*waitFor((server) -> container(server, chest).getItem(6).is(Items.APPLE));
			waitFor((server) -> player(server).level().getBlockState(broken).isAir());
			*///?}
			check(blockIs(broken, Blocks.AIR), "block should be broken in playback");
			command("mocap playback stop_all");
			command("kill @e[type=item]");
		}
		run((server) -> container(server, chest).clearContent());
		setAir(chest);
	}

	/** "make mocap record put things in chests/furnaces", all containers should work the same way */
	private void testContainers()
	{
		resetPosition();
		List<Block> blocks = List.of(Blocks.BARREL, Blocks.SHULKER_BOX, Blocks.HOPPER, Blocks.DISPENSER, Blocks.DROPPER,
				Blocks.FURNACE, Blocks.BREWING_STAND, Blocks.TRAPPED_CHEST);
		List<BlockPos> positions = new java.util.ArrayList<>();
		for (int i = 0; i < blocks.size(); i++)
		{
			BlockPos pos = blockAt(3, 0, 2 * i - 8);
			Block block = blocks.get(i);
			positions.add(pos);
			run((server) ->
			{
				server(player(server)).setBlockAndUpdate(pos, block.defaultBlockState());
				container(server, pos).setItem(1, new ItemStack(Items.EMERALD, 2));
			});
		}

		command("mocap recording start");
		ctx.waitTicks(10);
		for (BlockPos pos : positions)
		{
			useOnBlock(ItemStack.EMPTY, pos);
			run((server) -> container(server, pos).setItem(0, new ItemStack(Items.DIAMOND, 3)));
			ctx.waitTicks(2);
			run((server) -> player(server).closeContainer());
		}
		ctx.waitTicks(5);
		save("containers");

		command("mocap playback start containers");
		for (int i = 0; i < blocks.size(); i++)
		{
			String slots = slots(positions.get(i));
			check(slots.equals("0,2"), "slots of " + blocks.get(i) + " should be restored on playback start, got " + slots);
		}
		ctx.waitTicks(50);
		for (int i = 0; i < blocks.size(); i++)
		{
			String slots = slots(positions.get(i));
			check(slots.equals("3,2"), "slots of " + blocks.get(i) + " should be changed in playback, got " + slots);
		}
		positions.forEach((pos) -> run((server) -> container(server, pos).clearContent()));
		positions.forEach(this::setAir);
	}

	private String slots(BlockPos pos)
	{
		return server((server) -> container(server, pos).getItem(0).getCount() + "," + container(server, pos).getItem(1).getCount());
	}

	/** Items moved by hoppers when nobody is looking, contents of a placed shulker box and level of a cauldron. */
	private void testHoppersAndCauldrons()
	{
		resetPosition();
		command("kill @e[type=item]");
		BlockPos hopper = blockAt(2, 1, 0), chest = blockAt(2, 0, 0), cauldron = blockAt(-2, 0, 0), ground = blockAt(0, -1, 3), shulker = ground.above();
		run((server) ->
		{
			server(player(server)).setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
			server(player(server)).setBlockAndUpdate(hopper, Blocks.HOPPER.defaultBlockState());
			server(player(server)).setBlockAndUpdate(cauldron, Blocks.CAULDRON.defaultBlockState());
			server(player(server)).setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState());
		});

		command("mocap recording start");
		ctx.waitTicks(10);
		useOnBlock(ItemStack.EMPTY, hopper);
		run((server) -> container(server, hopper).setItem(0, new ItemStack(Items.DIAMOND, 3)));
		ctx.waitTicks(1);
		run((server) -> player(server).closeContainer());
		useOnBlock(new ItemStack(Items.WATER_BUCKET), cauldron);
		ItemStack shulkerItem = new ItemStack(Items.SHULKER_BOX);
		//? if >=1.20.6 {
		shulkerItem.set(net.minecraft.core.component.DataComponents.CONTAINER,
				net.minecraft.world.item.component.ItemContainerContents.fromItems(List.of(new ItemStack(Items.EMERALD, 9))));
		//?} elif <1.20.6 {
		/*shulkerItem.getOrCreateTag().put("BlockEntityTag", net.minecraft.world.ContainerHelper.saveAllItems(new net.minecraft.nbt.CompoundTag(),
				net.minecraft.core.NonNullList.of(ItemStack.EMPTY, new ItemStack(Items.EMERALD, 9))));
		*///?}
		useOnBlock(shulkerItem, ground, Direction.UP);
		ctx.waitTicks(40);
		save("hoppers");
		check(server((server) -> container(server, chest).getItem(0).getCount()) == 3, "hopper should move all items while recording");
		check(blockIs(cauldron, Blocks.WATER_CAULDRON), "cauldron should be filled while recording");
		check(server((server) -> container(server, shulker).getItem(0).getCount()) == 9, "placed shulker box should have items while recording");

		command("mocap playback start hoppers");
		check(server((server) -> container(server, chest).isEmpty()), "chest under the hopper should be empty on playback start");
		check(blockIs(cauldron, Blocks.CAULDRON), "cauldron should be empty on playback start");
		check(blockIs(shulker, Blocks.AIR), "shulker box should be removed on playback start");
		check(countEntities("item") == 0, "nothing should be dropped on playback start");
		ctx.waitTicks(52);
		int inChest = server((server) -> container(server, chest).getItem(0).getCount()), inHopper = server((server) -> container(server, hopper).getItem(0).getCount());
		check(inChest == 3 && inHopper == 0, "all items should be in the chest, got " + inChest + " and " + inHopper + " in the hopper");
		check(blockIs(cauldron, Blocks.WATER_CAULDRON), "cauldron should be filled in playback");
		check(server((server) -> container(server, shulker).getItem(0).getCount()) == 9, "shulker box should have items in playback");
		run((server) ->
		{
			container(server, chest).clearContent();
			container(server, shulker).clearContent();
		});
		List.of(hopper, chest, cauldron, shulker).forEach(this::setAir);
	}

	/** Donkeys, minecarts with chests, etc. */
	private void testEntityData()
	{
		resetPosition();
		command("mocap settings recording track_entities *");
		command("summon donkey ~3 ~ ~ {Tame:1b,NoAI:1b,ChestedHorse:1b,Tags:[\"data_test\"]}");
		command("summon chest_minecart ~-3 ~ ~ {Tags:[\"data_test\"]}");
		command("mocap recording start");
		ctx.waitTicks(10);
		run((server) ->
		{
			for (Entity entity : server(player(server)).getAllEntities())
			{
				//? if >=26.1 {
				if (entity instanceof net.minecraft.world.entity.HasCustomInventoryScreen horse && entity.entityTags().contains("data_test")
				//?} elif <26.1 {
				/*if (entity instanceof net.minecraft.world.entity.HasCustomInventoryScreen horse && entity.getTags().contains("data_test")
				*///?}
						&& BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals("donkey")) { horse.openCustomInventoryScreen(player(server)); }
			}
		});
		ctx.waitTicks(3);
		command("item replace entity @e[type=donkey,tag=data_test] horse.2 with diamond 5");
		command("item replace entity @e[type=chest_minecart,tag=data_test] container.4 with emerald 6");
		ctx.waitTicks(10);
		run((server) -> player(server).closeContainer());
		ctx.waitTicks(3);
		save("entity_data");
		command("kill @e[tag=data_test]");
		ctx.waitTicks(25);

		command("mocap playback start entity_data");
		ctx.waitTicks(4);
		check(playedEntityHas("donkey", "minecraft:donkey"), "donkey should be played");
		check(!playedEntityHas("donkey", "minecraft:diamond"), "donkey shouldn't carry diamonds at first");
		check(!playedEntityHas("chest_minecart", "minecraft:emerald"), "minecart should be empty at first");
		ctx.waitTicks(22);
		check(playedEntityHas("donkey", "minecraft:diamond"), "donkey should carry diamonds in playback");
		check(playedEntityHas("chest_minecart", "minecraft:emerald"), "minecart should have emeralds in playback");
		command("mocap settings recording track_entities @vehicles;@projectiles;@items");
		command("mocap playback stop_all");
		command("kill @e[type=item]");
	}

	private boolean playedEntityHas(String type, String text)
	{
		return server((server) ->
		{
			for (Entity entity : server(player(server)).getAllEntities())
			{
				//? if >=26.1 {
				if (!entity.isRemoved() && entity.entityTags().contains(net.mt1006.mocap.mocap.playing.PlaybackManager.MOCAP_ENTITY_TAG)
				//?} elif <26.1 {
				/*if (!entity.isRemoved() && entity.getTags().contains(net.mt1006.mocap.mocap.playing.PlaybackManager.MOCAP_ENTITY_TAG)
				*///?}
						&& BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals(type)
						&& net.mt1006.mocap.mocap.actions.EntityUpdate.serializeEntityNBT(entity, new net.mt1006.mocap.mocap.settings.RecordingConfig(true)).toString().contains(text)) { return true; }
			}
			return false;
		});
	}

	/** "recording blocks created from lava and water interacting would require mod to be able to record all blocks in a certain area" */
	private void testBlockTrackingDistance()
	{
		resetPosition();
		BlockPos near = blockAt(3, 0, 0), barrel = blockAt(-3, 0, 0), far = blockAt(20, 0, 0);
		run((server) ->
		{
			for (BlockPos pos : List.of(near, barrel, far)) { server(player(server)).setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()); }
			server(player(server)).setBlockAndUpdate(barrel, Blocks.BARREL.defaultBlockState());
		});
		command("mocap settings recording block_tracking_distance 10");
		command("mocap recording start");
		ctx.waitTicks(10);
		run((server) ->
		{
			server(player(server)).setBlockAndUpdate(near, Blocks.COBBLESTONE.defaultBlockState());
			server(player(server)).setBlockAndUpdate(far, Blocks.COBBLESTONE.defaultBlockState());
			container(server, barrel).setItem(0, new ItemStack(Items.DIAMOND, 4));
		});
		ctx.waitTicks(10);
		save("block_area");
		command("mocap settings recording block_tracking_distance 0");

		command("mocap playback start block_area");
		check(blockIs(near, Blocks.AIR), "nearby block should be restored on playback start");
		check(blockIs(far, Blocks.COBBLESTONE), "distant block shouldn't be recorded");
		check(server((server) -> container(server, barrel).isEmpty()), "nearby container should be restored on playback start");
		ctx.waitTicks(20);
		check(blockIs(near, Blocks.COBBLESTONE), "nearby block should be changed in playback");
		check(server((server) -> container(server, barrel).getItem(0).getCount()) == 4, "nearby container should be changed in playback");
		run((server) -> container(server, barrel).clearContent());
		List.of(near, barrel, far).forEach(this::setAir);
	}

	/** "it shows both the entities from the capture and the real entities, is there a way to disable the real entities" */
	private void testHiddenEntities()
	{
		resetPosition();
		command("mocap settings recording track_entities minecraft:panda");
		run((server) -> spawnMob(server(player(server)), "panda", player(server).position().add(0.0, 0.0, 4.0), "hide_test"));
		command("mocap recording start");
		ctx.waitTicks(30);
		save("hidden");
		check(countVisible("panda") == 1, "panda should be visible before playback");

		command("mocap settings playback hide_recorded_entities false");
		command("mocap playback start hidden");
		ctx.waitTicks(8);
		check(countVisible("panda") == 2, "both pandas should be visible when it's disabled, got " + countVisible("panda"));
		command("mocap playback stop_all");
		ctx.waitTicks(5);

		command("mocap settings playback hide_recorded_entities true");
		command("mocap playback start hidden");
		ctx.waitTicks(8);
		check(countVisible("panda") == 1, "only the played panda should be visible, got " + countVisible("panda"));
		check(countEntities("panda") == 2, "real panda should still exist");
		command("mocap playback stop_all");
		ctx.waitTicks(5);
		check(countVisible("panda") == 1, "real panda should be visible again, got " + countVisible("panda"));
		check(countEntities("panda") == 1, "played panda should be removed");

		command("mocap settings recording track_entities @vehicles;@projectiles;@items");
		command("kill @e[type=panda]");
	}

	private long countVisible(String type)
	{
		return ctx.computeOnClient((minecraft) ->
		{
			long count = 0;
			for (Entity entity : minecraft.level.entitiesForRendering())
			{
				if (!entity.isRemoved() && BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals(type)) { count++; }
			}
			return count;
		});
	}

	private void testAllowEveryone()
	{
		check(!canUse("mocap play x") && !canUse("mocap settings"), "by default only operators should be allowed");
		command("mocap settings advanced allow_everyone true");
		check(canUse("mocap play x"), "everyone should be allowed to start playbacks");
		check(!canUse("mocap settings"), "only operators should be allowed to change settings");
		command("mocap settings advanced allow_everyone false");
		check(!canUse("mocap play x"), "it should be possible to disable it");
	}

	private boolean canUse(String command)
	{
		return server((server) ->
		{
			//? if >=1.21.11 {
			var source = player(server).createCommandSourceStack().withPermission(net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS);
			//?} elif <1.21.11 {
			/*var source = player(server).createCommandSourceStack().withPermission(0);
			*///?}
			return command.startsWith("mocap settings") ? net.mt1006.mocap.command.commands.MocapCommand.isOperator(source)
					: net.mt1006.mocap.command.commands.MocapCommand.isAllowed(source);
		});
	}

	//? if >=26.3 {
	/** "i've tried using pehkui and minecrafts attribute scale system but it doesnt copy the size" */
	private void testPlayerScale()
	{
		resetPosition();
		command("mocap recording start");
		ctx.waitTicks(10);
		run((server) -> player(server).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(0.5));
		ctx.waitTicks(10);
		save("scale");
		run((server) -> player(server).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(1.0));

		command("mocap playback start scale");
		ctx.waitTicks(3);
		check(server((server) -> actor(server).getScale()) == 1.0f, "actor should have normal size at first");
		ctx.waitTicks(14);
		check(server((server) -> actor(server).getScale()) == 0.5f, "actor should become smaller");
	}

	private static final net.minecraft.world.level.block.entity.SignTextSlot FRONT_TEXT = net.minecraft.world.level.block.entity.SignTextSlot.FRONT;
	//?} elif <1.20.6 {
	/*private static final boolean FRONT_TEXT = true;
	*///?} elif >=1.20.6 && <26.3 {
	/*/^* "i've tried using pehkui and minecrafts attribute scale system but it doesnt copy the size" ^/
	private void testPlayerScale()
	{
		resetPosition();
		command("mocap recording start");
		ctx.waitTicks(10);
		run((server) -> player(server).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(0.5));
		ctx.waitTicks(10);
		save("scale");
		run((server) -> player(server).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(1.0));

		command("mocap playback start scale");
		ctx.waitTicks(3);
		check(server((server) -> actor(server).getScale()) == 1.0f, "actor should have normal size at first");
		ctx.waitTicks(14);
		check(server((server) -> actor(server).getScale()) == 0.5f, "actor should become smaller");
	}

	private static final boolean FRONT_TEXT = true;
	*///?}

	/** "is there any way to make the mocap replay show what I wrote in a sign" */
	private void testSignText()
	{
		resetPosition();
		BlockPos ground = blockAt(2, -1, 0), sign = ground.above();
		run((server) -> server(player(server)).setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState()));

		command("mocap recording start");
		ctx.waitTicks(3);
		useOnBlock(new ItemStack(Items.OAK_SIGN), ground, Direction.UP);
		ctx.waitTicks(10);
		run((server) -> sign(server, sign).updateSignText(player(server), FRONT_TEXT, List.of(
				net.minecraft.server.network.FilteredText.passThrough("Hello"), net.minecraft.server.network.FilteredText.EMPTY,
				net.minecraft.server.network.FilteredText.EMPTY, net.minecraft.server.network.FilteredText.EMPTY)));
		ctx.waitTicks(10);
		save("sign_text");
		ctx.setScreen(() -> null);
		check(signText(sign).equals("Hello"), "text should be set while recording, got " + signText(sign));

		// the server stops for a moment at the first playback and catches up too quickly to see anything
		command("mocap playback start sign_text");
		ctx.waitTicks(40);
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap playback start sign_text");
		check(blockIs(sign, Blocks.AIR), "sign should be removed on playback start");
		waitFor((server) -> server(player(server)).getBlockEntity(sign) != null);
		check(signText(sign).isEmpty(), "sign should be empty at first, got " + signText(sign));
		ctx.waitTicks(16);
		check(signText(sign).equals("Hello"), "text should appear in playback, got " + signText(sign));
		String clientText = ctx.computeOnClient((minecraft) -> ((net.minecraft.world.level.block.entity.SignBlockEntity)minecraft.level.getBlockEntity(sign))
				//? if >=1.20.6 {
				.saveWithoutMetadata(minecraft.level.registryAccess()).toString());
				//?} elif <1.20.6 {
				/*.saveWithoutMetadata().toString());
				*///?}
		check(clientText.contains("Hello"), "text should be visible for players, got " + clientText);
		setAir(sign);
	}

	private static final int EFFECTS_RADIUS = 11;

	private java.util.Map<BlockPos, BlockState> snapshot(BlockPos center)
	{
		return server((server) ->
		{
			java.util.Map<BlockPos, BlockState> map = new java.util.LinkedHashMap<>();
			for (BlockPos pos : BlockPos.betweenClosed(center.offset(-EFFECTS_RADIUS, -1, -EFFECTS_RADIUS), center.offset(EFFECTS_RADIUS, 7, EFFECTS_RADIUS)))
			{
				BlockState state = player(server).level().getBlockState(pos);
				map.put(pos.immutable(), state.is(Blocks.GRASS_BLOCK) ? Blocks.DIRT.defaultBlockState() : state); // it changes on its own
			}
			return map;
		});
	}

	private static String differences(java.util.Map<BlockPos, BlockState> expected, java.util.Map<BlockPos, BlockState> found)
	{
		List<String> list = new java.util.ArrayList<>();
		expected.forEach((pos, state) -> { if (state != found.get(pos)) { list.add(pos.toShortString() + " should be " + state + " is " + found.get(pos)); } });
		return list.isEmpty() ? "" : list.size() + ": " + String.join("; ", list.subList(0, Math.min(3, list.size())));
	}

	private void place(BlockPos pos, BlockState state)
	{
		run((server) -> player(server).level().setBlockAndUpdate(pos, state));
	}

	/** World has to look the same as before recording on playback start, and the same as after recording at the end. */
	private void testEffects(String name, BlockPos center, Runnable action, int ticks)
	{
		// blocks placed by tests aren't connected with each other yet
		run((server) -> BlockPos.betweenClosed(center.offset(-EFFECTS_RADIUS, 0, -EFFECTS_RADIUS), center.offset(EFFECTS_RADIUS, 7, EFFECTS_RADIUS)).forEach((pos) ->
		{
			BlockState state = player(server).level().getBlockState(pos);
			if (!state.isAir()) { player(server).level().setBlock(pos, Block.updateFromNeighbourShapes(state, player(server).level(), pos), 3); }
		}));
		ctx.waitTicks(10);
		var before = snapshot(center);
		command("mocap recording start");
		//? if >=1.21.4 {
		ctx.waitTicks(15);
		//?} elif <1.21.4 {
		/*ctx.waitTicks(50); // the client may be behind the server
		*///?}
		try { action.run(); }
		catch (AssertionError e)
		{
			save("effects_failed");
			throw e;
		}
		ctx.waitTicks(ticks);
		var after = snapshot(center);
		save("effects_" + name);

		for (int i = 1; i <= 2; i++)
		{
			command("mocap playback start effects_" + name);
			ctx.waitTicks(2);
			String startDifferences = differences(before, snapshot(center));
			waitFor((server) -> net.mt1006.mocap.mocap.playing.PlaybackManager.playbacks.isEmpty());
			ctx.waitTicks(3);
			String endDifferences = differences(after, snapshot(center));
			System.out.println("EFFECTS " + name + " " + i + ": start '" + startDifferences + "', end '" + endDifferences + "'");
			check(startDifferences.isEmpty(), "blocks should be restored on playback start, " + startDifferences);
			check(endDifferences.isEmpty(), "blocks should be the same after playback, " + endDifferences);
		}
		run((server) -> BlockPos.betweenClosed(center.offset(-EFFECTS_RADIUS, 0, -EFFECTS_RADIUS), center.offset(EFFECTS_RADIUS, 7, EFFECTS_RADIUS))
				.forEach((pos) -> player(server).level().setBlock(pos, Blocks.AIR.defaultBlockState(), 2)));
		ctx.waitTicks(5);
	}

	private void testEffectsWater()
	{
		resetPosition();
		BlockPos center = blockAt(0, 0, 0);
		testEffects("water", center, () -> run((server) ->
		{
			//? if >=1.21.8 {
			player(server).teleportTo(player(server).level(), center.getX() + 0.5, center.getY(), center.getZ() + 0.5, Set.of(), 0.0f, 60.0f, true);
			//?} elif <1.21.3 {
			/*player(server).teleportTo(player(server).serverLevel(), center.getX() + 0.5, center.getY(), center.getZ() + 0.5, Set.of(), 0.0f, 60.0f);
			*///?} elif >=1.21.3 && <1.21.8 {
			/*player(server).teleportTo(player(server).serverLevel(), center.getX() + 0.5, center.getY(), center.getZ() + 0.5, Set.of(), 0.0f, 60.0f, true);
			*///?}
			ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
			player(server).setItemInHand(InteractionHand.MAIN_HAND, bucket);
			player(server).gameMode.useItem(player(server), player(server).level(), bucket, InteractionHand.MAIN_HAND);
		}), 60);
	}

	private void testEffectsSand()
	{
		resetPosition();
		BlockPos center = blockAt(0, 0, 0), support = blockAt(2, 3, 0);
		place(support, Blocks.STONE.defaultBlockState());
		for (int i = 1; i <= 3; i++) { place(support.above(i), Blocks.SAND.defaultBlockState()); }
		testEffects("sand", center, () -> run((server) -> player(server).gameMode.destroyBlock(support)), 40);
	}

	private void testEffectsRedstone()
	{
		resetPosition();
		BlockPos center = blockAt(0, 0, 0), lever = blockAt(2, 0, 0);
		place(lever, Blocks.LEVER.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
		for (int z : new int[] {1, 2, 4, 5}) { place(lever.offset(0, 0, z), Blocks.REDSTONE_WIRE.defaultBlockState()); }
		place(lever.offset(0, 0, 3), Blocks.REPEATER.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
		BlockPos lamp = lever.offset(0, 0, 6);
		place(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
		testEffects("redstone", center, () ->
		{
			useOnBlock(ItemStack.EMPTY, lever);
			ctx.waitTicks(15);
			check(isLit(lamp), "lamp should be turned on while recording");
		}, 15);
		resetPosition();
	}

	private boolean isLit(BlockPos lamp)
	{
		return server((server) -> player(server).level().getBlockState(lamp).toString().contains("lit=true"));
	}

	private void testEffectsButton()
	{
		resetPosition();
		BlockPos center = blockAt(0, 0, 0), button = blockAt(2, 0, 0), lamp = blockAt(2, 0, 2);
		place(button, Blocks.STONE_BUTTON.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
		place(button.offset(0, 0, 1), Blocks.REDSTONE_WIRE.defaultBlockState());
		place(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
		testEffects("button", center, () ->
		{
			useOnBlock(ItemStack.EMPTY, button);
			ctx.waitTicks(8);
			check(isLit(lamp), "lamp should be turned on while recording");
		}, 40);

		// it turns off again, so it has to be checked in the middle too
		place(button, Blocks.STONE_BUTTON.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
		place(button.offset(0, 0, 1), Blocks.REDSTONE_WIRE.defaultBlockState());
		place(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
		command("mocap playback start effects_button");
		boolean wasLit = false;
		//? if >=1.21.4 {
		for (int i = 0; i < 40; i++)
		//?} elif <1.21.4 {
		/*for (int i = 0; i < 110; i++)
		*///?}
		{
			ctx.waitTick();
			wasLit |= isLit(lamp);
		}
		check(wasLit, "lamp should be turned on in playback");
		for (BlockPos pos : List.of(lamp, button.offset(0, 0, 1), button)) { setAir(pos); }
	}

	private void testEffectsPiston()
	{
		resetPosition();
		BlockPos center = blockAt(0, 0, 0), lever = blockAt(2, 0, 0), piston = blockAt(2, 0, 2);
		place(lever, Blocks.LEVER.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
		place(lever.offset(0, 0, 1), Blocks.REDSTONE_WIRE.defaultBlockState());
		place(piston, Blocks.STICKY_PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, Direction.SOUTH));
		place(piston.offset(0, 0, 1), Blocks.GOLD_BLOCK.defaultBlockState());
		place(piston.offset(0, 0, 2), Blocks.STONE.defaultBlockState());
		testEffects("piston", center, () ->
		{
			useOnBlock(ItemStack.EMPTY, lever);
			ctx.waitTicks(12);
			check(blockIs(piston.offset(0, 0, 3), Blocks.STONE), "piston should push blocks while recording");
			useOnBlock(ItemStack.EMPTY, lever);
			ctx.waitTicks(12);
			check(blockIs(piston.offset(0, 0, 1), Blocks.GOLD_BLOCK), "piston should pull the block while recording");
		}, 10);
	}

	private void testEffectsPlacedRedstone()
	{
		resetPosition();
		BlockPos center = blockAt(0, 0, 0), base = blockAt(2, -1, 0);
		place(base.offset(0, 1, 1), Blocks.REDSTONE_WIRE.defaultBlockState());
		place(base.offset(0, 1, 2), Blocks.REDSTONE_LAMP.defaultBlockState());
		place(base.offset(1, 1, 0), Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, Direction.EAST));
		place(base.offset(2, 1, 0), Blocks.GOLD_BLOCK.defaultBlockState());
		testEffects("placed_redstone", center, () ->
		{
			useOnBlock(new ItemStack(Items.REDSTONE_BLOCK), base, Direction.UP);
			ctx.waitTicks(12);
			check(isLit(base.offset(0, 1, 2)), "lamp should be turned on while recording");
			check(blockIs(base.offset(3, 1, 0), Blocks.GOLD_BLOCK), "piston should push the block while recording");
			run((server) -> player(server).gameMode.destroyBlock(base.above()));
		}, 20);
	}

	/** Everything without changing settings. */
	private void testDefaultHitting()
	{
		resetPosition();
		command("kill @e[type=!player]");
		command("mocap recording start");
		ctx.waitTicks(20);
		ctx.getInput().pressKey((options) -> options.keyAttack);
		ctx.waitTicks(90);
		save("default_hit");

		run((server) ->
		{
			spawnMob(server(player(server)), "villager", player(server).position().add(0.0, 0.0, 2.0), "target");
			player(server).teleportTo(player(server).getX() + 5.0, player(server).getY(), player(server).getZ());
		});
		command("mocap playback start default_hit");
		//? if =1.21.10 || >=26.4 {
		ctx.waitTicks(28);
		//?} elif <1.21.10 || (>=1.21.11 && <26.4) {
		/*for (int i = 0; i < 60 && !isHurt("target"); i++) { ctx.waitTick(); }
		*///?}
		check(isHurt("target"), "actor should hit the villager");

		Vec3 start = server((server) -> actor(server).position());
		float health = server((server) -> actor(server).getHealth());
		//? if >=1.21.4 {
		run((server) -> actor(server).hurtServer(server(player(server)), player(server).damageSources().lava(), 100.0f));
		//?} elif <1.21.4 {
		/*run((server) -> actor(server).hurt(player(server).damageSources().lava(), 100.0f));
		*///?}
		check(server((server) -> actor(server).getHealth()) == health, "actor shouldn't be hurt by lava");
		//? if >=1.21.4 {
		run((server) -> actor(server).hurtServer(server(player(server)), player(server).damageSources().playerAttack(actor(server)), 5.0f));
		//?} elif <1.21.4 {
		/*run((server) -> actor(server).hurt(player(server).damageSources().playerAttack(actor(server)), 5.0f));
		*///?}
		check(server((server) -> actor(server).getHealth()) == health, "actor shouldn't be hurt by other actors");
		run((server) -> player(server).attack(actor(server)));
		ctx.waitTicks(4);
		float healthAfter = server((server) -> actor(server).getHealth());
		double distance = server((server) -> actor(server).position()).distanceTo(start);
		System.out.println("HITTING health " + health + " -> " + healthAfter + ", distance " + distance);
		check(healthAfter < health, "actor should be hurt by a real player");
		check(distance > 0.3 && distance < 6.0, "actor should be knocked back, distance " + distance);
		ctx.waitTicks(30);
		distance = server((server) -> actor(server).position()).distanceTo(start);
		check(distance < 0.05, "actor should return to its path, distance " + distance);
		//? if >=1.21.4 {
		run((server) -> actor(server).hurtServer(server(player(server)), player(server).damageSources().playerAttack(player(server)), 100.0f));
		//?} elif <1.21.4 {
		/*run((server) -> actor(server).hurt(player(server).damageSources().playerAttack(player(server)), 100.0f));
		*///?}
		ctx.waitTicks(25);
		check(fakePlayers().isEmpty(), "actor should be killed by a real player");
		command("kill @e[type=!player]");
	}

	private static volatile java.util.Map<Integer, Vec3> samples = null;
	static
	{
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register((server) ->
		{
			var map = samples;
			var playbacks = net.mt1006.mocap.mocap.playing.PlaybackManager.playbacks;
			if (map == null || playbacks.isEmpty()) { return; }
			server.getPlayerList().getPlayers().get(0).level().players().stream().filter((p) -> p instanceof FakePlayer).findFirst()
					.ifPresent((p) -> map.put(playbacks.iterator().next().getCurrentTick(), p.position()));
		});
	}

	/** How far actors get from the recorded path with "player_physics". */
	private void testPhysicsPath()
	{
		resetPosition();
		BlockPos center = blockAt(0, 0, 0);
		for (int x = -1; x <= 1; x++)
		{
			for (int i = 0; i < 3; i++) { for (int y = 0; y <= i; y++) { place(center.offset(x, y, 5 + 2 * i), Blocks.STONE.defaultBlockState()); place(center.offset(x, y, 6 + 2 * i), Blocks.STONE.defaultBlockState()); } }
		}
		command("gamemode survival @s");
		command("mocap recording start");
		ctx.waitTicks(5);
		ctx.getInput().holdKey((options) -> options.keyUp);
		ctx.getInput().holdKey((options) -> options.keySprint);
		ctx.getInput().holdKey((options) -> options.keyJump);
		ctx.waitTicks(60);
		ctx.getInput().releaseKey((options) -> options.keyJump);
		ctx.getInput().releaseKey((options) -> options.keySprint);
		ctx.getInput().releaseKey((options) -> options.keyUp);
		ctx.waitTicks(20);
		Vec3 end = server((server) -> player(server).position());
		save("physics");
		command("gamemode creative @s");
		run((server) -> player(server).teleportTo(5.5, player(server).getY(), 0.5));

		java.util.Map<Integer, Vec3> path = new java.util.HashMap<>();
		for (String physics : new String[] {"false", "true"})
		{
			command("mocap settings advanced player_physics " + physics);
			command("mocap playback start physics");
			Vec3 last = null;
			double max = 0.0;
			// positions from every server tick, the client can be behind and miss some of them
			java.util.Map<Integer, Vec3> positions = new java.util.concurrent.ConcurrentHashMap<>();
			samples = positions;
			waitFor((server) -> net.mt1006.mocap.mocap.playing.PlaybackManager.playbacks.isEmpty());
			samples = null;
			int lastTick = positions.keySet().stream().mapToInt(Integer::intValue).max().orElse(-1);
			last = positions.get(lastTick);
			if (physics.equals("false")) { path.putAll(positions); }
			else
			{
				for (var entry : positions.entrySet())
				{
					if (path.containsKey(entry.getKey())) { max = Math.max(max, entry.getValue().distanceTo(path.get(entry.getKey()))); }
				}
			}
			System.out.println("PHYSICS " + physics + " ticks " + positions.size() + " of " + (lastTick + 1));
			check(positions.size() > 50, "positions should be sampled, got " + positions.size());
			System.out.println("PHYSICS " + physics + ": recorded end " + end + ", actor's end " + last + ", largest distance from the path " + max);
			check(last.distanceTo(end) < 0.1 && max < 0.01, "actor should follow the recorded path, end " + last + ", distance " + max);
			command("mocap playback stop_all");
			ctx.waitTicks(2);
		}

		// changed world
		for (int x = -1; x <= 1; x++) { for (int y = 0; y < 5; y++) { place(center.offset(x, y, 3), Blocks.GLASS.defaultBlockState()); } }
		command("mocap playback start physics");
		ctx.waitTicks(40);
		double z = server((server) -> actor(server).getZ());
		System.out.println("PHYSICS wall: stopped at " + z);
		check(z < center.getZ() + 3.0, "actor should be stopped by a wall, z " + z);
		command("mocap playback stop_all");
		ctx.waitTicks(2);
		for (int x = -1; x <= 1; x++) { for (int y = 0; y < 5; y++) { setAir(center.offset(x, y, 3)); } }
		for (int y = -1; y >= -3; y--) { setAir(center.offset(0, y, 0)); }
		command("mocap playback start physics");
		ctx.waitTicks(5);
		double lowest = server((server) -> actor(server).getY());
		System.out.println("PHYSICS hole: fell to " + lowest + " from " + center.getY());
		check(lowest < center.getY() - 0.2, "actor should fall into a hole, y " + lowest);
		command("mocap playback stop_all");
		place(center.offset(0, -1, 0), Blocks.GRASS_BLOCK.defaultBlockState());
		place(center.offset(0, -2, 0), Blocks.DIRT.defaultBlockState());
		place(center.offset(0, -3, 0), Blocks.DIRT.defaultBlockState());
		run((server) -> BlockPos.betweenClosed(center.offset(-1, 0, 5), center.offset(1, 2, 10)).forEach((pos) -> player(server).level().setBlock(pos, Blocks.AIR.defaultBlockState(), 2)));
	}

	/** Buildings of other players can't be removed when starting playback. */
	private void testEffectsOthers()
	{
		resetPosition();
		BlockPos own = blockAt(2, 0, 0), other = blockAt(-4, 0, 0);
		place(own, Blocks.STONE.defaultBlockState());
		command("mocap recording start");
		ctx.waitTicks(10);
		run((server) -> player(server).gameMode.destroyBlock(own));
		place(other, Blocks.COBBLESTONE.defaultBlockState());
		ctx.waitTicks(10);
		save("effects_others");
		command("mocap playback start effects_others");
		check(blockIs(own, Blocks.STONE), "own block should be restored");
		check(blockIs(other, Blocks.COBBLESTONE), "blocks placed by others shouldn't be removed");
		ctx.waitTicks(20);
		check(blockIs(own, Blocks.AIR), "own block should be destroyed again");
		setAir(other);
	}

	private static net.minecraft.world.Container container(net.minecraft.server.MinecraftServer server, BlockPos pos)
	{
		return (net.minecraft.world.Container)player(server).level().getBlockEntity(pos);
	}

	private static net.minecraft.world.level.block.entity.SignBlockEntity sign(net.minecraft.server.MinecraftServer server, BlockPos pos)
	{
		return (net.minecraft.world.level.block.entity.SignBlockEntity)player(server).level().getBlockEntity(pos);
	}

	private String signText(BlockPos pos)
	{
		//? if >=1.20.6 {
		return server((server) -> sign(server, pos).saveWithoutMetadata(server.registryAccess()).toString().contains("Hello") ? "Hello" : "");
		//?} elif <1.20.6 {
		/*return server((server) -> sign(server, pos).saveWithoutMetadata().toString().contains("Hello") ? "Hello" : "");
		*///?}
	}

	/** "The TNT broke the block while recording, but when I play it back, it's still broken", "why i am getting 4 tnt?" */
	private void testExplosion()
	{
		resetPosition();
		BlockPos tnt = blockAt(6, 0, 0), stone = blockAt(7, 0, 0), bystander = blockAt(6, 0, 1), barrel = blockAt(6, 0, -1);
		run((server) ->
		{
			//? if >=1.21.8 {
			player(server).level().setBlockAndUpdate(tnt, Blocks.TNT.defaultBlockState());
			player(server).level().setBlockAndUpdate(stone, Blocks.OAK_PLANKS.defaultBlockState());
			//?} elif <1.21.8 {
			/*player(server).serverLevel().setBlockAndUpdate(tnt, Blocks.TNT.defaultBlockState());
			player(server).serverLevel().setBlockAndUpdate(stone, Blocks.OAK_PLANKS.defaultBlockState());
			*///?}
			player(server).level().setBlockAndUpdate(barrel, Blocks.BARREL.defaultBlockState());
			container(server, barrel).setItem(0, new ItemStack(Items.EMERALD, 5));
		});

		command("mocap recording start");
		ctx.waitTicks(10);
		useOnBlock(new ItemStack(Items.FLINT_AND_STEEL), tnt);
		//? if >=1.21.8 {
		waitFor((server) -> player(server).level().getBlockState(stone).isAir());
		//?} elif <1.21.8 {
		/*waitFor((server) -> player(server).serverLevel().getBlockState(stone).isAir());
		*///?}
		ctx.waitTicks(3);
		save("explosion");
		check(blockIs(stone, Blocks.AIR), "planks should be destroyed while recording");

		command("mocap playback start explosion");
		check(blockIs(stone, Blocks.OAK_PLANKS), "destroyed planks should be restored on playback start");
		check(blockIs(tnt, Blocks.TNT), "tnt should be restored on playback start");
		check(server((server) -> container(server, barrel).getItem(0).getCount()) == 5, "items in the destroyed barrel should be restored");
		ctx.waitTicks(25);
		long tntCount = countEntities("tnt");
		check(tntCount == 1, "there should be only one lit tnt, got " + tntCount);

		// placed during playback, so only a real explosion could destroy it
		//? if >=1.21.8 {
		run((server) -> player(server).level().setBlockAndUpdate(bystander, Blocks.GLASS.defaultBlockState()));
		waitFor((server) -> player(server).level().getBlockState(stone).isAir());
		//?} elif <1.21.8 {
		/*run((server) -> player(server).serverLevel().setBlockAndUpdate(bystander, Blocks.GLASS.defaultBlockState()));
		waitFor((server) -> player(server).serverLevel().getBlockState(stone).isAir());
		*///?}
		ctx.waitTicks(3);
		check(blockIs(stone, Blocks.AIR), "planks should be destroyed in playback");
		check(blockIs(barrel, Blocks.AIR), "barrel should be destroyed in playback");
		check(countEntities("tnt") == 0, "tnt should disappear");
		setAir(bystander);
	}

	/** "how come when i walk to record a fishing scene my fishing rod is replaced with a cow...?" */
	private void testFishing()
	{
		resetPosition();
		command("mocap recording start");
		ctx.waitTicks(3);
		run((server) ->
		{
			ItemStack rod = new ItemStack(Items.FISHING_ROD);
			player(server).setItemInHand(InteractionHand.MAIN_HAND, rod);
			//? if >=1.21.8 {
			player(server).gameMode.useItem(player(server), player(server).level(), rod, InteractionHand.MAIN_HAND);
			//?} elif <1.21.8 {
			/*player(server).gameMode.useItem(player(server), player(server).serverLevel(), rod, InteractionHand.MAIN_HAND);
			*///?}
		});
		ctx.waitTicks(30);
		check(countEntities("fishing_bobber") == 1, "real bobber should exist");
		save("fishing");
		run((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
		ctx.waitTicks(5);
		check(countEntities("fishing_bobber") == 0, "real bobber should disappear");

		command("mocap playback start fishing");
		ctx.waitTicks(15);
		check(countEntities("cow") == 0, "fishing bobber shouldn't be replaced with a cow");
		check(countEntities("fishing_bobber") == 1, "there should be a fishing bobber");
		check(server((server) -> actor(server).fishing instanceof FishingHook), "bobber should belong to the actor");
	}

	/** "motion capture doesn't record sound of steps" */
	private void testStepSounds()
	{
		resetPosition();
		command("mocap recording start");
		ctx.getInput().holdKeyFor(options -> options.keyUp, 40);
		save("steps");

		int steps = countStepSounds();
		check(steps >= 3, "actor should make step sounds, got " + steps);

		command("mocap settings playback step_sounds false");
		steps = countStepSounds();
		check(steps == 0, "there shouldn't be any step sounds when they are disabled, got " + steps);
		command("mocap settings playback step_sounds true");
	}

	private static SoundEventListener createListener(List<String> sounds)
	{
		return new SoundEventListener()
		{
			//? if >=26.4 {
			@Override public void onPlaySound(SoundInstance sound, WeighedSoundEvents events, float range, boolean flag)
			//?} elif <1.20.4 {
			/*@Override public void onPlaySound(SoundInstance sound, WeighedSoundEvents events)
			*///?} elif >=1.20.4 && <26.4 {
			/*@Override public void onPlaySound(SoundInstance sound, WeighedSoundEvents events, float range)
			*///?}
			{
				//? if >=1.21.11 {
				sounds.add(sound.getIdentifier().getPath());
				//?} elif <1.21.11 {
				/*sounds.add(sound.getLocation().getPath());
				*///?}
			}
		};
	}

	private int countStepSounds()
	{
		List<String> sounds = new CopyOnWriteArrayList<>();
		SoundEventListener listener = createListener(sounds);
		ctx.runOnClient((minecraft) -> minecraft.getSoundManager().addListener(listener));
		command("mocap playback start steps");
		ctx.waitTicks(45);
		ctx.runOnClient((minecraft) -> minecraft.getSoundManager().removeListener(listener));
		return (int)sounds.stream().filter((s) -> s.endsWith(".step")).count();
	}

	/** "this bow i was holding while recording is not appearing in skeletons hand" */
	private void testMobEquipment()
	{
		recordWithItems();
		command("mocap playback start equipped Skeleton player_as_entity minecraft:skeleton");
		ctx.waitTicks(10);

		String items = ctx.computeOnClient((minecraft) ->
		{
			for (Entity entity : minecraft.level.entitiesForRendering())
			{
				if (entity instanceof Skeleton skeleton) { return skeleton.getMainHandItem() + " " + skeleton.getItemBySlot(EquipmentSlot.HEAD); }
			}
			return "no skeleton";
		});
		check(items.contains("iron_sword") && items.contains("diamond_helmet"), "skeleton should have recorded items, got: " + items);
	}

	/** "when i start delay any npc they somehow had shield, boots and wooden sword" */
	private void testDelayedEquipment()
	{
		recordWithItems();
		command("mocap playback modifiers set time start_delay 0.5");
		command("mocap playback start equipped");
		ctx.waitTicks(20);
		String items = server((server) -> actor(server).getMainHandItem() + " " + actor(server).getItemBySlot(EquipmentSlot.HEAD)
				+ " " + actor(server).getOffhandItem() + " " + actor(server).getItemBySlot(EquipmentSlot.FEET));
		check(items.contains("iron_sword") && items.contains("diamond_helmet"), "actor should have recorded items, got: " + items);
		//? if >=1.21.1 {
		check(items.split("minecraft:air", -1).length == 3, "actor shouldn't have any other items, got: " + items);
		//?} elif <1.21.1 {
		/*check(items.split(" air", -1).length == 3, "actor shouldn't have any other items, got: " + items);
		*///?}
		command("mocap playback modifiers reset");
	}

	private void recordWithItems()
	{
		if (server((server) -> net.mt1006.mocap.mocap.files.RecordingFiles.list().contains("equipped"))) { return; }
		resetPosition();
		run((server) ->
		{
			player(server).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
			player(server).setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
		});
		command("mocap recording start");
		ctx.waitTicks(40);
		save("equipped");
		run((server) ->
		{
			player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			player(server).setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
		});
	}

	/** "they hit each other instead of me, even though they are looking directly at me" + error with hit_range enabled */
	private void testHitting()
	{
		resetPosition();
		command("mocap recording start");
		ctx.waitTicks(15);
		ctx.getInput().pressKey(options -> options.keyAttack);
		ctx.waitTicks(20);
		save("hit");

		run((server) ->
		{
			spawnMob(server(player(server)), "villager", player(server).position().add(0.0, 0.0, 2.0), "target");
			spawnMob(server(player(server)), "pig", player(server).position().add(0.0, 0.0, -0.4), "behind");
			player(server).teleportTo(player(server).getX() + 5.0, player(server).getY(), player(server).getZ());
		});

		command("mocap settings playback hit_range 1.0");
		command("mocap playback start hit");
		ctx.waitTicks(25);
		check(isHurt("target"), "entity in front of the actor should be hit");
		check(!isHurt("behind"), "entity behind the actor shouldn't be hit");
		check(fakePlayers().size() == 1, "playback shouldn't be stopped by hitting an entity");
		//? if >=1.21.11 {
		command("mocap settings playback hit_range 0");
		command("kill @e[type=!player]");
	}

	/** "it doesnt seem like I can be damaged by a recorded player whos spearing me" */
	private void testSpear()
	{
		resetPosition();
		Item spear = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("iron_spear"));
		check(spear != Items.AIR, "there should be a spear item");
		run((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(spear)));
		ctx.waitTicks(5);

		Vec3 start = server((server) -> player(server).position());
		command("mocap recording start");
		ctx.getInput().holdKey(options -> options.keyUse);
		ctx.waitTicks(15);
		ctx.getInput().holdKey(options -> options.keySprint);
		ctx.getInput().holdKeyFor(options -> options.keyUp, 35);
		ctx.getInput().releaseKey(options -> options.keySprint);
		ctx.getInput().releaseKey(options -> options.keyUse);
		save("spear");
		run((server) -> player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));

		run((server) -> spawnMob(server(player(server)), "villager", start.add(0.0, 0.0, 5.0), "target"));
		command("mocap settings playback hit_range 1.0");
		command("mocap playback start spear");
		ctx.waitTicks(55);
		check(isHurt("target"), "entity should be hurt by a spear");
		command("mocap settings playback hit_range 0");
		command("kill @e[type=!player]");
	}

		//?} elif <1.21.11 {
		/*command("mocap settings playback hit_range 0");
		command("kill @e[type=!player]");
	}

		*///?}
	/** "the amount of animals in the area multiply by the amount of recordings in the scene" */
	private void testDeduplication()
	{
		resetPosition();
		command("mocap settings recording track_entities minecraft:panda");
		run((server) -> spawnMob(server(player(server)), "panda", player(server).position().add(0.0, 0.0, 4.0), "cow"));
		for (String name : List.of("cow1", "cow2"))
		{
			command("mocap recording start");
			ctx.waitTicks(40);
			save(name);
		}
		command("kill @e[type=panda]");
		ctx.waitTicks(25);

		command("mocap scenes add cows");
		command("mocap scenes add_to cows cow1");
		command("mocap scenes add_to cows cow2");
		command("mocap playback start .cows");
		ctx.waitTicks(10);
		check(countEntities("panda") == 2, "by default every recording should have its own panda, got " + countEntities("panda"));
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap settings playback deduplicate_entities true");
		command("mocap playback start .cows");
		ctx.waitTicks(10);
		check(countEntities("panda") == 1, "there should be only one panda, got " + countEntities("panda"));
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap scenes modify .cows 002-cow2 transformations offset 3 0 0");
		command("mocap playback start .cows");
		ctx.waitTicks(10);
		check(countEntities("panda") == 2, "moved recording should still have its own panda, got " + countEntities("panda"));
		command("mocap settings playback deduplicate_entities false");
		command("mocap settings recording track_entities @vehicles;@projectiles;@items");
	}

	/** "theres an obstacle in the way - the player wouldnt just run into it or stop, instead they might jump over it" */
	private void testJumpOverObstacles()
	{
		resetPosition();
		command("fill ~-5 ~-3 ~-5 ~5 ~-1 ~25 dirt");
		command("fill ~-5 ~ ~-5 ~5 ~8 ~25 air");
		Vec3 start = server((server) -> player(server).position());
		command("tp @s ~ ~ ~ 0 0");
		command("mocap recording start");
		ctx.waitTicks(5);
		ctx.getInput().holdKey((options) -> options.keyUp);
		ctx.waitTicks(60);
		ctx.getInput().releaseKey((options) -> options.keyUp);
		ctx.waitTicks(15);
		save("runner");
		double end = server((server) -> player(server).position().z) - start.z;
		check(end > 8.0, "player should walk forward, moved " + end);
		run((server) -> player(server).teleportTo(start.x + 4.0, start.y, start.z - 3.0));

		// walls with one and two steps, and one that is too high
		BlockPos wall = BlockPos.containing(start).offset(0, 0, 4);
		run((server) -> BlockPos.betweenClosed(wall.offset(-3, 0, 0), wall.offset(3, 0, 0)).forEach((pos) -> player(server).level().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState())));
		double[] without = playRunner(start), with;
		command("mocap settings playback jump_over_obstacles true");
		with = playRunner(start);
		//? if <1.20.2 || >=26.4 {
		System.out.println("JUMP recorded " + end + ", without it " + without[0] + " height " + without[1] + ", with it " + with[0] + ", height " + with[1]);
		//?} elif >=1.20.2 && <26.4 {
		/*System.out.println("JUMP recorded " + end + ", without it " + without[0] + ", with it " + with[0] + ", height " + with[1]);
		*///?}
		check(without[0] < 4.5, "without the setting it should stop at the wall, got to " + without[0]);
		check(with[0] > end - 0.5 && with[1] > 0.9, "it should jump over the wall, got to " + with[0] + ", height " + with[1]);

		run((server) -> BlockPos.betweenClosed(wall.offset(-3, 1, 0), wall.offset(3, 1, 0)).forEach((pos) -> player(server).level().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState())));
		double[] tooHigh = playRunner(start);
		check(tooHigh[0] < 4.5 && tooHigh[1] < 0.1, "it shouldn't jump if the wall is too high, got to " + tooHigh[0] + ", height " + tooHigh[1]);

		run((server) -> BlockPos.betweenClosed(wall.offset(-3, 0, 0), wall.offset(3, 1, 0)).forEach((pos) -> player(server).level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())));
		double[] free = playRunner(start);
		check(free[1] < 0.1, "it shouldn't jump without a reason, height " + free[1]);
		command("mocap settings playback jump_over_obstacles false");
	}

	/** Returns how far the actor got and how high it jumped. */
	private double[] playRunner(Vec3 start)
	{
		command("mocap playback start runner");
		double distance = 0.0, height = 0.0;
		for (int i = 0; i < 100; i++)
		{
			ctx.waitTick();
			List<FakePlayer> actors = fakePlayers();
			if (actors.isEmpty()) { break; }
			distance = actors.get(0).getZ() - start.z;
			height = Math.max(height, actors.get(0).getY() - start.y);
			if (i == 24) { ctx.takeScreenshot("jump"); }
		}
		command("mocap playback stop_all");
		ctx.waitTicks(2);
		return new double[] {distance, height};
	}

	/** Recording goes to the Nether and back, it should be played as one. */
	private void testChangeDimension()
	{
		command("execute in the_nether run forceload add 0 0");
		ctx.waitTicks(20);
		command("execute in the_nether run fill 0 99 0 8 99 8 stone");
		command("execute in the_nether run fill 0 100 0 8 104 8 air");
		resetPosition();
		command("mocap recording start");
		ctx.waitTicks(20);
		command("execute in the_nether run tp @s 4.5 100 4.5");
		ctx.waitTicks(40);
		command("execute in overworld run tp @s 3.5 -60 3.5");
		ctx.waitTicks(20);
		command("mocap recording stop");
		command("mocap recording save trip");
		ctx.waitTicks(5);

		List<Integer> delays = server((server) ->
		{
			SceneData data = new SceneData();
			data.load(CommandOutput.DUMMY, SceneFile.get(CommandOutput.DUMMY, "trip"));
			return data.elements.stream().map((element) -> element.getModifiers().getTimeModifiers().getStartDelay().ticks).toList();
		});
		System.out.println("DIMENSION start delays " + delays);
		check(delays.size() == 3 && delays.get(0) == 0, "scene should have three parts, got " + delays);

		command("mocap playback start trip");
		List<String> seen = new java.util.ArrayList<>();
		for (int i = 0; i < 95; i++)
		{
			ctx.waitTick();
			String where = server((server) ->
			{
				StringBuilder text = new StringBuilder();
				for (ServerLevel level : server.getAllLevels())
				{
					// actors which haven't started yet, are far away
					long count = level.players().stream().filter((player) -> player instanceof FakePlayer && player.position().length() < 10000.0).count();
					//? if >=1.21.11 {
					if (count > 0) { text.append(level.dimension().identifier().getPath()).append(count); }
					//?} elif <1.21.11 {
					/*if (count > 0) { text.append(level.dimension().location().getPath()).append(count); }
					*///?}
				}
				return text.toString();
			});
			if (seen.isEmpty() || !seen.get(seen.size() - 1).equals(i + where) && !seen.get(seen.size() - 1).replaceAll("^[0-9]+ ", "").equals(where)) { seen.add(i + " " + where); }
		}
		System.out.println("DIMENSION actors " + seen);
		List<String> order = seen.stream().map((text) -> text.replaceAll("^[0-9]+ ", "")).filter((text) -> !text.isEmpty()).toList();
		check(order.equals(List.of("overworld1", "the_nether1", "overworld1")), "actor should go to the nether and back, got " + seen);
		command("mocap playback stop_all");
	}

	/** Works on the server thread, unlike fakePlayers(). */
	private static FakePlayer findActor(net.minecraft.server.MinecraftServer server)
	{
		return (FakePlayer)server.overworld().players().stream().filter((player) -> player instanceof FakePlayer).findFirst().orElse(null);
	}

	/** After the last step players should see the actor exactly where it is, also if it stops at once. */
	private void testStandStill()
	{
		resetPosition();
		command("tp @s ~ ~ ~ 0 0");
		command("mocap recording start");
		ctx.waitTicks(5);
		ctx.getInput().holdKey((options) -> options.keyUp);
		ctx.getInput().holdKey((options) -> options.keySprint);
		ctx.waitTicks(30);
		ctx.getInput().releaseKey((options) -> options.keySprint);
		ctx.getInput().releaseKey((options) -> options.keyUp);
		ctx.runOnClient((minecraft) -> minecraft.player.setDeltaMovement(Vec3.ZERO));
		ctx.waitTicks(60);
		save("stand");
		command("tp @s ~5 ~ ~-6");
		command("mocap playback start stand");

		StringBuilder distances = new StringBuilder();
		Vec3 last = null;
		double max = 0.0;
		int still = 0, samples = 0;
		for (int i = 0; i < 93; i++)
		{
			ctx.waitTick();
			Vec3 real = server((server) -> findActor(server) != null ? findActor(server).position() : null);
			Vec3 seen = ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((player) -> player != minecraft.player).map((player) -> player.position()).findFirst().orElse(null));
			if (real == null || seen == null) { continue; }
			still = (i > 25 && real.equals(last)) ? still + 1 : 0;
			last = real;
			if (still < 6) { continue; } // clients move it smoothly for a few ticks
			samples++;
			max = Math.max(max, real.distanceTo(seen));
			if (still % 6 == 0) { distances.append(String.format(java.util.Locale.ROOT, " %.3f", real.distanceTo(seen))); }
		}
		System.out.println("STANDSTILL away by" + distances + ", samples " + samples);
		check(samples > 10 && max < 0.01, "players should see the actor where it is, away by " + max);
		command("mocap playback stop_all");
	}

	/** Actor shouldn't be visible on the way between both places. */
	private void testTeleport()
	{
		resetPosition();
		Vec3 start = server((server) -> player(server).position());
		command("mocap recording start");
		ctx.waitTicks(10);
		command("tp @s ~30 ~ ~");
		ctx.waitTicks(20);
		save("teleport");
		command("tp @s ~-15 ~ ~-6");
		ctx.waitTicks(10);
		command("mocap playback start teleport");
		List<Double> between = new java.util.ArrayList<>();
		boolean arrived = false;
		for (int i = 0; i < 28; i++)
		{
			ctx.waitTick();
			double x = ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((player) -> player != minecraft.player).map((player) -> player.getX()).findFirst().orElse(-1000.0)) - start.x;
			if (x > 1.0 && x < 29.0) { between.add(x); }
			arrived |= Math.abs(x - 30.0) < 0.1;
			if (i % 3 == 0)
			{
				double finX = x;
				System.out.println("TELEPORT tick " + i + " client " + finX + ", server " + server((server) -> findActor(server) != null ? findActor(server).getX() - start.x : null));
			}
		}
		System.out.println("TELEPORT between " + between + ", arrived " + arrived);
		check(arrived && between.isEmpty(), "actor should be teleported at once, seen at " + between);
		command("mocap playback stop_all");
	}

	/** "is there any option to multiply the players", "every recording will start at a random time" */
	private void testArmy()
	{
		resetPosition();
		// other tests leave holes and blocks behind
		command("fill ~-5 ~-3 ~-5 ~35 ~-1 ~35 dirt");
		command("fill ~-5 ~ ~-5 ~35 ~8 ~35 air");
		command("mocap recording start");
		ctx.waitTicks(5);
		ctx.getInput().holdKey((options) -> options.keyUp);
		ctx.waitTicks(60);
		ctx.getInput().releaseKey((options) -> options.keyUp);
		ctx.waitTicks(40);
		save("soldier");

		command("mocap scenes add_many army soldier 12 2 4");
		command("mocap playback start .army");
		ctx.waitTicks(10);
		List<Vec3> actors = fakePlayers().stream().map(Entity::position).toList();
		check(actors.size() == 12, "there should be 12 actors, got " + actors.size());
		double minX = actors.stream().mapToDouble(Vec3::x).min().orElse(0.0), minZ = actors.stream().mapToDouble(Vec3::z).min().orElse(0.0);
		for (int i = 0; i < 12; i++)
		{
			Vec3 expected = new Vec3(minX + (i % 4) * 2.0, actors.get(0).y, minZ + (i / 4) * 2.0);
			check(actors.stream().filter((pos) -> pos.distanceTo(expected) < 0.1).count() == 1, "there should be one actor at " + expected + ", actors: " + actors);
		}
		ctx.takeScreenshot("army");
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap scenes add_many random soldier 10 1.5 10 1 3");
		command("mocap playback start .random");
		ctx.waitTicks(10);
		List<Vec3> formation = fakePlayers().stream().map(Entity::position).toList();
		check(formation.size() == 10, "all of them should be there from the beginning, got " + formation.size());
		int early = -1, middle = 0, late = 0;
		for (int i = 0; i < 90; i++)
		{
			ctx.waitTick();
			List<FakePlayer> soldiers = fakePlayers();
			int moving = 0;
			for (int k = 0; k < Math.min(formation.size(), soldiers.size()); k++) { if (soldiers.get(k).position().distanceTo(formation.get(k)) > 0.2) { moving++; } }
			if (early == -1) { early = moving; }
			if (moving > 0 && moving < 10) { middle = moving; }
			late = Math.max(late, moving);
		}
		System.out.println("ARMY moving in the beginning " + early + ", then " + middle + ", at the end " + late);
		check(early == 0, "nobody should move before the minimum delay, got " + early);
		check(middle > 0, "they shouldn't start moving at the same time");
		check(late == 10, "all of them should move after the maximum delay, got " + late);
		command("mocap playback stop_all");
		ctx.waitTicks(3);

		command("mocap scenes add_many big soldier 300 1.5 20 0 2");
		command("mocap playback start .big");
		ctx.waitTicks(100);
		//? if >=1.20.4 {
		System.out.println("ARMY of " + fakePlayers().size() + ": " + server((server) -> server.getAverageTickTimeNanos() / 1000000.0) + " ms per tick, " + ctx.computeOnClient((minecraft) -> minecraft.getFps()) + " FPS");
		//?} elif <1.20.4 {
		/*System.out.println("ARMY of " + fakePlayers().size() + ": " + server((server) -> server.getAverageTickTime()) + " ms per tick, " + ctx.computeOnClient((minecraft) -> minecraft.getFps()) + " FPS");
		*///?}
		check(fakePlayers().size() == 300, "there should be 300 actors, got " + fakePlayers().size());
		ctx.takeScreenshot("big_army");
		command("mocap playback stop_all");
		ctx.waitTicks(3);
	}

	/** "can i make the bot storger like more hearts", "how to hide a player's nametag", "is there anyway to teleport to my actors" */
	private void testActorSettings()
	{
		resetPosition();
		command("mocap recording start");
		ctx.waitTicks(40);
		save("settings");

		command("mocap settings playback actor_health 60");
		command("mocap settings playback hide_nametags true");
		command("mocap playback start settings");
		ctx.waitTicks(3);
		check(server((server) -> actor(server).getHealth() == 60.0f && actor(server).getMaxHealth() == 60.0f), "actor should have more health");
		//? if >=1.21.10 {
		check(server((server) -> actor(server).getGameProfile().name().isEmpty()), "actor shouldn't have a name");
		//?} elif <1.21.10 {
		/*check(server((server) -> actor(server).getGameProfile().getName().isEmpty()), "actor shouldn't have a name");
		*///?}

		Vec3 actorPos = fakePlayers().get(0).position();
		run((server) -> player(server).teleportTo(actorPos.x + 20.0, actorPos.y, actorPos.z));
		String id = server((server) -> net.mt1006.mocap.mocap.playing.PlaybackManager.playbacks.iterator().next().getId());
		command("mocap playback teleport_to " + id);
		check(server((server) -> player(server).position()).distanceTo(actorPos) < 0.5, "player should be teleported to the actor");
		command("mocap settings playback actor_health 0");
		command("mocap settings playback hide_nametags false");
	}

	/** "The command runs fine with the quotes, but the wolf always spawns passive" */
	private void testQuotedNbt()
	{
		recordWithItems();
		command("mocap playback start equipped Baby player_as_entity minecraft:villager \"{Age:-24000}\"");
		ctx.waitTicks(5);
		//? if >=26.2 {
		check(server((server) -> player(server).level().getEntities(EntityTypes.VILLAGER, (e) -> true).stream().anyMatch(LivingEntity::isBaby)),
		//?} elif <1.21.8 {
		/*check(server((server) -> player(server).serverLevel().getEntities(EntityType.VILLAGER, (e) -> true).stream().anyMatch(LivingEntity::isBaby)),
		*///?} elif >=1.21.8 && <26.2 {
		/*check(server((server) -> player(server).level().getEntities(EntityType.VILLAGER, (e) -> true).stream().anyMatch(LivingEntity::isBaby)),
		*///?}
				"nbt in quotes should be applied");
	}

	/** "Doing any action that uses the arm swing animation (such as placing a block) results in a hit" */
	private void testSwingWithoutHit()
	{
		resetPosition();
		BlockPos ground = blockAt(0, -1, 2);
		command("mocap recording start");
		ctx.waitTicks(15);
		useOnBlock(new ItemStack(Items.STONE), ground);
		//? if >=26.3 {
		run((server) -> player(server).swing(InteractionHand.MAIN_HAND, player(server).getMainHandItem().getAttackAnimation(), true));
		//?} elif <26.3 {
		/*run((server) -> player(server).swing(InteractionHand.MAIN_HAND));
		*///?}
		ctx.waitTicks(20);
		save("placing");
		run((server) ->
		{
			spawnMob(server(player(server)), "villager", player(server).position().add(0.0, 0.0, 2.0), "target");
			player(server).teleportTo(player(server).getX() + 5.0, player(server).getY(), player(server).getZ());
		});

		command("mocap settings playback hit_range 1.0");
		command("mocap playback start placing");
		ctx.waitTicks(30);
		check(!isHurt("target"), "actor shouldn't hit an entity when placing a block");
		command("mocap settings playback hit_range 0");
		command("kill @e[type=!player]");
	}

	//? if >=1.21.8 {
	/** "All the other animals are shown when i play the recording except Happy Ghast" */
	private void testHappyGhast()
	{
		resetPosition();
		command("mocap settings recording track_entities *");
		run((server) -> spawnMob(server(player(server)), "happy_ghast", player(server).position().add(0.0, 6.0, 8.0), "ghast"));
		command("mocap recording start");
		ctx.waitTicks(30);
		save("ghast");
		command("kill @e[type=!player]");
		ctx.waitTicks(25);

		command("mocap playback start ghast");
		ctx.waitTicks(15);
		check(countEntities("happy_ghast") == 1, "happy ghast should be played, got " + countEntities("happy_ghast"));
		command("mocap settings recording track_entities @vehicles;@projectiles;@items");
	}

	//?}
	private void testItemPickup()
	{
		resetPosition();
		command("kill @e[type=!player]");
		ctx.waitTicks(30);
		command("kill @e[type=!player]"); // loot of killed mobs
		ctx.waitTicks(5);
		//? if >=1.21.8 {
		run((server) -> player(server).level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(player(server).level(),
		//?} elif <1.21.8 {
		/*run((server) -> player(server).serverLevel().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(player(server).serverLevel(),
		*///?}
				player(server).getX(), player(server).getY(), player(server).getZ() + 4.0, new ItemStack(Items.DIAMOND))));
		command("mocap recording start");
		ctx.waitTicks(20);
		run((server) -> player(server).teleportTo(player(server).getX(), player(server).getY(), player(server).getZ() + 4.0));
		ctx.waitTicks(20);
		save("pickup");
		run((server) -> player(server).teleportTo(player(server).getX() + 6.0, player(server).getY(), player(server).getZ())); // so it won't pick it up

		List<String> sounds = new CopyOnWriteArrayList<>();
		SoundEventListener listener = createListener(sounds);
		ctx.runOnClient((minecraft) -> minecraft.getSoundManager().addListener(listener));
		command("mocap playback start pickup");
		ctx.waitTicks(10);
		check(countPlayedDiamonds() == 1, "item should be played, got " + countPlayedDiamonds());
		ctx.waitTicks(25);
		ctx.runOnClient((minecraft) -> minecraft.getSoundManager().removeListener(listener));
		check(countPlayedDiamonds() == 0, "item should disappear after picking it up");
		check(sounds.stream().anyMatch((s) -> s.contains("item.pickup")), "there should be a sound of picking up an item: " + sounds);
	}

	/** Items dropped in a playback appear again every time, so nobody should get them, unless it's enabled. */
	private void testItemDuplication()
	{
		resetPosition();
		command("clear @s");
		command("kill @e[type=!player]");
		ctx.waitTicks(30);
		command("kill @e[type=!player]"); // loot of killed mobs
		ctx.waitTicks(5);
		BlockPos hopper = blockAt(4, 0, 4);
		command("mocap recording start");
		ctx.waitTicks(3);
		for (int x : new int[] {-4, 4})
		{
			run((server) ->
			{
				//? if >=1.21.8 {
				var item = new net.minecraft.world.entity.item.ItemEntity(player(server).level(), hopper.getX() + 0.5 + (x - 4), hopper.getY() + 0.8, hopper.getZ() + 0.5, new ItemStack(Items.DIAMOND));
				//?} elif <1.21.8 {
				/*var item = new net.minecraft.world.entity.item.ItemEntity(player(server).serverLevel(), hopper.getX() + 0.5 + (x - 4), hopper.getY() + 0.8, hopper.getZ() + 0.5, new ItemStack(Items.DIAMOND));
				*///?}
				item.setDeltaMovement(Vec3.ZERO);
				item.setNoGravity(true);
				//? if >=1.21.8 {
				player(server).level().addFreshEntity(item);
				//?} elif <1.21.8 {
				/*player(server).serverLevel().addFreshEntity(item);
				*///?}
			});
		}
		ctx.waitTicks(60);
		save("item_duplication");
		command("kill @e[type=item]");
		//? if >=1.21.8 {
		run((server) -> player(server).level().setBlockAndUpdate(hopper, Blocks.HOPPER.defaultBlockState()));
		//?} elif <1.21.8 {
		/*run((server) -> player(server).serverLevel().setBlockAndUpdate(hopper, Blocks.HOPPER.defaultBlockState()));
		*///?}

		for (boolean allowed : new boolean[] {false, true})
		{
			command("mocap settings playback can_pick_up_items " + allowed);
			command("mocap playback start item_duplication");
			ctx.waitTicks(10);
			run((server) -> player(server).teleportTo(hopper.getX() - 7.5, hopper.getY(), hopper.getZ() + 0.5));
			ctx.waitTicks(30);
			int inInventory = server((server) -> player(server).getInventory().countItem(Items.DIAMOND));
			//? if >=1.21.8 {
			int inHopper = server((server) -> ((net.minecraft.world.Container)player(server).level().getBlockEntity(hopper)).countItem(Items.DIAMOND));
			//?} elif <1.21.8 {
			/*int inHopper = server((server) -> ((net.minecraft.world.Container)player(server).serverLevel().getBlockEntity(hopper)).countItem(Items.DIAMOND));
			*///?}
			System.out.println("itemDuplication: allowed " + allowed + ", player got " + inInventory + ", hopper " + inHopper + ", left " + countPlayedDiamonds());
			check(inInventory == (allowed ? 1 : 0), "player got " + inInventory + " items of the playback, allowed: " + allowed);
			check(inHopper == (allowed ? 1 : 0), "hopper got " + inHopper + " items of the playback, allowed: " + allowed);
			check(countPlayedDiamonds() == (allowed ? 0 : 2), "wrong number of items left: " + countPlayedDiamonds());
			command("mocap playback stop_all");
			resetPosition();
		}
		command("mocap settings playback can_pick_up_items false");
		command("clear @s");
		setAir(hopper);
		command("kill @e[type=item]");
	}

	/** "random nicking etc. and skins so it works with multiplying like add_many" */
	private void testArmyNames()
	{
		resetPosition();
		List<String> names = java.util.stream.IntStream.range(0, 20).mapToObj((i) -> "Guard_" + i).toList();
		try
		{
			java.nio.file.Files.write(net.mt1006.mocap.mocap.files.Files.nameListDirectory.toPath().resolve("guards.txt"), names);
			java.nio.file.Files.write(net.mt1006.mocap.mocap.files.Files.skinListDirectory.toPath().resolve("guards.txt"), List.of("from_file knight", "from_file archer", "from_file king"));
		}
		catch (java.io.IOException e) { throw new RuntimeException(e); }

		command("mocap recording start");
		ctx.waitTicks(100);
		save("guard");
		command("mocap scenes add_many guards guard 30 2 10 0 0 \"list/guards\" skin_from_file list/guards");
		command("mocap playback start .guards");
		ctx.waitTicks(30);
		//? if >=1.21.10 {
		List<String> seen = server((server) -> player(server).level().players().stream().filter((player) -> player != player(server)).map((player) -> player.getGameProfile().name()).toList());
		List<String> skins = server((server) -> player(server).level().players().stream().filter((player) -> player != player(server))
				.flatMap((player) -> player.getGameProfile().properties().get("mocap:skin_from_file").stream()).map((property) -> property.value()).toList());
		//?} elif <1.20.2 {
		/*List<String> seen = server((server) -> player(server).serverLevel().players().stream().filter((player) -> player != player(server)).map((player) -> player.getGameProfile().getName()).toList());
		List<String> skins = server((server) -> player(server).serverLevel().players().stream().filter((player) -> player != player(server))
				.flatMap((player) -> player.getGameProfile().getProperties().get("mocap:skin_from_file").stream()).map((property) -> property.getValue()).toList());
		*///?} elif >=1.20.2 && <1.21.8 {
		/*List<String> seen = server((server) -> player(server).serverLevel().players().stream().filter((player) -> player != player(server)).map((player) -> player.getGameProfile().getName()).toList());
		List<String> skins = server((server) -> player(server).serverLevel().players().stream().filter((player) -> player != player(server))
				.flatMap((player) -> player.getGameProfile().getProperties().get("mocap:skin_from_file").stream()).map((property) -> property.value()).toList());
		*///?} elif =1.21.8 {
		/*List<String> seen = server((server) -> player(server).level().players().stream().filter((player) -> player != player(server)).map((player) -> player.getGameProfile().getName()).toList());
		List<String> skins = server((server) -> player(server).level().players().stream().filter((player) -> player != player(server))
				.flatMap((player) -> player.getGameProfile().getProperties().get("mocap:skin_from_file").stream()).map((property) -> property.value()).toList());
		*///?}
		System.out.println("armyNames: " + seen + " " + skins);
		check(seen.size() == 30 && names.containsAll(seen), "all actors should have names from the list, got " + seen);
		check(seen.stream().distinct().count() == 20, "names should repeat only after all of them were used, got " + seen);
		check(skins.size() == 30 && skins.stream().distinct().count() == 3, "all skins of the list should be used, got " + skins);
		command("mocap playback stop_all");

		command("mocap playback start guard \"list/guards\"");
		ctx.waitTicks(5);
		//? if >=1.21.10 {
		check(names.contains(fakePlayers().get(0).getGameProfile().name()), "a single actor should have a name from the list too");
		//?} elif <1.21.10 {
		/*check(names.contains(fakePlayers().get(0).getGameProfile().getName()), "a single actor should have a name from the list too");
		*///?}
		command("mocap playback stop_all");
		command("mocap playback start guard \"list/missing\"");
		ctx.waitTicks(5);
		check(fakePlayers().size() == 1, "a missing list shouldn't stop the playback");
		command("mocap playback stop_all");
		try { java.nio.file.Files.write(net.mt1006.mocap.mocap.files.Files.nameListDirectory.toPath().resolve("pair.txt"), List.of("Pair_a", "Pair_b")); }
		catch (java.io.IOException e) { throw new RuntimeException(e); }
		command("mocap playback start guard \"list/pair\"");
		command("mocap playback start guard \"list/pair\"");
		ctx.waitTicks(5);
		//? if >=1.21.10 {
		List<String> pair = fakePlayers().stream().map((player) -> player.getGameProfile().name()).sorted().toList();
		//?} elif <1.21.10 {
		/*List<String> pair = fakePlayers().stream().map((player) -> player.getGameProfile().getName()).sorted().toList();
		*///?}
		check(pair.equals(List.of("Pair_a", "Pair_b")), "separate playbacks should continue the list, got " + pair);
		command("mocap playback stop_all");
		command("mocap scenes remove guards");
	}

	private void resetPosition()
	{
		run((server) ->
		{
			ServerPlayer player = player(server);
			player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			//? if >=1.21.8 {
			player.teleportTo(player.level(), 0.5, player.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, 0, 0), 0.5, Set.of(), 0.0f, 0.0f, true);
			//?} elif <1.21.3 {
			/*player.teleportTo(player.serverLevel(), 0.5, player.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, 0, 0), 0.5, Set.of(), 0.0f, 0.0f);
			*///?} elif >=1.21.3 && <1.21.8 {
			/*player.teleportTo(player.serverLevel(), 0.5, player.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, 0, 0), 0.5, Set.of(), 0.0f, 0.0f, true);
			*///?}
		});
		ctx.waitTicks(5);
	}

	private void save(String name)
	{
		command("mocap recording stop");
		command("mocap recording save " + name);
	}

	private BlockPos blockAt(int x, int y, int z)
	{
		return server((server) -> player(server).blockPosition().offset(x, y, z));
	}

	private boolean blockIs(BlockPos pos, Block block)
	{
		BlockState state = server((server) -> player(server).level().getBlockState(pos));
		if (!state.is(block)) { System.out.println("Expected " + block + " at " + pos + ", found " + state); }
		return state.is(block);
	}

	private void setAir(BlockPos pos)
	{
		//? if >=1.21.8 {
		run((server) -> player(server).level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
		//?} elif <1.21.8 {
		/*run((server) -> player(server).serverLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
		*///?}
	}

	/** Does the same thing as handling packet sent by the client, including Fabric events. */
	private void useOnBlock(ItemStack itemStack, BlockPos pos)
	{
		useOnBlock(itemStack, pos, Direction.WEST);
	}

	private void useOnBlock(ItemStack itemStack, BlockPos pos, Direction side)
	{
		run((server) ->
		{
			player(server).setItemInHand(InteractionHand.MAIN_HAND, itemStack);
			//? if >=1.21.8 {
			player(server).gameMode.useItemOn(player(server), player(server).level(), itemStack, InteractionHand.MAIN_HAND,
			//?} elif <1.21.8 {
			/*player(server).gameMode.useItemOn(player(server), player(server).serverLevel(), itemStack, InteractionHand.MAIN_HAND,
			*///?}
					new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false));
		});
	}

	private long countPlayedDiamonds()
	{
		return server((server) ->
		{
			long count = 0;
			for (Entity entity : server(player(server)).getAllEntities())
			{
				if (entity instanceof net.minecraft.world.entity.item.ItemEntity item && item.getItem().is(Items.DIAMOND) && !entity.isRemoved()
						//? if >=26.1 {
						&& entity.entityTags().contains(net.mt1006.mocap.mocap.playing.PlaybackManager.MOCAP_ENTITY_TAG)) { count++; }
						//?} elif <26.1 {
						/*&& entity.getTags().contains(net.mt1006.mocap.mocap.playing.PlaybackManager.MOCAP_ENTITY_TAG)) { count++; }
						*///?}
			}
			return count;
		});
	}

	private long countEntities(String type)
	{
		return server((server) ->
		{
			long count = 0;
			//? if >=1.21.8 {
			for (Entity entity : player(server).level().getAllEntities())
			//?} elif <1.21.8 {
			/*for (Entity entity : player(server).serverLevel().getAllEntities())
			*///?}
			{
				if (!entity.isRemoved() && BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().equals(type)) { count++; }
			}
			return count;
		});
	}

	private static net.minecraft.server.level.ServerLevel server(ServerPlayer player)
	{
		//? if >=1.21.8 {
		return player.level();
		//?} elif <1.21.8 {
		/*return player.serverLevel();
		*///?}
	}

	private static void spawnMob(net.minecraft.server.level.ServerLevel level, String type, Vec3 pos, String tag)
	{
		//? if >=1.21.11 {
		Entity entity = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(type)).create(level, EntitySpawnReason.COMMAND);
		entity.snapTo(pos);
		//?} elif <1.21.1 {
		/*Entity entity = BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation(type)).create(level);
		entity.moveTo(pos);
		*///?} elif =1.21.1 {
		/*Entity entity = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.withDefaultNamespace(type)).create(level);
		entity.moveTo(pos);
		*///?} elif >=1.21.3 && <1.21.5 {
		/*Entity entity = BuiltInRegistries.ENTITY_TYPE.getValue(ResourceLocation.withDefaultNamespace(type)).create(level, EntitySpawnReason.COMMAND);
		entity.moveTo(pos);
		*///?} elif >=1.21.5 && <1.21.11 {
		/*Entity entity = BuiltInRegistries.ENTITY_TYPE.getValue(ResourceLocation.withDefaultNamespace(type)).create(level, EntitySpawnReason.COMMAND);
		entity.snapTo(pos);
		*///?}
		entity.addTag(tag);
		((Mob)entity).setNoAi(true);
		level.addFreshEntity(entity);
	}

	private boolean isHurt(String tag)
	{
		return server((server) ->
		{
			//? if >=1.21.8 {
			for (Entity entity : player(server).level().getAllEntities())
			//?} elif <1.21.8 {
			/*for (Entity entity : player(server).serverLevel().getAllEntities())
			*///?}
			{
				//? if >=26.1 {
				if (entity.entityTags().contains(tag)) { return ((LivingEntity)entity).getHealth() < ((LivingEntity)entity).getMaxHealth(); }
				//?} elif <26.1 {
				/*if (entity.getTags().contains(tag)) { return ((LivingEntity)entity).getHealth() < ((LivingEntity)entity).getMaxHealth(); }
				*///?}
			}
			return true; // killed
		});
	}
}
