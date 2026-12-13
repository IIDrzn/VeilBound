package dev.maxmod;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

final class MagicCommands {
    private MagicCommands() {}

    static void register(RegisterCommandsEvent event) {
        var root = Commands.literal("veil")
                .then(Commands.literal("allowlink")
                        .then(Commands.argument("player", EntityArgument.player()).executes(context -> {
                            var receiver = context.getSource().getPlayerOrException();
                            var caster = EntityArgument.getPlayer(context, "player");
                            if (receiver == caster || receiver.getTeam() == null || !receiver.isAlliedTo(caster)) {
                                context.getSource().sendFailure(Component.translatable("message.maxmod.expansion.link_team"));
                                return 0;
                            }
                            boolean enabled = ExpansionMagic.toggleLink(receiver, caster);
                            context.getSource().sendSuccess(() -> Component.translatable(enabled
                                    ? "message.maxmod.expansion.link_on" : "message.maxmod.expansion.link_off",
                                    caster.getDisplayName()), false);
                            return Command.SINGLE_SUCCESS;
                        })))
                .then(Commands.literal("unlockall")
                        .requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                        .executes(context -> unlock(context.getSource(), context.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> unlock(context.getSource(), EntityArgument.getPlayer(context, "player")))))
                .then(Commands.literal("resetcooldowns")
                        .requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                        .executes(context -> reset(context.getSource(), context.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> reset(context.getSource(), EntityArgument.getPlayer(context, "player")))))
                .then(Commands.literal("nocooldowns")
                        .requires(source -> source.getEntity() instanceof ServerPlayer player && player.isCreative())
                        .executes(context -> {
                            var player = context.getSource().getPlayerOrException();
                            boolean enabled = Spellbook.toggleNoCooldowns(player);
                            context.getSource().sendSuccess(() -> Component.translatable(enabled
                                    ? "message.maxmod.nocooldowns.on" : "message.maxmod.nocooldowns.off"), false);
                            return Command.SINGLE_SUCCESS;
                        }));
        if (PlayerClass.ENABLED) {
            root
                .then(Commands.literal("addclasslevel")
                        .requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                        .then(Commands.argument("levels", IntegerArgumentType.integer(1, PlayerClass.MAX_LEVEL))
                                .executes(context -> addClassLevel(context.getSource(), context.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(context, "levels")))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> addClassLevel(context.getSource(), EntityArgument.getPlayer(context, "player"),
                                                IntegerArgumentType.getInteger(context, "levels"))))))
                .then(Commands.literal("removeclass")
                        .requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                        .executes(context -> removeClass(context.getSource(), context.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> removeClass(context.getSource(), EntityArgument.getPlayer(context, "player")))));
        }
        var curse = Commands.literal("curse").requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        var add = Commands.literal("add");
        for (PlayerCurse kind : PlayerCurse.values()) {
            add.then(Commands.literal(kind.name().toLowerCase(java.util.Locale.ROOT))
                    .executes(context -> applyCurse(context.getSource(), context.getSource().getPlayerOrException(), kind))
                    .then(Commands.argument("player", EntityArgument.player())
                            .executes(context -> applyCurse(context.getSource(), EntityArgument.getPlayer(context, "player"), kind))));
        }
        root.then(curse.then(add).then(Commands.literal("remove")
                .executes(context -> removeCurse(context.getSource(), context.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> removeCurse(context.getSource(), EntityArgument.getPlayer(context, "player"))))));
        var mastery = Commands.literal("mastery").requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        for (boolean relative : new boolean[]{false, true}) {
            var amount = Commands.argument("amount", IntegerArgumentType.integer(relative ? -4 : 1, relative ? 4 : 5))
                    .executes(context -> mastery(context, context.getSource().getPlayerOrException(), relative))
                    .then(Commands.argument("player", EntityArgument.player())
                            .executes(context -> mastery(context, EntityArgument.getPlayer(context, "player"), relative)));
            mastery.then(Commands.literal(relative ? "add" : "set").then(Commands.argument("technique", StringArgumentType.word())
                    .suggests((context, suggestions) -> net.minecraft.commands.SharedSuggestionProvider.suggest(
                            java.util.Arrays.stream(Spell.values()).filter(spell -> !spell.retired()).map(spell -> spell.id), suggestions))
                    .then(amount)));
        }
        mastery.then(Commands.literal("presetup")
                .executes(context -> presetMastery(context.getSource(), context.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> presetMastery(context.getSource(), EntityArgument.getPlayer(context, "player")))));
        root.then(mastery);
        var bankai = Commands.literal("bankai").requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        for (var kind : BankaiRelics.Kind.values()) {
            bankai.then(Commands.literal(kind.id).then(Commands.argument("rank", IntegerArgumentType.integer(1, 5)).executes(context -> {
                var player = context.getSource().getPlayerOrException();
                int rank = IntegerArgumentType.getInteger(context, "rank");
                BankaiRelics.setMastery(player, kind, rank);
                context.getSource().sendSuccess(() -> Component.literal(kind.label + " mastery set to M" + rank), true);
                return Command.SINGLE_SUCCESS;
            })));
        }
        root.then(bankai);
        var combat = Commands.literal("combat").requires(source -> source.getEntity() instanceof ServerPlayer player
                && player.isCreative() && Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        var test = Commands.literal("test");
        for (var kind : CombatTest.Kind.values()) {
            test.then(Commands.literal(kind.id)
                    .executes(context -> CombatTest.start(context.getSource().getPlayerOrException(), kind, 0) ? 1 : 0)
                    .then(Commands.argument("strength", IntegerArgumentType.integer(1, 300)).executes(context ->
                            CombatTest.start(context.getSource().getPlayerOrException(), kind,
                                    IntegerArgumentType.getInteger(context, "strength")) ? 1 : 0)));
        }
        root.then(combat.then(test).then(Commands.literal("stop").executes(context -> {
            CombatTest.stop(context.getSource().getPlayerOrException());
            return Command.SINGLE_SUCCESS;
        })));
        root.then(Commands.literal("domainrescue").requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                .then(Commands.argument("player", EntityArgument.player()).executes(context -> {
                    var player = EntityArgument.getPlayer(context, "player");
                    if (!ClosedDomains.rescue(player)) {
                        context.getSource().sendFailure(Component.literal("That player is not in an active or forming domain."));
                        return 0;
                    }
                    context.getSource().sendSuccess(() -> Component.literal("Released domain affecting ")
                            .append(player.getDisplayName()), true);
                    return Command.SINGLE_SUCCESS;
                })));
        root.then(Commands.literal("resetprogression").requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                .then(Commands.literal("confirm")
                        .executes(context -> resetProgression(context.getSource(), context.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> resetProgression(context.getSource(), EntityArgument.getPlayer(context, "player"))))));
        var preview = Commands.literal("dangai").requires(source -> source.getEntity() instanceof ServerPlayer player
                && player.isCreative() && Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        for (var mode : DangaiPreview.Mode.values()) {
            preview.then(Commands.literal(mode.name().toLowerCase(java.util.Locale.ROOT))
                    .executes(context -> DangaiPreview.start(context.getSource().getPlayerOrException(), mode, 1) ? 1 : 0)
                    .then(Commands.argument("mastery", IntegerArgumentType.integer(1, 5)).executes(context ->
                            DangaiPreview.start(context.getSource().getPlayerOrException(), mode,
                                    IntegerArgumentType.getInteger(context, "mastery")) ? 1 : 0)));
        }
        root.then(Commands.literal("preview").then(preview));
        var kagune = Commands.literal("kagune");
        String[] names = {"auto", "rinkaku", "awakened", "partial_centipede", "centipede", "", "black_reaper", "one_eyed_king", "post_dragon"};
        for (int i = 0; i < names.length; i++) {
            final int stage = i;
            if (names[i].isEmpty()) continue;
            kagune.then(Commands.literal(names[i]).executes(context -> {
                var player = context.getSource().getPlayerOrException();
                if (!BloodMagic.selectAnatomy(player, stage)) {
                    context.getSource().sendFailure(Component.literal("Retract your current form and unlock the required Kagune mastery first."));
                    return 0;
                }
                context.getSource().sendSuccess(() -> Component.literal("Kagune selection: " + BloodMagic.anatomyName(stage)
                        + ". Applies to the next normal cast; alternate casts retain their special form."), false);
                return Command.SINGLE_SUCCESS;
            }));
        }
        kagune.then(Commands.literal("progress").executes(context -> {
            var player = context.getSource().getPlayerOrException();
            context.getSource().sendSuccess(() -> Component.literal("Advanced Kagune control: " + BloodMagic.advancedControl(player)
                    + "/40. Black Reaper: Centipede M5; One-Eyed King: 15 control; Post-Dragon: 40 control."), false);
            return Command.SINGLE_SUCCESS;
        }));
        root.then(kagune);
        root.then(DimensionalGates.commands());
        root.then(StarterQuest.commands());
        root.then(restrictionCommands("heavenlyrestriction"));
        root.then(OriginPath.commands());
        root.then(DragonWishes.commands());
        root.then(Commands.literal("spatial").executes(ctx->SpatialMagic.report(ctx.getSource().getPlayerOrException()))
                .then(Commands.literal("anchors").executes(ctx->SpatialMagic.report(ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("select").then(Commands.argument("slot",IntegerArgumentType.integer(1,SpatialMagic.ANCHOR_COUNT))
                    .executes(ctx->SpatialMagic.select(ctx.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(ctx,"slot")-1)?1:0))));
        root.then(weatherCommands("weather",false));
        event.getDispatcher().register(root);
        event.getDispatcher().register(restrictionCommands("heavenlyrestriction"));
        event.getDispatcher().register(weatherCommands("weathers",true));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> restrictionCommands(String name){
        var root=Commands.literal(name).requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions()));
        for(boolean give:new boolean[]{true,false})root.then(Commands.literal(give?"give":"remove")
                .then(Commands.argument("player",EntityArgument.player()).executes(ctx->{
                    ServerPlayer p=EntityArgument.getPlayer(ctx,"player");
                    boolean ok=give?BindingVow.grantRestriction(p):BindingVow.revokeRestriction(p);
                    if(!ok){ctx.getSource().sendFailure(Component.literal(give?"Cannot grant: target has an existing vow or is in an incompatible state.":"Cannot remove: target has no Heavenly Restriction or is in an incompatible state."));return 0;}
                    ctx.getSource().sendSuccess(()->Component.literal("Heavenly Restriction "+(give?"granted to ":"removed from ")+p.getGameProfile().name()),true);return 1;
                })));
        root.then(Commands.literal("status").then(Commands.argument("player",EntityArgument.player()).executes(ctx->{
            var p=EntityArgument.getPlayer(ctx,"player");ctx.getSource().sendSuccess(()->Component.literal(p.getGameProfile().name()+": "+(HeavenlyRestriction.active(p)?"Heavenly Restriction active":"Heavenly Restriction inactive")),false);return 1;
        })));
        return root;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> weatherCommands(String commandName,boolean direct){
        var weather=Commands.literal(commandName)
            .executes(ctx->{var p=ctx.getSource().getPlayerOrException();ctx.getSource().sendSuccess(()->Component.literal(SupernaturalWeather.report(p)),false);return 1;})
            .then(Commands.literal("forecast").executes(ctx->{var p=ctx.getSource().getPlayerOrException();ctx.getSource().sendSuccess(()->Component.literal(SupernaturalWeather.forecast(p)),false);return 1;}));
        weather.then(Commands.literal("survey").executes(ctx->{var p=ctx.getSource().getPlayerOrException();for(String line:SupernaturalWeather.survey(p))ctx.getSource().sendSuccess(()->Component.literal(line),false);return 1;}));
        weather.then(Commands.literal("research").executes(ctx->{var p=ctx.getSource().getPlayerOrException();ctx.getSource().sendSuccess(()->Component.literal(WeatherResearch.interact(p,false)),false);return 1;}));
        weather.then(Commands.literal("observe").executes(ctx->{var p=ctx.getSource().getPlayerOrException();String result=WeatherResearch.interact(p,true);ctx.getSource().sendSuccess(()->Component.literal(result),false);return 1;}));
        var visuals=Commands.literal("visuals");
        for(int mode=0;mode<3;mode++){
            final int value=mode;String name=new String[]{"off","reduced","full"}[mode];
            visuals.then(Commands.literal(name).executes(ctx->{var p=ctx.getSource().getPlayerOrException();SupernaturalWeather.visualMode(p,value);ctx.getSource().sendSuccess(()->Component.literal("Weather visuals: "+name),false);return 1;}));
        }
        weather.then(visuals);
        var weatherPreview=Commands.literal("preview").requires(source->Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        for(var kind:WeatherCycle.Kind.values())weatherPreview.then(Commands.literal(kind.id()).executes(ctx->{
            var p=ctx.getSource().getPlayerOrException();
            if(!SupernaturalWeather.enabled(p.level())||!kind.supports(SupernaturalWeather.dimension(p.level()))){ctx.getSource().sendFailure(Component.literal("Enable supernatural weather and use a supported dimension."));return 0;}
            SupernaturalWeather.preview(p,kind);ctx.getSource().sendSuccess(()->Component.literal("Local cosmetic preview: "+kind.label),false);return 1;
        }));
        weather.then(weatherPreview).then(Commands.literal("clearpreview").requires(source->Commands.LEVEL_GAMEMASTERS.check(source.permissions())).executes(ctx->{SupernaturalWeather.clear(ctx.getSource().getPlayerOrException());return 1;}));
        var enableWeather=Commands.literal("enabled").requires(source->Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        for(boolean enabled:new boolean[]{true,false})enableWeather.then(Commands.literal(Boolean.toString(enabled)).executes(ctx->{SupernaturalWeather.setEnabled(ctx.getSource().getLevel(),enabled);ctx.getSource().sendSuccess(()->Component.literal("Supernatural weather enabled: "+enabled),true);return 1;}));
        weather.then(enableWeather);
        weather.then(Commands.literal("list").executes(ctx->{
            var p=ctx.getSource().getPlayerOrException();String dimension=SupernaturalWeather.dimension(p.level());
            for(var kind:WeatherCycle.Kind.values())ctx.getSource().sendSuccess(()->Component.literal(kind.id()+" · "+kind.label+(kind.supports(dimension)?" [available here]":" [other dimension]")),false);
            return WeatherCycle.Kind.values().length;
        }));
        if(direct){
            for(var kind:WeatherCycle.Kind.values())weather.then(Commands.literal(kind.id()).requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(ctx->{
                var p=ctx.getSource().getPlayerOrException();
                if(!SupernaturalWeather.enabled(p.level())||!kind.supports(SupernaturalWeather.dimension(p.level()))){ctx.getSource().sendFailure(Component.literal("Enable supernatural weather and use a supported dimension."));return 0;}
                SupernaturalWeather.preview(p,kind,true);ctx.getSource().sendSuccess(()->Component.literal("Regional cosmetic preview: "+kind.label+" (no gameplay rewards)"),false);return 1;
            }));
            weather.then(Commands.literal("clear").requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(ctx->{SupernaturalWeather.clear(ctx.getSource().getPlayerOrException());return 1;}));
        }
        return weather;
    }

    private static int mastery(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context,
                               ServerPlayer player, boolean relative) {
        String id = StringArgumentType.getString(context, "technique");
        Spell spell = java.util.Arrays.stream(Spell.values()).filter(entry -> entry.id.equals(id)).findFirst().orElse(null);
        int amount = IntegerArgumentType.getInteger(context, "amount");
        if (!Spellbook.adjustMastery(player, spell, amount, relative)) {
            context.getSource().sendFailure(Component.literal("No mastery changed. Check the technique ID, unlock, and current rank."));
            return 0;
        }
        int rank = spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell));
        context.getSource().sendSuccess(() -> player.getDisplayName().copy().append(" · ").append(spell.nameText())
                .append(" · M" + rank), true);
        return rank;
    }

    private static int presetMastery(CommandSourceStack source, ServerPlayer player) {
        int changed = Spellbook.raisePresetMastery(player);
        if (changed == 0) {
            source.sendFailure(Component.literal("The active preset has no learned techniques below M5."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Raised " + changed + " active preset techniques by one rank for ")
                .append(player.getDisplayName()), true);
        return changed;
    }

    private static int resetProgression(CommandSourceStack source, ServerPlayer player) {
        Spellbook.resetTechniqueProgression(player);
        source.sendSuccess(() -> Component.literal("Reset technique progression for ").append(player.getDisplayName()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int applyCurse(CommandSourceStack source, ServerPlayer player, PlayerCurse curse) {
        if (!curse.apply(player)) {
            source.sendFailure(Component.translatable("message.maxmod.curse.occupied"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("message.maxmod.curse.command_added", player.getDisplayName()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int removeCurse(CommandSourceStack source, ServerPlayer player) {
        if (!PlayerCurse.cleanse(player)) {
            source.sendFailure(Component.translatable("message.maxmod.curse.command_none"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("message.maxmod.curse.command_removed", player.getDisplayName()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int unlock(net.minecraft.commands.CommandSourceStack source, ServerPlayer player) {
        int learned = Spellbook.unlockAll(player);
        CombatMastery.maxAll(player);
        source.sendSuccess(() -> Component.translatable("message.maxmod.unlock_all", learned, player.getDisplayName()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int reset(net.minecraft.commands.CommandSourceStack source, ServerPlayer player) {
        MagicCasting.resetCooldowns(player);
        source.sendSuccess(() -> Component.translatable("message.maxmod.cooldowns_reset", player.getDisplayName()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int addClassLevel(CommandSourceStack source, ServerPlayer player, int levels) {
        int gained = ClassProgress.addLevels(player, levels);
        if (gained == 0) {
            source.sendFailure(Component.literal(ClassProgress.selected(player) == null
                    ? "That player has no class." : "That player is already at the class level cap."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(player.getName().getString() + " gained " + gained
                + " class level(s) and is now level " + ClassProgress.level(player) + "."), true);
        return gained;
    }

    private static int removeClass(CommandSourceStack source, ServerPlayer player) {
        if (!ClassProgress.remove(player)) {
            source.sendFailure(Component.literal("That player has no class."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(player.getName().getString() + " can choose a new class."), true);
        return Command.SINGLE_SUCCESS;
    }
}
