package com.example.paymod;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Registers the client-side //pay command tree. */
public final class PayCommands {
    private static final NumberFormat FORMAT = NumberFormat.getNumberInstance(Locale.US);

    private PayCommands() {
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("//pay")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.01))
                                        .executes(ctx -> pay(ctx,
                                                DoubleArgumentType.getDouble(ctx, "amount"))))
                                .executes(ctx -> pay(ctx, PayConfig.defaultAmount)))
                        .then(Commands.literal("list")
                                .then(Commands.argument("limit", IntegerArgumentType.integer(1))
                                        .executes(ctx -> list(ctx, IntegerArgumentType.getInteger(ctx, "limit"))))
                                .executes(ctx -> list(ctx, 20)))
                        .then(Commands.literal("clear").executes(ctx -> {
                            PayStore.clear();
                            return ok(ctx.getSource(), "Payment registry cleared.");
                        }))
                        .then(Commands.literal("currency")
                                .then(Commands.argument("letters", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String letters = StringArgumentType.getString(ctx, "letters");
                                            PayConfig.currency = letters;
                                            PayConfig.save();
                                            return ok(ctx.getSource(),
                                                    "Currency letters set to '" + letters + "'.");
                                        })))
                        .then(Commands.literal("settings").executes(ctx -> {
                            CommandSourceStack src = ctx.getSource();
                            src.sendSuccess(() -> Component.literal("PayMod settings:")
                                    .withStyle(ChatFormatting.GOLD), false);
                            src.sendSuccess(() -> Component.literal("- currency: '"
                                    + PayConfig.currency + "'"), false);
                            src.sendSuccess(() -> Component.literal("- default amount: "
                                    + FORMAT.format(PayConfig.defaultAmount)), false);
                            src.sendSuccess(() -> Component.literal("- recorded players: "
                                    + PayStore.size()), false);
                            return Command.SUCCESS;
                        }))));
    }

    private static int pay(CommandContext<CommandSourceStack> ctx, double amount) {
        String player = StringArgumentType.getString(ctx, "player");
        PayStore.record(player, amount, PayConfig.currency);
        return ok(ctx.getSource(), player + " paid " + FORMAT.format(amount) + PayConfig.currency
                + " (total: " + FORMAT.format(PayStore.all().get(player).total) + PayConfig.currency + ")");
    }

    private static int list(CommandContext<CommandSourceStack> ctx, int limit) {
        CommandSourceStack src = ctx.getSource();
        Map<String, PayStore.Entry> all = PayStore.all();
        if (all.isEmpty()) {
            src.sendSuccess(() -> Component.literal("No payments recorded yet.")
                    .withStyle(ChatFormatting.YELLOW), false);
            return Command.SUCCESS;
        }
        List<Map.Entry<String, PayStore.Entry>> sorted = new ArrayList<>(all.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue().total, a.getValue().total));
        double grandTotal = 0;
        int shown = Math.min(limit, sorted.size());
        for (int i = 0; i < shown; i++) {
            Map.Entry<String, PayStore.Entry> e = sorted.get(i);
            grandTotal += e.getValue().total;
            final int rank = i + 1;
            final String line = rank + ". " + e.getKey() + " - " + FORMAT.format(e.getValue().total)
                    + PayConfig.currency + " (" + e.getValue().payments
                    + (e.getValue().payments == 1 ? " payment" : " payments")
                    + (e.getValue().lastPaid == null ? "" : ", last: " + e.getValue().lastPaid) + ")";
            src.sendSuccess(() -> Component.literal(line)
                    .withStyle(rank == 1 ? ChatFormatting.GOLD : ChatFormatting.WHITE), false);
        }
        final double total = grandTotal;
        src.sendSuccess(() -> Component.literal("Total shown: " + FORMAT.format(total)
                + PayConfig.currency + " across " + shown
                + (sorted.size() > shown ? " of " + sorted.size() : "") + " players.")
                .withStyle(ChatFormatting.AQUA), false);
        return Command.SUCCESS;
    }

    private static int ok(CommandSourceStack src, String message) {
        src.sendSuccess(() -> Component.literal("[PayMod] " + message)
                .withStyle(ChatFormatting.GREEN), false);
        return Command.SUCCESS;
    }
}
