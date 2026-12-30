package net.vowless.mocapcreate.test;

//? if >=1.21.11 {
import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import com.zurrtum.create.content.contraptions.actors.seat.SeatBlock;
import com.zurrtum.create.content.contraptions.actors.seat.SeatEntity;
import com.zurrtum.create.content.kinetics.base.IRotate;
import com.zurrtum.create.content.kinetics.motor.CreativeMotorBlockEntity;
//?} elif <1.21.11 {
/*import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
//? if <1.21.11 {
/*import net.minecraft.world.item.DyeColor;
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.11 {
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
//?} elif <1.21.11 {
/*import net.vowless.mocapcreate.test.harness.ClientGameTestContext;
import net.vowless.mocapcreate.test.harness.FabricClientGameTest;
import net.vowless.mocapcreate.test.harness.TestSingleplayerContext;
*///?}

import java.util.ArrayList;
import java.util.List;

/** A platform is moved by a mechanical piston, the player stands on it in one recording and sits on it in the other one. */
public class CreateTest implements FabricClientGameTest
{
	private static final int LENGTH = 8;
	private static final int SPEED = 32;
	private static final int FORWARD = -SPEED, BACK = SPEED; // for a piston that faces east
	private BlockPos piston, motor, seat;

	@Override public void runTest(ClientGameTestContext ctx)
	{
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			ctx.waitTicks(80);
			command(ctx, world, "mocap settings recording start_instantly true");
			//? if >=1.21.11 {
			world.getServer().runOnServer((server) -> build(player(server).level(), player(server).blockPosition().offset(0, 4, 0)));
			//?} elif <1.21.11 {
			/*world.getServer().runOnServer((server) -> build(player(server).serverLevel(), player(server).blockPosition().offset(0, 4, 0)));
			*///?}
			ctx.waitTicks(20);

			testStanding(ctx, world);
			testSitting(ctx, world);
		}
		System.out.println("CR: test passed");
	}

	private void testStanding(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		world.getServer().runOnServer((server) -> player(server).teleportTo(piston.getX() + 3.7, piston.getY() + 2.0, piston.getZ() + 1.3));
		ctx.waitTicks(20);
		command(ctx, world, "mocap recording start");
		int recordingStart = time(world), rideEnd = 0;
		ctx.waitTicks(5);
		setSpeed(world, FORWARD);
		Vec3 local = null;
		int ticks = 0;
		for (int i = 0; i < 180; i++)
		{
			ctx.waitTick();
			Vec3 pos = world.getServer().computeOnServer((server) -> local(server, player(server).position()));
			if (pos == null) { if (local != null) { break; } continue; }
			ticks++;
			rideEnd = time(world) - recordingStart;
			if (ticks == 40) { local = pos; }
		}
		ctx.waitTicks(5);
		System.out.println("CR: stood on it for " + ticks + " ticks at " + local);
		check(local != null, "platform should move");
		Vec3 end = world.getServer().computeOnServer((server) -> player(server).position());
		check(end.x > piston.getX() + 3.7 + LENGTH / 2.0, "player should be moved by the platform, is at " + end);
		command(ctx, world, "mocap recording stop");
		command(ctx, world, "mocap recording save standing");

		for (int delay : new int[] {5, 25}) // it can also start later than in the recording
		{
			moveBack(ctx, world);
			// a later start also tests the setting for players, who get the start of the platform a bit later
			boolean sync = delay == 25; // also tests sync_with_contraption off with the other one
			int startDelay = sync ? 2 : 0;
			command(ctx, world, "mocap settings addons create sync_with_contraption " + sync);
			Vec3[] lastPlatform = {null};
			int startTick = -1;
			command(ctx, world, "mocap playback start standing");
			int playbackStart = time(world);
			ctx.waitTicks(delay);
			setSpeed(world, FORWARD);
			double max = 0.0, client = 0.0;
			int samples = 0;
			StringBuilder trace = new StringBuilder();
			for (int i = 0; i < 250; i++)
			{
				ctx.waitTick();
				Vec3 expected = local;
				boolean playing = world.getServer().computeOnServer((server) -> actor(server) != null);
				if (!playing) { break; }
				Double distance = world.getServer().computeOnServer((server) ->
				{
					Vec3 pos = actor(server) != null ? local(server, actor(server).position()) : null;
					return pos != null ? pos.distanceTo(expected) : null;
				});
				if (distance == null) { continue; }
				int tick = time(world) - playbackStart;
				Vec3 platform = world.getServer().computeOnServer((server) -> contraption(server.overworld()) != null ? contraption(server.overworld()).position() : null);
				if (startTick < 0 && platform != null && lastPlatform[0] != null && platform.distanceTo(lastPlatform[0]) > 0.0001) { startTick = tick; }
				lastPlatform[0] = platform;
				trace.append(String.format("%d:%.2f ", tick, distance));
				boolean waiting = startDelay > 0 && startTick >= 0 && tick <= startTick + startDelay; // the actor waits for the platform on purpose
				if (waiting) { trace.append("(waits) "); }
				if (tick > rideEnd - 10) { continue; } // in the recording it already stopped
				samples++;
				if (samples < 3) { continue; }
				if (!waiting) { max = Math.max(max, distance); }
				double seen = ctx.computeOnClient((minecraft) ->
				{
					AbstractContraptionEntity contraption = contraption(minecraft.level);
					if (contraption == null) { return 0.0; }
					return minecraft.level.players().stream().filter((p) -> p != minecraft.player).findFirst()
							.map((p) -> contraption.toLocalVector(p.position(), 1.0f).distanceTo(expected)).orElse(0.0);
				});
				if (seen > 0.3)
				{
					String clientSide = ctx.computeOnClient((minecraft) -> { var c = contraption(minecraft.level); var p = minecraft.level.players().stream().filter((q) -> q != minecraft.player).findFirst().orElse(null); return (c != null ? String.format("%.3f", c.getX()) : "-") + "/" + (p != null ? String.format("%.3f", p.getX()) : "-"); });
					String serverSide = world.getServer().computeOnServer((server) -> String.format("%.3f/%.3f", contraption(server.overworld()).getX(), actor(server) != null ? actor(server).getX() : 0.0));
					trace.append(String.format("(players %.2f, platform/actor server %s client %s) ", seen, serverSide, clientSide));
				}
				client = Math.max(client, seen);
				if (samples == 40) { ctx.takeScreenshot("standing"); }
			}
			System.out.println("CR: ride ended at " + rideEnd + ", distance at each tick " + trace);
			System.out.println("CR: started after " + delay + " ticks, actor on it for " + samples + " ticks, away from its place " + max + ", for players " + client);
			check(samples > 30, "actor should be on the platform");
			check(max < 0.3, "actor should stay at its place, was " + max + " away");
			check(client < 0.6, "players should see it there too, was " + client + " away");
			command(ctx, world, "mocap settings addons create sync_with_contraption true");
			command(ctx, world, "mocap playback stop_all");
		}
	}

	private void testSitting(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		moveBack(ctx, world);
		world.getServer().runOnServer((server) -> player(server).teleportTo(seat.getX() + 0.5, seat.getY() + 1.0, seat.getZ() + 0.5));
		ctx.waitTicks(10);
		command(ctx, world, "mocap recording start");
		ctx.waitTicks(5);
		//? if >=1.21.11 {
		world.getServer().runOnServer((server) -> SeatBlock.sitDown(player(server).level(), seat, player(server)));
		//?} elif <1.21.11 {
		/*world.getServer().runOnServer((server) -> SeatBlock.sitDown(player(server).serverLevel(), seat, player(server)));
		*///?}
		ctx.waitTicks(10);
		setSpeed(world, FORWARD);
		List<String> recorded = new ArrayList<>();
		for (int i = 0; i < 180; i++) { ctx.waitTick(); add(recorded, world.getServer().computeOnServer((server) -> vehicle(player(server)))); }
		world.getServer().runOnServer((server) -> player(server).stopRiding());
		ctx.waitTicks(5);
		add(recorded, world.getServer().computeOnServer((server) -> vehicle(player(server))));
		command(ctx, world, "mocap recording stop");
		command(ctx, world, "mocap recording save sitting");
		System.out.println("CR: player sat on " + recorded);
		check(recorded.contains("contraption"), "player should sit on the moving platform");

		for (int delay : new int[] {0, 10}) { playSitting(ctx, world, recorded, delay); }
	}

	private void playSitting(ClientGameTestContext ctx, TestSingleplayerContext world, List<String> recorded, int delay)
	{
		moveBack(ctx, world);
		world.getServer().runOnServer((server) -> player(server).teleportTo(piston.getX() + 0.5, piston.getY() + 1.0, piston.getZ() + 5.5));
		command(ctx, world, "mocap playback start sitting");
		int start = time(world);
		List<String> played = new ArrayList<>();
		boolean seen = false, moving = false;
		for (int i = 0; i < 250; i++)
		{
			ctx.waitTick();
			if (!moving && time(world) - start >= 15 + delay) { setSpeed(world, FORWARD); moving = true; }
			String vehicle = world.getServer().computeOnServer((server) -> actor(server) != null ? vehicle(actor(server)) : null);
			if (vehicle == null) { break; }
			if (!played.isEmpty() || !vehicle.equals("null")) { add(played, vehicle); }
			seen |= ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().anyMatch((p) -> p != minecraft.player && p.getVehicle() instanceof AbstractContraptionEntity));
			if (i == 60) { ctx.takeScreenshot("sitting"); }
		}
		System.out.println("CR: actor sat on " + played + ", seen by players " + seen);
		check(played.equals(recorded), "actor should sit in the same way as the player, " + played + " instead of " + recorded);
		check(seen, "players should see it sitting");
		command(ctx, world, "mocap playback stop_all");
	}

	private void build(ServerLevel level, BlockPos pos)
	{
		piston = pos;
		seat = pos.offset(3, 1, 0);
		for (int x = 2; x <= 4; x++)
		{
			for (int z = -1; z <= 1; z++)
			{
				level.setBlockAndUpdate(pos.offset(x, 0, z), Blocks.SLIME_BLOCK.defaultBlockState());
				level.setBlockAndUpdate(pos.offset(x, 1, z), Blocks.OAK_PLANKS.defaultBlockState());
			}
		}
		level.setBlockAndUpdate(pos.offset(1, 0, 0), Blocks.SLIME_BLOCK.defaultBlockState());
		//? if >=1.21.11 {
		level.setBlockAndUpdate(seat, AllBlocks.RED_SEAT.defaultBlockState());
		for (int i = 1; i <= LENGTH; i++) { level.setBlockAndUpdate(pos.offset(-i, 0, 0), AllBlocks.PISTON_EXTENSION_POLE.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST)); }
		//?} elif <1.21.11 {
		/*level.setBlockAndUpdate(seat, AllBlocks.SEATS.get(DyeColor.RED).getDefaultState());
		for (int i = 1; i <= LENGTH; i++) { level.setBlockAndUpdate(pos.offset(-i, 0, 0), AllBlocks.PISTON_EXTENSION_POLE.getDefaultState().setValue(BlockStateProperties.FACING, Direction.EAST)); }
		*///?}

		//? if >=1.21.11 {
		BlockState state = AllBlocks.STICKY_MECHANICAL_PISTON.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST);
		//?} elif <1.21.11 {
		/*BlockState state = AllBlocks.STICKY_MECHANICAL_PISTON.getDefaultState().setValue(BlockStateProperties.FACING, Direction.EAST);
		*///?}
		level.setBlockAndUpdate(pos, state);
		Direction direction = Direction.get(Direction.AxisDirection.NEGATIVE, ((IRotate)state.getBlock()).getRotationAxis(state));
		motor = pos.relative(direction);
		//? if >=1.21.11 {
		level.setBlockAndUpdate(motor, AllBlocks.CREATIVE_MOTOR.defaultBlockState().setValue(BlockStateProperties.FACING, direction.getOpposite()));
		//?} elif <1.21.11 {
		/*level.setBlockAndUpdate(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(BlockStateProperties.FACING, direction.getOpposite()));
		*///?}
		((CreativeMotorBlockEntity)level.getBlockEntity(motor)).generatedSpeed.setValue(SPEED);
	}

	private void setSpeed(TestSingleplayerContext world, int speed)
	{
		//? if >=1.21.11 {
		world.getServer().runOnServer((server) -> ((CreativeMotorBlockEntity)player(server).level().getBlockEntity(motor)).generatedSpeed.setValue(speed));
		//?} elif <1.21.11 {
		/*world.getServer().runOnServer((server) -> ((CreativeMotorBlockEntity)player(server).serverLevel().getBlockEntity(motor)).generatedSpeed.setValue(speed));
		*///?}
	}

	private void moveBack(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		setSpeed(world, BACK);
		ctx.waitTicks(20);
		//? if >=1.21.11 {
		for (int i = 0; i < 300 && world.getServer().computeOnServer((server) -> contraption(player(server).level()) != null); i++) { ctx.waitTick(); }
		//?} elif <1.21.11 {
		/*for (int i = 0; i < 300 && world.getServer().computeOnServer((server) -> contraption(player(server).serverLevel()) != null); i++) { ctx.waitTick(); }
		*///?}
		ctx.waitTicks(5);
		//? if >=1.21.11 {
		check(world.getServer().computeOnServer((server) -> player(server).level().getBlockState(seat).getBlock() instanceof SeatBlock), "platform should be back at its start");
		//?} elif <1.21.11 {
		/*check(world.getServer().computeOnServer((server) -> player(server).serverLevel().getBlockState(seat).getBlock() instanceof SeatBlock), "platform should be back at its start");
		*///?}
	}

	private static void add(List<String> list, String value)
	{
		if (list.isEmpty() || !list.get(list.size() - 1).equals(value)) { list.add(value); }
	}

	private static String vehicle(Entity entity)
	{
		return entity.getVehicle() instanceof SeatEntity ? "seat" : entity.getVehicle() instanceof AbstractContraptionEntity ? "contraption" : String.valueOf(entity.getVehicle());
	}

	private AbstractContraptionEntity contraption(Level level)
	{
		return level.getEntitiesOfClass(AbstractContraptionEntity.class, new AABB(piston).inflate(30.0)).stream().filter(Entity::isAlive).findFirst().orElse(null);
	}

	private Vec3 local(MinecraftServer server, Vec3 pos)
	{
		//? if >=1.21.11 {
		AbstractContraptionEntity contraption = contraption(player(server).level());
		//?} elif <1.21.11 {
		/*AbstractContraptionEntity contraption = contraption(player(server).serverLevel());
		*///?}
		return contraption != null ? contraption.toLocalVector(pos, 1.0f) : null;
	}

	private static int time(TestSingleplayerContext world)
	{
		return world.getServer().computeOnServer(MinecraftServer::getTickCount);
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		//? if >=1.21.11 {
		return player(server).level().players().stream().filter((p) -> p != player(server)).findFirst().orElse(null);
		//?} elif <1.21.11 {
		/*return player(server).serverLevel().players().stream().filter((p) -> p != player(server)).findFirst().orElse(null);
		*///?}
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("CR FAILED: " + message); }
	}
}
