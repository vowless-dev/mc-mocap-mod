package net.vowless.mocaptacz.test;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.GunDrawEvent;
import com.tacz.guns.api.event.common.GunMeleeEvent;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Plays by itself: records a player using a gun, then checks what the actor does and what players see of it. */
@Mod.EventBusSubscriber(modid = "mocap_tacz", value = Dist.CLIENT)
public class GunTest
{
	private static final String GUN = System.getenv().getOrDefault("TEST_GUN", "tacz:ak47");
	private static final FireMode MODE = FireMode.valueOf(System.getenv().getOrDefault("TEST_MODE", "SEMI"));
	private static final int RECORD = 60, PLAY = 200, PLAY_WITHOUT_DAMAGE = 360, END = 520;
	private static final Map<String, Integer> counts = new ConcurrentHashMap<>();
	private static final Map<String, Float> values = new ConcurrentHashMap<>();
	private static int ticks = 0, total = 0;
	private static boolean opened = false, failed = false, photographed = false;

	@SubscribeEvent public static void onTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END) { return; }
		Minecraft minecraft = Minecraft.getInstance();
		if (++total > 4000) { finish("timeout, screen " + minecraft.screen); }
		if (minecraft.player == null)
		{
			if (!opened && minecraft.screen instanceof TitleScreen && total > 40) { opened = true; createWorld(minecraft); }
			return;
		}

		ticks++;
		Player actor = getActor(minecraft);
		if (actor != null)
		{
			float progress = IGunOperator.fromLivingEntity(actor).getSynAimingProgress();
			String phase = ticks < PLAY_WITHOUT_DAMAGE ? "first" : "second";
			values.merge(phase + " aiming seen", progress, Math::max);
			if (IGunOperator.fromLivingEntity(actor).getSynReloadState().getStateType().isReloading()) { counts.merge(phase + " reloading seen", 1, Integer::sum); }
			if (progress > 0.9f && !photographed)
			{
				photographed = true;
				Screenshot.grab(minecraft.gameDirectory, minecraft.getMainRenderTarget(), (message) -> {});
			}
		}

		if (ticks == 20)
		{
			command("mocap settings recording start_instantly true");
			command("gamerule doMobSpawning false");
			command("kill @e[type=!player]");
			command("tp @s 0.5 -60 0.5 0 0");
			server((player) -> player.setItemInHand(InteractionHand.MAIN_HAND, GunItemBuilder.create().setId(new ResourceLocation(GUN))
					.setFireMode(MODE).setAmmoCount(30).setAmmoInBarrel(true).build()));
		}
		if (ticks == RECORD) { command("mocap recording start"); minecraft.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); }
		if (ticks == RECORD + 24) { Screenshot.grab(minecraft.gameDirectory, minecraft.getMainRenderTarget(), (message) -> {}); }
		if (ticks == RECORD + 60) { minecraft.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); }
		if (ticks == RECORD + 10) { server((player) -> IGunOperator.fromLivingEntity(player).aim(true)); }
		if (ticks > RECORD + 25 && ticks <= RECORD + 50 && ticks % 5 == 0)
		{
			server((player) -> System.out.println("GT: shot " + IGunOperator.fromLivingEntity(player).shoot(player::getXRot, player::getYRot)));
		}
		if (ticks == RECORD + 55) { server((player) -> IGunOperator.fromLivingEntity(player).aim(false)); }
		if (ticks == RECORD + 62) { server((player) -> IGunOperator.fromLivingEntity(player).melee()); }
		if (ticks == RECORD + 85) { server((player) -> IGunOperator.fromLivingEntity(player).reload()); }
		if (ticks == RECORD + 120) { command("mocap recording stop"); }
		if (ticks == RECORD + 124) { command("mocap recording save gun"); }

		if (ticks == PLAY - 10 || ticks == PLAY_WITHOUT_DAMAGE - 10)
		{
			command("tp @s 3.5 -60 2.5 110 5");
			command("clear @s");
			command("kill @e[type=!player]");
			command("summon iron_golem 0.5 -60 8.5 {NoAI:1b}");
		}
		if (ticks == PLAY_WITHOUT_DAMAGE - 5) { command("mocap settings addons tacz bullets_hurt false"); }
		if (ticks == PLAY || ticks == PLAY_WITHOUT_DAMAGE) { command("mocap playback start gun"); }
		if (ticks == PLAY + 140) { server((player) -> values.put("first golem", golemHealth(player))); }
		if (ticks == PLAY_WITHOUT_DAMAGE + 140) { server((player) -> values.put("second golem", golemHealth(player))); }
		if (ticks == END) { check(); }
	}

	private static void check()
	{
		System.out.println("GT: counts " + new java.util.TreeMap<>(counts) + ", values " + new java.util.TreeMap<>(values));
		int shots = counts.getOrDefault("record bullets", 0);
		System.out.println("GT: " + GUN + " " + MODE);
		check(shots >= 1, "player should shoot, bullets " + shots);
		for (String phase : new String[] {"first", "second"})
		{
			check(counts.getOrDefault(phase + " bullets", 0) == shots, phase + ": actor should shoot as often as the player");
			check(counts.getOrDefault(phase + " shoot seen", 0) >= 1, phase + ": players should see the shots");
			check(counts.getOrDefault(phase + " melee seen", 0) == 1, phase + ": players should see the melee attack");
			check(counts.getOrDefault(phase + " reload seen", 0) == 1, phase + ": players should see the reload");
			check(counts.getOrDefault(phase + " reloading seen", 0) > 10, phase + ": actor should be reloading for a while");
			check(counts.getOrDefault(phase + " draw seen", 0) >= 1, phase + ": players should see the gun being drawn");
			check(values.getOrDefault(phase + " aiming seen", 0.0f) > 0.95f, phase + ": players should see it aiming");
		}
		check(values.getOrDefault("first golem", 100.0f) < 100.0f, "bullets should hurt the golem");
		check(values.getOrDefault("second golem", 0.0f) == 100.0f, "bullets shouldn't hurt it if it's disabled");
		finish(failed ? "FAILED" : "test passed");
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { failed = true; System.out.println("GT: FAILED " + message); }
	}

	private static void finish(String message)
	{
		System.out.println("GT: " + message);
		System.out.flush();
		Runtime.getRuntime().halt(0);
	}

	private static float golemHealth(ServerPlayer player)
	{
		return player.serverLevel().getEntitiesOfClass(IronGolem.class, player.getBoundingBox().inflate(30.0)).stream().map(LivingEntity::getHealth).findFirst().orElse(-1.0f);
	}

	@SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void onJoin(EntityJoinLevelEvent event)
	{
		if (event.getLevel().isClientSide() || !(event.getEntity() instanceof EntityKineticBullet bullet) || bullet.getOwner() == null) { return; }
		if (System.getenv("TEST_LOG") != null) System.out.println("GT: bullet of " + bullet.getOwner() + " at " + bullet.position() + " flies " + bullet.getDeltaMovement() + ", golem " + ((net.minecraft.server.level.ServerLevel)event.getLevel()).getEntitiesOfClass(IronGolem.class, bullet.getBoundingBox().inflate(30.0)));
		boolean isActor = !bullet.getOwner().getClass().equals(ServerPlayer.class);
		counts.merge((isActor ? (ticks < PLAY_WITHOUT_DAMAGE ? "first" : "second") : "record") + " bullets", 1, Integer::sum);
	}

	@SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void onHurt(EntityHurtByGunEvent.Pre event)
	{
		System.out.println("GT: bullet hits " + event.getHurtEntity() + " with " + event.getBaseAmount() + ", canceled " + event.isCanceled());
	}

	@SubscribeEvent public static void onShoot(GunShootEvent event) { seen("shoot", event.getShooter(), event.getLogicalSide()); }
	@SubscribeEvent public static void onReload(GunReloadEvent event) { seen("reload", event.getEntity(), event.getLogicalSide()); }
	@SubscribeEvent public static void onMelee(GunMeleeEvent event) { seen("melee", event.getShooter(), event.getLogicalSide()); }
	@SubscribeEvent public static void onDraw(GunDrawEvent event) { seen("draw", event.getEntity(), event.getLogicalSide()); }

	private static void seen(String name, LivingEntity entity, LogicalSide side)
	{
		if (side != LogicalSide.CLIENT || entity == Minecraft.getInstance().player) { return; }
		counts.merge((ticks < PLAY_WITHOUT_DAMAGE ? "first " : "second ") + name + " seen", 1, Integer::sum);
	}

	private static Player getActor(Minecraft minecraft)
	{
		return minecraft.level.players().stream().filter((player) -> player != minecraft.player).findFirst().orElse(null);
	}

	private static void command(String command)
	{
		Minecraft.getInstance().player.connection.sendCommand(command);
	}

	private static void server(Consumer<ServerPlayer> action)
	{
		var server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
	}

	private static void createWorld(Minecraft minecraft)
	{
		var settings = new LevelSettings("guntest", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
		minecraft.createWorldOpenFlows().createFreshLevel("guntest" + System.currentTimeMillis() % 100000, settings, new WorldOptions(0, false, false),
				(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
	}
}
