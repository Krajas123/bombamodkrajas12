package pl.twojnick.bombamod;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class BombaModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("[BombaMod] zaladowany");

        ClientTickEvents.END_CLIENT_TICK.register(FakeBomb::tick);
        ClientTickEvents.END_CLIENT_TICK.register(SnowEffect::tick);

        // komunikat po wejsciu do swiata - widac, ze mod dziala
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
            client.execute(() -> {
                if (client.inGameHud != null) {
                    client.inGameHud.getChatHud().addMessage(
                        Text.literal("[BombaMod] załadowany • /bomba • /odbomb • /snieg")
                            .formatted(Formatting.GREEN));
                }
            }));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("bomba")
                .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                    .executes(ctx -> {
                        String nick = StringArgumentType.getString(ctx, "nick");
                        MinecraftClient mc = MinecraftClient.getInstance();
                        mc.send(() -> mc.setScreen(new BombaScreen(nick)));
                        return 1;
                    })));

            dispatcher.register(ClientCommandManager.literal("snieg")
                .executes(ctx -> {
                    SnowEffect.enabled = !SnowEffect.enabled;
                    ctx.getSource().sendFeedback(Text.literal(
                        "Śnieg: " + (SnowEffect.enabled ? "włączony" : "wyłączony"))
                        .formatted(Formatting.AQUA));
                    return 1;
                }));

            dispatcher.register(ClientCommandManager.literal("odbomb")
                .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                    .executes(ctx -> {
                        String nick = StringArgumentType.getString(ctx, "nick");
                        FakeBomb.restore(nick);
                        ctx.getSource().sendFeedback(
                            Text.literal(nick + " joined the game").formatted(Formatting.YELLOW));
                        return 1;
                    })));
        });
    }
}
