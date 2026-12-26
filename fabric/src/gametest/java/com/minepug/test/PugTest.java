package com.minepug.test;

import com.minepug.PugEntity;
import com.minepug.client.PugStyle;
import com.minepug.client.model.PugBannerModel;
import com.minepug.client.render.PugRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Comprueba en el juego de verdad que el carlino sentado nunca queda más alto
 * que de pie, que cada vez que se sienta sortea la altura y las patas, y que su
 * voz suena más floja y más aguda que la del lobo.
 * Se lanza con {@code gradlew :fabric:runClientGameTest}.
 */
public class PugTest implements FabricClientGameTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("minepug-test");
	private static final float TOLERANCE = 0.02F;
	private static final int PUGS = 12;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.checkModelHeights();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.checkRandomPoses(context, world);
			this.checkVoice(context, world);
		}
	}

	private void checkModelHeights() {
		PugBannerModel model = new PugBannerModel(PugBannerModel.createBodyLayer().bakeRoot());
		float[] standing = extent(model, new PugRenderState());
		LOGGER.info("De pie: {} px", standing[1]);
		check(Math.abs(standing[1] - 15.5F) < TOLERANCE, "de pie mide " + standing[1]);
		for (boolean tall : new boolean[] {false, true}) {
			for (int legs = 0; legs < 3; legs++) {
				PugRenderState state = new PugRenderState();
				state.isSitting = true;
				state.sitTall = tall;
				state.sitLegs = legs;
				float[] sitting = extent(model, state);
				LOGGER.info("Sentado, erguido={} patas={}: de {} a {} px", tall, legs, sitting[0], sitting[1]);
				check(sitting[1] <= standing[1] + TOLERANCE, "sentado queda más alto que de pie: " + sitting[1]);
				check(Math.abs(sitting[1] - (tall ? 15.5F : 14.5F)) < TOLERANCE, "altura inesperada: " + sitting[1]);
				check(sitting[0] > -TOLERANCE, "se hunde en el suelo: " + sitting[0]);
			}
		}
	}

	/** Lo más bajo y lo más alto del modelo entero, en píxeles desde el suelo (y=24 en el modelo). */
	private static float[] extent(PugBannerModel model, PugRenderState state) {
		// Con la cola levantada, como la lleva un carlino sano.
		state.tailAngle = 0.55F * (float) Math.PI;
		model.setupAnim(state);
		float[] range = {Float.MAX_VALUE, -Float.MAX_VALUE};
		model.root().visit(new PoseStack(), (pose, path, index, cube) -> {
			for (ModelPart.Polygon polygon : cube.polygons) {
				for (ModelPart.Vertex vertex : polygon.vertices()) {
					Vector3f at = pose.pose().transformPosition(
							new Vector3f(vertex.worldX(), vertex.worldY(), vertex.worldZ()));
					float height = 24.0F - at.y * 16.0F;
					range[0] = Math.min(range[0], height);
					range[1] = Math.max(range[1], height);
				}
			}
		});
		return range;
	}

	private void checkRandomPoses(ClientGameTestContext context, TestSingleplayerContext world) {
		var server = world.getServer();
		server.runCommand("gamerule send_command_feedback false");
		server.runCommand("gamemode spectator @a");
		server.runCommand("time set noon");
		server.runCommand("kill @e[type=!player]");
		int ground = server.computeOnServer(game -> game.getPlayerList().getPlayers().getFirst().blockPosition().getY());
		// El primero, de pie; los demás, sentados. Todos de perfil.
		for (int i = 0; i <= PUGS; i++) {
			server.runCommand("summon minepug:pug " + (i % 5) * 1.0 + " " + ground + " " + (i / 5) * -12.0
					+ " {NoAI:1b,minepug_black:0b,Silent:1b,Rotation:[90f,0f],Owner:[I;1,2,3,4],Sitting:" + (i == 0 ? 0 : 1)
					+ "b,Tags:[\"prueba\"" + (i == 0 ? "" : ",\"sentado\"") + "]}");
		}
		server.runCommand("tp @a 2.0 " + (ground - 1.0) + " 2.9 180 7");
		context.waitTicks(40);
		screenshot(context, "carlinos-perfil");
		server.runCommand("execute as @e[tag=prueba] at @s run tp @s ~ ~ ~ 35 0");
		context.waitTicks(20);
		screenshot(context, "carlinos-frente");

		Map<String, Integer> seen = new TreeMap<>();
		List<String> before = context.computeOnClient(PugTest::poses);
		int changed = 0;
		for (int round = 0; round < 8; round++) {
			before.forEach(pose -> seen.merge(pose, 1, Integer::sum));
			context.waitTicks(5);
			check(before.equals(context.computeOnClient(PugTest::poses)), "la postura cambia sin levantarse");
			server.runCommand("execute as @e[tag=sentado] run data merge entity @s {Sitting:0b}");
			context.waitTicks(5);
			server.runCommand("execute as @e[tag=sentado] run data merge entity @s {Sitting:1b}");
			context.waitTicks(5);
			List<String> after = context.computeOnClient(PugTest::poses);
			for (int i = 0; i < after.size(); i++) {
				changed += after.get(i).equals(before.get(i)) ? 0 : 1;
			}
			before = after;
		}
		LOGGER.info("Posturas sorteadas: {}; han cambiado al volver a sentarse: {}", seen, changed);
		check(seen.size() == 6, "no salen las dos alturas con las tres posiciones de patas: " + seen);
		check(changed > 0, "siempre se sienta igual");

		context.runOnClient(game -> PugStyle.set(PugStyle.CLASSIC));
		context.waitTicks(5);
		screenshot(context, "carlinos-clasico");
		context.runOnClient(game -> PugStyle.set(PugStyle.BANNER));
	}

	private static void screenshot(ClientGameTestContext context, String name) {
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1600, 700));
	}

	private void checkVoice(ClientGameTestContext context, TestSingleplayerContext world) {
		var server = world.getServer();
		server.runCommand("kill @e[type=!player]");
		context.waitTicks(30);
		List<float[]> heard = new CopyOnWriteArrayList<>();
		// El método de esta interfaz cambia de una versión a otra; el sonido va siempre primero.
		SoundEventListener listener = (SoundEventListener) Proxy.newProxyInstance(PugTest.class.getClassLoader(),
				new Class<?>[] {SoundEventListener.class}, (proxy, method, args) -> switch (method.getName()) {
					case "onPlaySound" -> {
						SoundInstance sound = (SoundInstance) args[0];
						String name = sound.getIdentifier().getPath();
						if (name.matches("entity\\.(baby_)?wolf.*\\.(hurt|growl|ambient|whine)")) {
							LOGGER.info("Suena {}: volumen {}, tono {}", name, sound.getVolume(), sound.getPitch());
							heard.add(new float[] {sound.getVolume(), sound.getPitch()});
						}
						yield null;
					}
					case "hashCode" -> System.identityHashCode(proxy);
					case "equals" -> proxy == args[0];
					default -> null;
				});
		context.runOnClient(game -> game.getSoundManager().addListener(listener));
		float[] wolf = this.hear(context, heard, () -> hurt(context, world, "minecraft:wolf"));
		float[] pug = this.hear(context, heard, () -> hurt(context, world, "minepug:pug"));
		float[] alert = this.hear(context, heard, () -> {
			// Un carlino despierto frente a un monstruo: ladrido de alerta.
			server.runCommand("execute at @p run summon minepug:pug ~ ~1 ~-3");
			server.runCommand("execute at @p run summon minecraft:husk ~3 ~1 ~-6 {NoAI:1b,Silent:1b}");
			context.waitTicks(100);
		});
		context.runOnClient(game -> game.getSoundManager().removeListener(listener));
		LOGGER.info("Volumen máximo y tono mínimo: lobo {}, carlino {}, alerta {}", wolf, pug, alert);
		for (float[] voice : List.of(pug, alert)) {
			check(voice[0] < wolf[0], "el carlino suena tan fuerte como un lobo: " + voice[0]);
			check(voice[1] > 1.5F, "el carlino suena poco agudo: " + voice[1]);
		}
		server.runCommand("kill @e[type=!player]");
	}

	private static void hurt(ClientGameTestContext context, TestSingleplayerContext world, String type) {
		world.getServer().runCommand("execute at @p run summon " + type + " ~ ~1 ~-3 {NoAI:1b,Tags:[\"voz\"]}");
		for (int i = 0; i < 4; i++) {
			context.waitTicks(15);
			world.getServer().runCommand("damage @e[tag=voz,limit=1] 1");
		}
		context.waitTicks(10);
		world.getServer().runCommand("kill @e[tag=voz]");
		context.waitTicks(10);
	}

	/** El volumen más alto y el tono más grave de lo que suene mientras tanto. */
	private float[] hear(ClientGameTestContext context, List<float[]> heard, Runnable scene) {
		heard.clear();
		scene.run();
		check(!heard.isEmpty(), "no ha sonado nada");
		float[] range = {0.0F, Float.MAX_VALUE};
		for (float[] sound : heard) {
			range[0] = Math.max(range[0], sound[0]);
			range[1] = Math.min(range[1], sound[1]);
		}
		return range;
	}

	/** Cómo está sentado cada carlino, en el orden de sus identificadores. */
	private static List<String> poses(Minecraft game) {
		List<PugEntity> pugs = new ArrayList<>();
		game.level.entitiesForRendering().forEach(entity -> {
			if (entity instanceof PugEntity pug && pug.isInSittingPose()) {
				pugs.add(pug);
			}
		});
		pugs.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
		check(pugs.stream().noneMatch(PugEntity::isBlack), "un carlino claro se ve negro en el cliente");
		check(pugs.size() == PUGS, "hay " + pugs.size() + " carlinos sentados");
		return pugs.stream().map(pug -> (pug.pugSitsTall() ? "erguido" : "agachado") + "/" + pug.pugSitLegs()).toList();
	}

	private static void check(boolean ok, String problem) {
		if (!ok) {
			throw new AssertionError(problem);
		}
	}
}
