package cn.erindax.projectgmb.command;

import cn.erindax.projectgmb.view.PlayerViews;
import cn.erindax.projectgmb.view.ViewMode;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ViewCommands {

	private static final String ARG_TARGETS = "targets";

	private ViewCommands() {
	}

	public static LiteralArgumentBuilder<CommandSourceStack> view() {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("view");
		for (ViewMode mode : ViewMode.values()) {
			root.then(Commands.literal(mode.id())
				.then(Commands.argument(ARG_TARGETS, EntityArgument.players())
					.executes(ctx -> set(ctx.getSource(), EntityArgument.getPlayers(ctx, ARG_TARGETS), mode, false))
					.then(Commands.literal("lock")
						.executes(ctx -> set(ctx.getSource(), EntityArgument.getPlayers(ctx, ARG_TARGETS), mode, true)))));
		}
		root.then(Commands.literal("unlock")
			.then(Commands.argument(ARG_TARGETS, EntityArgument.players())
				.executes(ctx -> unlock(ctx.getSource(), EntityArgument.getPlayers(ctx, ARG_TARGETS)))));
		return root;
	}

	private static int set(CommandSourceStack source, Collection<ServerPlayer> targets, ViewMode mode, boolean lock) {
		List<ServerPlayer> missing = new ArrayList<>();
		int done = 0;
		for (ServerPlayer player : targets) {
			if (!PlayerViews.canControl(player)) {
				missing.add(player);
				continue;
			}
			PlayerViews.set(player, mode, lock);
			done++;
		}
		int count = done;
		if (count > 0) {
			String key = lock ? "commands.projectgm_b.view.set_locked" : "commands.projectgm_b.view.set";
			source.sendSuccess(() -> Component.translatable(key, count, mode.label()), true);
		}
		reportMissing(source, missing);
		return count;
	}

	private static int unlock(CommandSourceStack source, Collection<ServerPlayer> targets) {
		List<ServerPlayer> missing = new ArrayList<>();
		int done = 0;
		for (ServerPlayer player : targets) {
			if (!PlayerViews.canControl(player)) {
				missing.add(player);
				continue;
			}
			PlayerViews.unlock(player);
			done++;
		}
		int count = done;
		if (count > 0) {
			source.sendSuccess(() -> Component.translatable("commands.projectgm_b.view.unlocked", count), true);
		}
		reportMissing(source, missing);
		return count;
	}

	private static void reportMissing(CommandSourceStack source, List<ServerPlayer> missing) {
		if (missing.isEmpty()) {
			return;
		}
		MutableComponent list = Component.empty();
		for (int i = 0; i < missing.size(); i++) {
			if (i > 0) {
				list.append(Component.translatable("commands.projectgm_b.view.failure.separator"));
			}
			list.append(Component.translatable("commands.projectgm_b.view.failure.entry", missing.get(i).getDisplayName(),
				Component.translatable("commands.projectgm_b.view.failure.no_mod")));
		}
		source.sendFailure(Component.translatable("commands.projectgm_b.view.failed", list));
	}
}
