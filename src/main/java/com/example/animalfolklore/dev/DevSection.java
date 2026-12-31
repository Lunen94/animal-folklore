package com.example.animalfolklore.dev;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 개발용 (-Danimalfolklore.dev=true 일 때만 등록): /afsection x y z r — 그 둘레를 지도 색으로 칠한 단면도
 * (동서 세로·남북 세로·바닥 평면·위에서 본 평면)를 서버 폴더 sections/에 PNG로 남긴다. CI에서 구조물 모양을 눈으로 확인하는 데 쓴다.
 */
public final class DevSection {
    private DevSection() {}

    /** 개발용: 크리에이티브 탭 순서를 tab_order.txt 로 남긴다 (tools/sheet 가 읽어 엑셀 순서를 맞춘다). */
    public static void dumpTabs(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
        try {
            var lines = new java.util.ArrayList<String>();
            for (var kind : com.example.animalfolklore.registry.CreativeTabSort.Kind.values()) {
                com.example.animalfolklore.registry.ModItems.dumpTab((stack, vis) ->
                        lines.add(kind.name() + " " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())), kind);
            }
            com.example.animalfolklore.registry.CreativeTabSort.spawnEggs((stack, vis) ->
                    lines.add("EGG " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())));
            var seen = new java.util.HashSet<>(lines);
            for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                if (!"animalfolklore".equals(key.getNamespace())) continue;
                boolean in = false;
                for (var k : com.example.animalfolklore.registry.CreativeTabSort.Kind.values()) in |= seen.contains(k.name() + " " + key);
                if (!in && !seen.contains("EGG " + key)) lines.add("NOTAB " + key);
            }
            java.nio.file.Files.write(java.nio.file.Path.of("tab_order.txt"), lines);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /** 개발용: 아이템의 설명 줄·능력치·내구도와 몹의 능력치·저항을 sections/facts.json 으로 남긴다 (tools/sheet 가 읽어 엑셀의 근거로 쓴다). */
    public static void dumpFacts(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
        try {
            ServerLevel level = event.getServer().overworld();
            var ops = level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
            var items = new com.google.gson.JsonObject();
            for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                if (!key.getNamespace().equals("animalfolklore") || key.getPath().endsWith("spawn_egg")) continue;
                var o = new com.google.gson.JsonObject();
                var stack = item.getDefaultInstance();
                try {
                    o.addProperty("durability", stack.getMaxDamage());
                    o.addProperty("stack", stack.getMaxStackSize());
                    o.addProperty("enchantable", stack.has(net.minecraft.core.component.DataComponents.ENCHANTABLE));
                    var attrs = new com.google.gson.JsonArray();
                    var mods = stack.get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS);
                    if (mods != null) for (var m : mods.modifiers()) attrs.add(m.attribute().unwrapKey().map(k -> k.identifier().getPath()).orElse("?") + "|" + m.modifier().amount() + "|" + m.modifier().operation() + "|" + m.slot());
                    o.add("attributes", attrs);
                    var food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
                    if (food != null) o.addProperty("food", food.nutrition() + "|" + food.saturation());
                    var tip = new com.google.gson.JsonArray();
                    var lines = stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(level), null, net.minecraft.world.item.TooltipFlag.NORMAL);
                    for (Component c : lines) tip.add(net.minecraft.network.chat.ComponentSerialization.CODEC.encodeStart(ops, c).getOrThrow());
                    o.add("tip", tip);
                } catch (Throwable t) {
                    o.addProperty("error", t.toString());
                }
                items.add(key.getPath(), o);
            }
            var mobs = new com.google.gson.JsonObject();
            for (var type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
                var key = net.minecraft.world.entity.EntityType.getKey(type);
                if (!key.getNamespace().equals("animalfolklore")) continue;
                var o = new com.google.gson.JsonObject();
                try {
                    if (!(type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND) instanceof net.minecraft.world.entity.Mob mob)) continue;
                    var at = new com.google.gson.JsonObject();
                    for (var a : net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.listElements().toList()) if (mob.getAttributes().hasAttribute(a)) at.addProperty(a.key().identifier().getPath(), mob.getAttributeValue(a));
                    o.add("attributes", at);
                    o.addProperty("w", mob.getBbWidth());
                    o.addProperty("h", mob.getBbHeight());
                    o.addProperty("magic", com.example.animalfolklore.gear.DamageRules.magicDefense(mob));
                    for (var e : com.example.animalfolklore.gear.ElementCycle.Element.values()) o.addProperty(e.key(), com.example.animalfolklore.gear.DamageRules.elementDefense(mob, e));
                    var own = com.example.animalfolklore.gear.ElementCycle.kinds(mob);
                    if (!own.isEmpty()) o.addProperty("element", String.join(",", own.stream().map(k -> k.key()).toList()));
                    mob.discard();
                } catch (Throwable t) {
                    o.addProperty("error", t.toString());
                }
                mobs.add(key.getPath(), o);
            }
            var all = new com.google.gson.JsonObject();
            all.add("items", items);
            all.add("mobs", mobs);
            java.nio.file.Files.createDirectories(java.nio.file.Path.of("sections"));
            java.nio.file.Files.writeString(java.nio.file.Path.of("sections/facts.json"), new com.google.gson.GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(all));
            System.out.println("SMOKE facts items " + items.size() + " mobs " + mobs.size());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afsection")
                .then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("y", IntegerArgumentType.integer())
                        .then(Commands.argument("z", IntegerArgumentType.integer()).then(Commands.argument("r", IntegerArgumentType.integer(4, 96))
                                .then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                                    ServerLevel level = c.getSource().getLevel();
                                    int x = IntegerArgumentType.getInteger(c, "x"), y = IntegerArgumentType.getInteger(c, "y"), z = IntegerArgumentType.getInteger(c, "z");
                                    int r = IntegerArgumentType.getInteger(c, "r");
                                    String name = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
                                    try {
                                        dump(level, new BlockPos(x, y, z), r, name);
                                        c.getSource().sendSuccess(() -> Component.literal("afsection ok " + name), true);
                                    } catch (Exception e) {
                                        c.getSource().sendFailure(Component.literal("afsection failed " + e));
                                    }
                                    return 1;
                                })))))));
    }

    /** /afden kind x y z — 보금자리 조각을 바이옴 검사 없이 그 자리에 짓고 단면도(den_<kind>)를 남긴다. */
    public static void registerDen(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afden")
                .then(Commands.argument("kind", IntegerArgumentType.integer(0, 9)).then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(c -> {
                    ServerLevel level = c.getSource().getLevel();
                    int kind = IntegerArgumentType.getInteger(c, "kind");
                    BlockPos at = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(c, "pos");
                    try {
                        var piece = new com.example.animalfolklore.midboss.DenPiece(kind, at);
                        var box = piece.getBoundingBox();
                        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                            level.getChunk(cx, cz);
                            var cb = new net.minecraft.world.level.levelgen.structure.BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15);
                            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), cb, new net.minecraft.world.level.ChunkPos(cx, cz), at);
                        }
                        dump(level, at, 52, "den_" + kind);
                        if (kind <= 3) {
                            BlockPos ds = com.example.animalfolklore.midboss.DenPiece.denStone(at);
                            boolean den = level.getBlockState(ds).is(com.example.animalfolklore.midboss.MidbossRegistry.DEN_STONE.get());
                            boolean hollow = level.getBlockState(ds.above(20)).isAir();
                            boolean chain = level.getBlockState(ds.offset(8, 5, 0)).is(net.minecraft.world.level.block.Blocks.IRON_CHAIN);
                            boolean stair = level.getBlockState(at.offset(1, -2, 0)).getBlock() instanceof net.minecraft.world.level.block.StairBlock;
                            boolean tunnel = level.getBlockState(new BlockPos(at.getX(), com.example.animalfolklore.midboss.DenPiece.CAVE_Y + 8, at.getZ() + com.example.animalfolklore.midboss.DenPiece.CAVE_DZ + 10)).isAir();
                            System.out.println("SMOKE sahyung shrine " + kind + (stair ? " stair ok" : " stair BAD") + (tunnel ? " tunnel ok" : " tunnel BAD"));
                            dump(level, ds.above(15), 52, "den_" + kind + "_cave");
                            System.out.println("SMOKE sahyung cave " + kind + (den ? " den ok" : " den MISSING") + (hollow ? " hollow ok" : " hollow BAD") + (chain ? " chain ok" : " chain MISSING"));
                        }
                        c.getSource().sendSuccess(() -> Component.literal("afden ok " + kind + " at " + at.toShortString()), true);
                    } catch (Exception e) {
                        c.getSource().sendFailure(Component.literal("afden failed " + e));
                    }
                    return 1;
                }))));
    }

    /**
     * /afdenat kind x z — (x, z) 근처에서 그 사흉의 바이옴을 찾아 땅 위에 보금자리를 짓고, 블록 덩어리 둘(사당 겉모습, 동굴 절단)을
     * sections/den_<kind>_*.blocks 로 남긴다 (tools/iso_render.py 가 마크 텍스처로 입체 그림을 그린다).
     */
    public static void registerDenAt(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afdenat")
                .then(Commands.argument("kind", IntegerArgumentType.integer(0, 3)).then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> {
                    ServerLevel level = c.getSource().getServer().overworld();
                    int kind = IntegerArgumentType.getInteger(c, "kind");
                    String[] names = {"hundun", "qiongqi", "taowu", "taotie"};
                    var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, com.example.animalfolklore.AnimalFolklore.id("has_structure/" + names[kind] + "_den"));
                    try {
                        BlockPos origin = new BlockPos(IntegerArgumentType.getInteger(c, "x"), 64, IntegerArgumentType.getInteger(c, "z"));
                        var found = level.findClosestBiome3d(h -> h.is(tag), origin, 6400, 32, 64);
                        if (found == null) { System.out.println("SMOKE sahyung biome " + kind + " NOT FOUND"); return 0; }
                        BlockPos b = found.getFirst();
                        level.getChunk(b.getX() >> 4, b.getZ() >> 4);
                        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, b.getX(), b.getZ());
                        BlockPos at = new BlockPos(b.getX(), Math.max(y, 62), b.getZ());
                        var piece = new com.example.animalfolklore.midboss.DenPiece(kind, at);
                        var box = piece.getBoundingBox();
                        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                            level.getChunk(cx, cz);
                            var cb = new net.minecraft.world.level.levelgen.structure.BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15);
                            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), cb, new net.minecraft.world.level.ChunkPos(cx, cz), at);
                        }
                        System.out.println("SMOKE sahyung biome " + kind + " at " + at.toShortString() + " in " + found.getSecond().getRegisteredName());
                        int F = at.getY();
                        dumpBlocks(level, at.offset(-22, -10, -22), at.offset(22, 16, 22), "den_" + kind + "_shrine");
                        int cz0 = at.getZ() + com.example.animalfolklore.midboss.DenPiece.CAVE_DZ;
                        dumpBlocks(level, new BlockPos(at.getX() - 34, com.example.animalfolklore.midboss.DenPiece.CAVE_Y - 3, cz0 - 34), new BlockPos(at.getX() + 34, F + 16, at.getZ() + 8), "den_" + kind + "_cave");
                    } catch (Exception e) {
                        System.out.println("SMOKE sahyung biome " + kind + " failed " + e);
                    }
                    return 1;
                })))));
    }

    /** /afstruct <구조물 id> <반경> <아래 y> <위 y> — 그 구조물이 생길 바이옴을 (0,0) 근처에서 찾아 /place structure 로 짓고 둘레를 .blocks 로 남긴다. */
    public static void registerStruct(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afstruct")
                .then(Commands.argument("id", net.minecraft.commands.arguments.IdentifierArgument.id()).then(Commands.argument("r", IntegerArgumentType.integer(8, 96))
                        .then(Commands.argument("y0", IntegerArgumentType.integer()).then(Commands.argument("y1", IntegerArgumentType.integer()).executes(c -> {
                            ServerLevel level = c.getSource().getServer().overworld();
                            var id = net.minecraft.commands.arguments.IdentifierArgument.getId(c, "id");
                            int r = IntegerArgumentType.getInteger(c, "r"), y0 = IntegerArgumentType.getInteger(c, "y0"), y1 = IntegerArgumentType.getInteger(c, "y1");
                            try {
                                var reg = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
                                var st = reg.getValue(id);
                                var found = level.findClosestBiome3d(h -> st.biomes().contains(h), new BlockPos(0, 64, 0), 6400, 32, 64);
                                if (found == null) { System.out.println("SMOKE struct " + id + " biome NOT FOUND"); return 0; }
                                BlockPos b = found.getFirst();
                                int x = (b.getX() & ~15) + 8, z = (b.getZ() & ~15) + 8;
                                c.getSource().getServer().getCommands().performPrefixedCommand(c.getSource().getServer().createCommandSourceStack().withSuppressedOutput(), "place structure " + id + " " + x + " 64 " + z);
                                System.out.println("SMOKE struct " + id + " at " + x + " " + z + " in " + found.getSecond().getRegisteredName());
                                String name = id.getPath();
                                dumpBlocks(level, new BlockPos(x - r, y0, z - r), new BlockPos(x + r, y1, z + r), "struct_" + name);
                            } catch (Exception e) {
                                System.out.println("SMOKE struct " + id + " failed " + e);
                            }
                            return 1;
                        }))))));
    }

    /** /afimugi x z rot — 이무기 소 조각을 그 자리 지면에 바로 짓고 .blocks 로 남긴다 (구조물 자리 찾기 없이). */
    public static void registerImugi(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afimugi")
                .then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).then(Commands.argument("rot", IntegerArgumentType.integer(0, 3)).executes(c -> {
                    ServerLevel level = c.getSource().getServer().overworld();
                    int x = IntegerArgumentType.getInteger(c, "x"), z = IntegerArgumentType.getInteger(c, "z"), rot = IntegerArgumentType.getInteger(c, "rot");
                    try {
                        level.getChunk(x >> 4, z >> 4);
                        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                        BlockPos at = new BlockPos(x, y, z);
                        var piece = new com.example.animalfolklore.imugi.ImugiPoolPiece(at, rot);
                        var box = piece.getBoundingBox();
                        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                            level.getChunk(cx, cz);
                            var cb = new net.minecraft.world.level.levelgen.structure.BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15);
                            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), cb, new net.minecraft.world.level.ChunkPos(cx, cz), at);
                        }
                        System.out.println("SMOKE imugi pool at " + at.toShortString());
                        dumpBlocks(level, at.offset(-30, -14, -30), at.offset(30, 26, 30), "imugi_pool");
                    } catch (Exception e) {
                        System.out.println("SMOKE imugi failed " + e);
                    }
                    return 1;
                })))));
    }

    /** /afnaglfar x z — 네더 높이 31에 나글파르 항구 조각을 바로 짓고 .blocks 로 남긴 뒤 다리·승강구를 열어 한 번 더 남긴다. */
    public static void registerNaglfar(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afnaglfar")
                .then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> {
                    ServerLevel level = c.getSource().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
                    int x = IntegerArgumentType.getInteger(c, "x"), z = IntegerArgumentType.getInteger(c, "z");
                    try {
                        BlockPos at = new BlockPos(x, 31, z);
                        var piece = new com.example.animalfolklore.norse.NorseSitePiece(com.example.animalfolklore.norse.NorseSitePiece.NAGLFAR, at);
                        var box = piece.getBoundingBox();
                        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                            level.setChunkForced(cx, cz, true);
                            level.getChunk(cx, cz);
                        }
                        // 시험 자리를 용암 바다처럼 만든다 (y 31 아래 용암, 위는 빈 곳)
                        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
                        for (int px = box.minX(); px <= box.maxX(); px++) for (int pz = box.minZ(); pz <= box.maxZ(); pz++) for (int py = 22; py <= 80; py++)
                            level.setBlock(m.set(px, py, pz), py <= 31 ? net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                            var cb = new net.minecraft.world.level.levelgen.structure.BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15);
                            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), cb, new net.minecraft.world.level.ChunkPos(cx, cz), at);
                        }
                        boolean dens = level.getBlockState(at.offset(com.example.animalfolklore.norse.NorseSitePiece.FENRIR_DEN)).is(com.example.animalfolklore.midboss.MidbossRegistry.DEN_STONE.get())
                                && level.getBlockState(at.offset(com.example.animalfolklore.norse.NorseSitePiece.HEL_DEN)).is(com.example.animalfolklore.midboss.MidbossRegistry.DEN_STONE.get())
                                && level.getBlockState(at.offset(com.example.animalfolklore.norse.NorseSitePiece.LOKI_DEN)).is(com.example.animalfolklore.midboss.MidbossRegistry.DEN_STONE.get());
                        boolean gates = level.getBlockState(at.offset(com.example.animalfolklore.norse.NorseSitePiece.GATE_BRIDGE)).is(com.example.animalfolklore.norse.NorseRegistry.NAGLFAR_GATE.get())
                                && level.getBlockState(at.offset(com.example.animalfolklore.norse.NorseSitePiece.GATE_HATCH)).is(com.example.animalfolklore.norse.NorseRegistry.NAGLFAR_GATE.get());
                        boolean hold = level.getBlockState(at.offset(-20, 4, 0)).isAir();
                        System.out.println("SMOKE naglfar" + (dens ? " dens ok" : " dens MISSING") + (gates ? " gates ok" : " gates MISSING") + (hold ? " hold ok" : " hold BAD"));
                        dumpBlocks(level, at.offset(-50, -9, -18), at.offset(50, 37, 82), "naglfar_closed");
                        com.example.animalfolklore.norse.NorseSitePiece.bridge(level, at, true);
                        com.example.animalfolklore.norse.NorseSitePiece.hatch(level, at, true);
                        dumpBlocks(level, at.offset(-50, -9, -18), at.offset(50, 37, 82), "naglfar_open");
                        com.example.animalfolklore.gear.MythicSelfTest.run(level);
                        com.example.animalfolklore.norse.dvergr.DvergrSelfTest.run(level);
                        com.example.animalfolklore.entity.FriendRespawn.selfTest(level.getServer().overworld());
                        try { com.example.animalfolklore.gear.DivineGearEvents.selfTest(); com.example.animalfolklore.craft.KeepEnchantRecipe.selfTest(level.getServer().overworld()); com.example.animalfolklore.gear.GearRegistry.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.SkyEvents.selfTest(level.getServer().overworld()); com.example.animalfolklore.uelite.UeliteRegistry.selfTest(level.getServer().overworld()); com.example.animalfolklore.item.LifeBonus.selfTest(level.getServer().overworld()); com.example.animalfolklore.gear.StatSheet.selfTest(level.getServer().overworld()); com.example.animalfolklore.folkgear.FolkGearEvents.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.SimurghNecklace.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.FolkTrinkets.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.CommonGear.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.EliteGear.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.HumbabaGear.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.FolkGear2.selfTest(level.getServer().overworld()); com.example.animalfolklore.gear.SetBonus.selfTest(level.getServer().overworld()); com.example.animalfolklore.gear.PieceBonus.selfTest(level.getServer().overworld()); com.example.animalfolklore.gear.EvoBonus.selfTest(level.getServer().overworld()); com.example.animalfolklore.gear.ImugiSet.selfTest(level.getServer().overworld()); com.example.animalfolklore.gear.JormGear.selfTest(level.getServer().overworld()); com.example.animalfolklore.caleuche.LavaBoots.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.SpoilsGear.selfTest(level.getServer().overworld()); com.example.animalfolklore.craft.CraftEvents.gloveTest(level.getServer().overworld()); com.example.animalfolklore.combat.BossElement.selfTest(level.getServer().overworld()); com.example.animalfolklore.norse.DuelBoss.selfTest(level.getServer().overworld()); com.example.animalfolklore.norse.ThorEntity.slamTest(level.getServer().overworld()); com.example.animalfolklore.gear.TabOrder.selfTest(level.getServer().overworld()); com.example.animalfolklore.vermin.Vermin.advancementTest(level.getServer().overworld()); com.example.animalfolklore.vermin.Vermin.selfTest(level.getServer().overworld()); com.example.animalfolklore.combat.BossDrops.selfTest(level.getServer().overworld()); com.example.animalfolklore.arena.ArenaDevices.selfTest(level.getServer().overworld()); com.example.animalfolklore.arena.ArenaDevices.selfTestReal(level.getServer().getLevel(net.minecraft.world.level.Level.END)); } catch (Throwable t) { System.out.println("SMOKE devices FAILED " + t); t.printStackTrace(System.out); }
                    } catch (Exception e) {
                        System.out.println("SMOKE naglfar failed " + e);
                    }
                    return 1;
                }))));
    }

    /** 조각을 청크마다 지어 넣는다. */
    private static void build(ServerLevel level, net.minecraft.world.level.levelgen.structure.StructurePiece piece, BlockPos at) {
        var box = piece.getBoundingBox();
        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
            level.getChunk(cx, cz);
            var cb = new net.minecraft.world.level.levelgen.structure.BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15);
            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), cb, new net.minecraft.world.level.ChunkPos(cx, cz), at);
        }
    }

    /** /afsasin kind — 사방신 신전(0 주작 화산, 1 현무 해저 신전, 2 백호 산신각, 3 청룡 하늘섬)을 제 바이옴에 바로 짓고 .blocks 로 남긴다. */
    public static void registerSasin(RegisterCommandsEvent event) {
        registerFight(event);
        event.getDispatcher().register(Commands.literal("afsasin").then(Commands.argument("kind", IntegerArgumentType.integer(0, 6)).executes(c -> {
            ServerLevel level = c.getSource().getServer().overworld();
            int kind = IntegerArgumentType.getInteger(c, "kind");
            String[] ids = {"vermilion_volcano", "black_tortoise_temple", "white_tiger_shrine", "azure_dragon_island", "bifang_nest", "luwu_nest", "raiju_nest"};
            try {
                var st = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getValue(com.example.animalfolklore.AnimalFolklore.id(ids[kind]));
                var found = level.findClosestBiome3d(h -> st.biomes().contains(h), new BlockPos(kind * 1600 - 2400, 64, 2400), 3200, 32, 64);
                if (found == null) { System.out.println("SMOKE sasin " + kind + " biome NOT FOUND"); return 0; }
                int x = found.getFirst().getX(), z = found.getFirst().getZ();
                level.getChunk(x >> 4, z >> 4);
                var hm = net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE;
                BlockPos at;
                net.minecraft.world.level.levelgen.structure.StructurePiece piece;
                int lo, hi, r;
                switch (kind) {
                    case 0 -> { at = new BlockPos(x, level.getHeight(hm, x, z), z); piece = new com.example.animalfolklore.worldgen.VermilionVolcanoPiece(at, 1234L); r = 102; lo = at.getY() - 6; hi = at.getY() + 84; }
                    case 1 -> {
                        int sea = level.getSeaLevel();
                        int floor = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, x, z);
                        at = new BlockPos(x, sea - com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece.SINK, z);
                        for (int cxx = (x - 80) >> 4; cxx <= (x + 80) >> 4; cxx++) for (int czz = (z - 80) >> 4; czz <= (z + 80) >> 4; czz++) level.getChunk(cxx, czz);
                        double rot = com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece.bestRot(at, (bx, bz) -> level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, bx, bz));
                        piece = new com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece(at, sea, rot); r = 72; lo = at.getY() - 14; hi = at.getY() + 48;
                    }
                    case 5 -> { int t = level.getHeight(hm, x, z); at = new BlockPos(x, t - 6, z); piece = new com.example.animalfolklore.worldgen.LuwuNestPiece(at); r = 28; lo = at.getY() - 30; hi = at.getY() + 24; }
                    case 6 -> { at = new BlockPos(x, level.getHeight(hm, x, z) - 1, z); piece = new com.example.animalfolklore.worldgen.RaijuNestPiece(at); r = 42; lo = at.getY() - 6; hi = at.getY() + 30; }
                    case 4 -> { at = new BlockPos(x, level.getHeight(hm, x, z), z); piece = new com.example.animalfolklore.worldgen.BifangNestPiece(at, 99L); r = 58; lo = at.getY() - 4; hi = at.getY() + 40; }
                    case 2 -> { at = new BlockPos(x, level.getHeight(hm, x, z), z); piece = new com.example.animalfolklore.worldgen.WhiteTigerShrinePiece(at); r = 92; lo = at.getY() - 46; hi = at.getY() + 112; }
                    default -> {
                        int ground = level.getHeight(hm, x, z + com.example.animalfolklore.worldgen.AzureDragonIslandPiece.COLUMN_DZ);
                        at = new BlockPos(x, Math.min(ground + 120, level.getMaxY() - 30), z);
                        piece = new com.example.animalfolklore.worldgen.AzureDragonIslandPiece(at, ground); r = 58; lo = ground - 6; hi = at.getY() + 14;
                    }
                }
                build(level, piece, at);
                if (kind == 6) {
                    raijuNest = at;
                    // 넓힌 뒤에도 자리가 나는가: 평지 바이옴 자리에서 예전 규칙과 새 규칙을 통과한 수
                    var gen = level.getChunkSource().getGenerator();
                    var rs = level.getChunkSource().randomState();
                    int land = 0, before = 0, now = 0;
                    for (int i = 0; i < 400; i++) {
                        int sx = (i % 20 - 10) * 768 + 8, sz = (i / 20 - 10) * 768 + 8;
                        int t = gen.getBaseHeight(sx, sz, net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, rs);
                        if (t != gen.getBaseHeight(sx, sz, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, rs)) continue;
                        if (!st.biomes().contains(gen.getBiomeSource().getNoiseBiome(sx >> 2, t >> 2, sz >> 2, rs.sampler()))) continue;
                        land++;
                        int[] worst = {0, 0};
                        int[][][] sets = {{{-12, -26}, {12, -26}, {-12, 21}, {12, 21}, {0, -20}, {0, 18}}, {{-23, -36}, {23, -36}, {-23, 29}, {23, 29}, {0, -36}, {0, 30}, {-23, 0}, {23, 0}}};
                        for (int k = 0; k < 2; k++) for (int[] o : sets[k]) worst[k] = Math.max(worst[k], Math.abs(t - gen.getBaseHeight(sx + o[0], sz + o[1], net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, rs)));
                        if (worst[0] <= 4) before++;
                        if (worst[1] <= 5) now++;
                    }
                    System.out.println("SMOKE raiju shrine sites land " + land + " old " + before + " new " + now);
                }
                System.out.println("SMOKE sasin " + kind + " at " + at.toShortString() + " in " + found.getSecond().getRegisteredName());
                dumpBlocks(level, new BlockPos(x - r, lo, z - r), new BlockPos(x + r, hi, z + (kind == 0 ? 126 : r)), "sasin_" + kind);
            } catch (Exception e) {
                System.out.println("SMOKE sasin " + kind + " failed " + e);
            }
            return 1;
        })));
    }

    static BlockPos raijuNest;

    static final java.util.Map<String, BlockPos> DUELS = new java.util.LinkedHashMap<>();

    /** 1:1 시험장: 돌바닥 41x41, 둘레 돌벽 12칸, 위는 열려 있다 (하피가 날아가 버리지 않게 벽을 높게). 물귀신은 한쪽에 물웅덩이. */
    private static void buildArena(ServerLevel level, BlockPos c, boolean pool) {
        for (int cx = (c.getX() - 24) >> 4; cx <= (c.getX() + 24) >> 4; cx++)
            for (int cz = (c.getZ() - 24) >> 4; cz <= (c.getZ() + 24) >> 4; cz++) level.setChunkForced(cx, cz, true);
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        var water = net.minecraft.world.level.block.Blocks.WATER.defaultBlockState();
        for (int dx = -21; dx <= 21; dx++) for (int dz = -21; dz <= 21; dz++) {
            boolean wall = Math.abs(dx) == 21 || Math.abs(dz) == 21;
            level.setBlock(c.offset(dx, 0, dz), stone, 2);
            for (int dy = 1; dy <= 12; dy++) level.setBlock(c.offset(dx, dy, dz), wall ? stone : air, 2);
        }
        if (pool) {
            for (int dx = 12; dx <= 18; dx++) for (int dz = -3; dz <= 3; dz++) {
                level.setBlock(c.offset(dx, 0, dz), air, 2);
                level.setBlock(c.offset(dx, -1, dz), air, 2);
                level.setBlock(c.offset(dx, -2, dz), stone, 2);
                level.setBlock(c.offset(dx, -1, dz), water, 2);
                level.setBlock(c.offset(dx, 0, dz), water, 2);
            }
        }
    }


    /** /affight start|shot <이름> — 라이주 둥지에서 대타와 라이주를 싸우게 하고 그 순간의 블록·몹을 남긴다. */
    private static void registerFight(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("affight")
                .then(Commands.literal("start").executes(c -> {
                    ServerLevel level = c.getSource().getServer().overworld();
                    if (raijuNest == null) { System.out.println("SMOKE fight no nest"); return 0; }
                    for (int cx = (raijuNest.getX() - 32) >> 4; cx <= (raijuNest.getX() + 32) >> 4; cx++)
                        for (int cz = (raijuNest.getZ() - 32) >> 4; cz <= (raijuNest.getZ() + 32) >> 4; cz++) level.setChunkForced(cx, cz, true);
                    level.setDayTime(6000);
                    BlockPos nest = raijuNest.above(1);   // 둥지 돌 (섬 위 1칸)
                    var stand = com.example.animalfolklore.standin.StandInRegistry.STAND_IN.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    var raiju = com.example.animalfolklore.registry.ModEntities.RAIJU.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    if (stand == null || raiju == null) { System.out.println("SMOKE fight spawn failed"); return 0; }
                    stand.snapTo(nest.getX() + 0.5, nest.getY() + 1, nest.getZ() + 4.5, 180f, 0f);
                    stand.setPersistenceRequired();
                    raiju.snapTo(nest.getX() + 0.5, nest.getY() + 1, nest.getZ() - 2.5, 0f, 0f);
                    raiju.setPersistenceRequired();
                    level.addFreshEntity(stand);
                    level.addFreshEntity(raiju);
                    raiju.setTarget(stand);
                    System.out.println("SMOKE fight start at " + nest.toShortString());
                    return 1;
                }))
                .then(Commands.literal("duel").then(Commands.argument("mob", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> {
                    ServerLevel level = c.getSource().getServer().overworld();
                    String id = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "mob");
                    BlockPos center = new BlockPos(IntegerArgumentType.getInteger(c, "x"), 200, IntegerArgumentType.getInteger(c, "z"));
                    var type = net.minecraft.world.entity.EntityType.byString("animalfolklore:" + id).orElse(null);
                    if (type == null) { System.out.println("SMOKE duel unknown " + id); return 0; }
                    buildArena(level, center, id.equals("water_ghost"));
                    level.setDayTime(6000);
                    var stand = com.example.animalfolklore.standin.StandInRegistry.STAND_IN.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    var e = type.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                    if (stand == null || !(e instanceof net.minecraft.world.entity.Mob mob)) { System.out.println("SMOKE duel spawn failed " + id); return 0; }
                    stand.snapTo(center.getX() - 8.5, center.getY() + 1, center.getZ() + 0.5, -90f, 0f);
                    stand.setPersistenceRequired();
                    mob.snapTo(center.getX() + 3.5, center.getY() + 1, center.getZ() + 0.5, 90f, 0f);
                    mob.setPersistenceRequired();
                    level.addFreshEntity(stand);
                    level.addFreshEntity(mob);
                    mob.setTarget(stand);
                    stand.setTarget(mob);
                    DUELS.put(id, center);
                    System.out.println("SMOKE duel start " + id + " at " + center.toShortString());
                    return 1;
                })))))
                .then(Commands.literal("duelhp").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                    ServerLevel level = c.getSource().getServer().overworld();
                    String name = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
                    for (var en : DUELS.entrySet()) {
                        var box = new net.minecraft.world.phys.AABB(en.getValue()).inflate(24, 14, 24).move(0, 7, 0);
                        StringBuilder sb = new StringBuilder("SMOKE duel hp " + name + " " + en.getKey());
                        for (var st : level.getEntitiesOfClass(com.example.animalfolklore.standin.StandInEntity.class, box)) {
                            sb.append(String.format(" | stand_in@%.1f,%.1f,%.1f target %s", st.getX(), st.getY(), st.getZ(), st.getTarget() == null ? "none" : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(st.getTarget().getType()).getPath()));
                            sb.append(String.format(" | stand_in %.1f/%.1f abs %.1f alive %s armor %.0f tough %.0f off %s using %s slots %s/%s/%s/%s", st.getHealth(), st.getMaxHealth(), st.getAbsorptionAmount(), st.isAlive(),
                                    st.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR), st.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS),
                                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getOffhandItem().getItem()).getPath(), st.isBlocking(),
                                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).getItem()).getPath(),
                                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem()).getPath(),
                                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).getItem()).getPath(),
                                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).getItem()).getPath())); }
                        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box, m -> !(m instanceof com.example.animalfolklore.standin.StandInEntity)))
                            {
                                sb.append(String.format(" | %s %.1f/%.1f", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(), m.getHealth(), m.getMaxHealth()));
                                var tg = m.getTarget();
                                sb.append(String.format(" {at %.1f,%.1f,%.1f target %s navDone %s fire %s}", m.getX(), m.getY(), m.getZ(),
                                        tg == null ? "none" : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(tg.getType()).getPath(), m.getNavigation().isDone(), m.isOnFire()));
                            }
                        for (var g : level.getEntitiesOfClass(com.example.animalfolklore.entity.WaterGhostEntity.class, box))
                            sb.append(String.format(" [clinging %s gripDamage %.1f]", g.isClinging(), g.getGripDamage()));
                        System.out.println(sb);
                    }
                    return 1;
                })))
                .then(Commands.literal("hp").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                    ServerLevel level = c.getSource().getServer().overworld();
                    String name = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
                    if (raijuNest == null) return 0;
                    var box = new net.minecraft.world.phys.AABB(raijuNest).inflate(60);
                    StringBuilder sb = new StringBuilder("SMOKE fight hp " + name);
                    for (var st : level.getEntitiesOfClass(com.example.animalfolklore.standin.StandInEntity.class, box)) {
                        sb.append(String.format(" | stand_in %.1f/%.1f abs %.1f main %s off %s head %s chest %s alive %s", st.getHealth(), st.getMaxHealth(), st.getAbsorptionAmount(),
                                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getMainHandItem().getItem()).getPath(),
                                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getOffhandItem().getItem()).getPath(),
                                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).getItem()).getPath(),
                                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem()).getPath(), st.isAlive()));
                    }
                    for (var r : level.getEntitiesOfClass(com.example.animalfolklore.entity.RaijuEntity.class, box)) {
                        sb.append(String.format(" | raiju %.1f/%.1f %s", r.getHealth(), r.getMaxHealth(), r.isWolf() ? "wolf" : "weasel"));
                    }
                    System.out.println(sb);
                    return 1;
                })))
                .then(Commands.literal("shot").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                    ServerLevel level = c.getSource().getServer().overworld();
                    String name = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
                    if (raijuNest == null) return 0;
                    BlockPos n = raijuNest;
                    try {
                        dumpBlocks(level, n.offset(-24, -6, -28), n.offset(24, 18, 24), "fight_" + name);
                        try (var w = new java.io.PrintWriter(new java.io.FileWriter("sections/fight_" + name + ".ents"))) {
                            for (net.minecraft.world.entity.Entity e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(n).inflate(40), e -> true)) {
                                String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
                                String hp = e instanceof net.minecraft.world.entity.LivingEntity le ? String.format("%.1f/%.1f", le.getHealth(), le.getMaxHealth()) : "-";
                                String wolf = e instanceof com.example.animalfolklore.entity.RaijuEntity r ? (r.isWolf() ? "wolf" : "weasel") : "-";
                                w.printf("%s %.2f %.2f %.2f %.2f %.2f %.1f %s %s%n", id, e.getX(), e.getY(), e.getZ(), e.getBbWidth(), e.getBbHeight(), e.getYRot(), hp, wolf);
                                System.out.println("SMOKE fight " + name + " " + id + " hp " + hp + " " + wolf + " at " + e.blockPosition().toShortString());
                            }
                        }
                    } catch (Exception ex) { System.out.println("SMOKE fight shot failed " + ex); }
                    return 1;
                }))));
    }

    /** 상자 안 블록을 팔레트 + 번호로 적는다: 첫 줄 "minX minY minZ sx sy sz", 다음 "P id" 줄들, 그다음 "D" 와 x→z→y 순 번호들. */
    public static void dumpBlocks(ServerLevel level, BlockPos a, BlockPos b, String name) throws Exception {
        new File("sections").mkdirs();
        int sx = b.getX() - a.getX() + 1, sy = b.getY() - a.getY() + 1, sz = b.getZ() - a.getZ() + 1;
        java.util.Map<String, Integer> pal = new java.util.LinkedHashMap<>();
        int[] data = new int[sx * sy * sz];
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int i = 0;
        for (int y = 0; y < sy; y++) for (int z = 0; z < sz; z++) for (int x = 0; x < sx; x++) {
            BlockState st = level.getBlockState(p.set(a.getX() + x, a.getY() + y, a.getZ() + z));
            String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
            if (st.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS)) id += "|axis=" + st.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS).getSerializedName();
            if (st.is(com.example.animalfolklore.registry.ModBlocks.GIMMICK_PAD.get())) id += "_" + st.getValue(com.example.animalfolklore.arena.GimmickPadBlock.KIND).getSerializedName() + (st.getValue(com.example.animalfolklore.arena.GimmickPadBlock.GLOW) == 2 ? "_call" : "_off");
            data[i++] = pal.computeIfAbsent(id, k -> pal.size());
        }
        try (var w = new java.io.PrintWriter(new java.io.BufferedWriter(new java.io.FileWriter("sections/" + name + ".blocks")))) {
            w.println(a.getX() + " " + a.getY() + " " + a.getZ() + " " + sx + " " + sy + " " + sz);
            for (String k : pal.keySet()) w.println("P " + k);
            w.println("D");
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < data.length; k++) { sb.append(data[k]).append(k % 64 == 63 ? '\n' : ' '); }
            w.print(sb);
        }
    }

    private static int col(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        if (s.isAir()) return 0xF4F0EA;
        if (!s.getFluidState().isEmpty() && s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) return 0xFF6A00;
        int c = s.getMapColor(level, p).col;
        return c == 0 ? 0xFF00FF : c;
    }

    private static void dump(ServerLevel level, BlockPos c, int r, String name) throws Exception {
        int minY = level.getMinY(), maxY = Math.min(level.getMaxY(), c.getY() + 80);
        int lowY = Math.max(minY, c.getY() - 50), h = maxY - lowY + 1, w = 2 * r + 1, S = 3;
        new File("sections").mkdirs();
        BufferedImage ew = new BufferedImage(w * S, h * S, BufferedImage.TYPE_INT_RGB), ns = new BufferedImage(w * S, h * S, BufferedImage.TYPE_INT_RGB);
        BufferedImage floor = new BufferedImage(w * S, w * S, BufferedImage.TYPE_INT_RGB), top = new BufferedImage(w * S, w * S, BufferedImage.TYPE_INT_RGB);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int a = -r; a <= r; a++) {
            for (int y = lowY; y <= maxY; y++) {
                fill(ew, (a + r) * S, (maxY - y) * S, S, col(level, p.set(c.getX() + a, y, c.getZ())));
                fill(ns, (a + r) * S, (maxY - y) * S, S, col(level, p.set(c.getX(), y, c.getZ() + a)));
            }
            for (int b = -r; b <= r; b++) {
                int f = 0, t = 0;
                for (int y = c.getY() + 27; y >= c.getY(); y--) { int k = col(level, p.set(c.getX() + a, y, c.getZ() + b)); if (k != 0xF4F0EA) { f = k; break; } }
                for (int y = maxY; y >= c.getY(); y--) { int k = col(level, p.set(c.getX() + a, y, c.getZ() + b)); if (k != 0xF4F0EA) { t = k; break; } }
                fill(floor, (a + r) * S, (b + r) * S, S, f);
                fill(top, (a + r) * S, (b + r) * S, S, t);
            }
        }
        ImageIO.write(ew, "png", new File("sections/" + name + "_side_ew.png"));
        ImageIO.write(ns, "png", new File("sections/" + name + "_side_ns.png"));
        ImageIO.write(floor, "png", new File("sections/" + name + "_floor.png"));
        ImageIO.write(top, "png", new File("sections/" + name + "_top.png"));
    }

    private static void fill(BufferedImage img, int x, int y, int s, int rgb) {
        for (int i = 0; i < s; i++) for (int j = 0; j < s; j++) img.setRGB(x + i, y + j, rgb);
    }
}
