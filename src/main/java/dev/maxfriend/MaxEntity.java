package dev.maxfriend;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

public class MaxEntity extends PathAwareEntity {
    private int points = 3;
    private int mask = 0;
    private int timer = 0;

    public MaxEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        setPersistent();
        setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
    }

    public boolean has(Skill s) { return (mask & (1 << s.ordinal())) != 0; }

    public void say(PlayerEntity player, String text) {
        player.sendMessage(Text.literal("§6Макс:§r " + text), false);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.add(2, new FollowGoal());
        goalSelector.add(3, new MoonGoal());
        goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        goalSelector.add(5, new LookAroundGoal(this));
        targetSelector.add(1, new ActiveTargetGoal<>(this, HostileEntity.class, 10, true, false,
                e -> !(e instanceof CreeperEntity)) {
            @Override public boolean canStart() { return has(Skill.FIGHT) && super.canStart(); }
        });
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (getWorld().isClient) return ActionResult.SUCCESS;
        ItemStack held = player.getStackInHand(hand);
        if (held.isEmpty()) {
            openMenu((ServerPlayerEntity) player);
        } else if (held.isIn(ItemTags.LOGS)) {
            if (has(Skill.CRAFT)) {
                Item planks = planksFor(held.getItem());
                held.decrementUnlessCreative(1, player);
                toss(new ItemStack(planks, 4), player);
                say(player, "Готово, держи доски.");
            } else say(player, "Бревно... а что с ним делать? Научи меня крафту.");
        } else if (held.getItem() instanceof ToolItem tool) {
            boolean sword = held.isIn(ItemTags.SWORDS);
            boolean knows = sword ? has(Skill.FIGHT)
                    : has(tool.getMaterial() == ToolMaterials.WOOD ? Skill.WOOD : Skill.BETTER);
            ItemStack gift = held.copyWithCount(1);
            held.decrementUnlessCreative(1, player);
            if (knows) {
                if (!getMainHandStack().isEmpty()) toss(getMainHandStack().copy(), player);
                equipStack(EquipmentSlot.MAINHAND, gift);
                say(player, "Спасибо! Теперь это моё.");
            } else {
                say(player, sword ? "Это меч? Я не умею с ним пользоваться, держи обратно."
                        : "Я пока не умею этим пользоваться, держи обратно.");
                toss(gift, player);
            }
        } else say(player, "Мяу? Нажми на меня пустой рукой.");
        return ActionResult.SUCCESS;
    }

    private static Item planksFor(Item log) {
        String name = net.minecraft.registry.Registries.ITEM.getId(log).getPath()
                .replace("stripped_", "").replaceAll("_(log|wood|stem|hyphae)$", "");
        Item planks = net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(name + "_planks"));
        return planks == Items.AIR ? Items.OAK_PLANKS : planks;
    }

    private void toss(ItemStack stack, PlayerEntity player) {
        ItemEntity item = new ItemEntity(getWorld(), getX(), getEyeY() - 0.3, getZ(), stack);
        Vec3d dir = player.getPos().subtract(getPos()).normalize().multiply(0.3);
        item.setVelocity(dir.x, 0.25, dir.z);
        item.setPickupDelay(10);
        getWorld().spawnEntity(item);
        swingHand(Hand.MAIN_HAND);
    }

    private void openMenu(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new Net.Open(getId(), points, mask));
    }

    public void learn(int index, ServerPlayerEntity player) {
        if (index < 0 || index >= Skill.values().length) return;
        Skill s = Skill.values()[index];
        if (has(s) || points < 1 || (s.parent >= 0 && !has(Skill.values()[s.parent]))) return;
        points--;
        mask |= 1 << index;
        applyStrength();
        say(player, "Я научился: " + s.title + "!");
        openMenu(player);
    }

    private void applyStrength() {
        getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(has(Skill.STRONG) ? 5 : 2);
    }

    @Override
    public void tickMovement() {
        tickHandSwing();
        super.tickMovement();
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (++timer % 2400 == 0) points++;
        if (timer % 60 == 0 && has(Skill.MINE) && getMainHandStack().isIn(ItemTags.PICKAXES)) mineNearby();
        if (timer % 100 == 0) heal(1);
    }

    private void mineNearby() {
        for (BlockPos pos : BlockPos.iterateOutwards(getBlockPos().up(), 3, 2, 3)) {
            BlockState state = getWorld().getBlockState(pos);
            if (!state.isIn(BlockTags.COAL_ORES) && !state.isIn(BlockTags.IRON_ORES)) continue;
            if (!getMainHandStack().isSuitableFor(state)) continue;
            for (Direction d : Direction.values()) {
                if (getWorld().getBlockState(pos.offset(d)).isAir()) {
                    getLookControl().lookAt(Vec3d.ofCenter(pos));
                    swingHand(Hand.MAIN_HAND);
                    getWorld().breakBlock(pos, true, this);
                    return;
                }
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Points", points);
        nbt.putInt("Skills", mask);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Points")) points = nbt.getInt("Points");
        mask = nbt.getInt("Skills");
        applyStrength();
    }

    private class FollowGoal extends Goal {
        private PlayerEntity player;
        FollowGoal() { setControls(EnumSet.of(Control.MOVE)); }
        @Override public boolean canStart() {
            player = getWorld().getClosestPlayer(MaxEntity.this, 128);
            return player != null && !player.isSpectator() && squaredDistanceTo(player) > 16;
        }
        @Override public boolean shouldContinue() {
            return player.isAlive() && squaredDistanceTo(player) > 6;
        }
        @Override public void tick() {
            if (squaredDistanceTo(player) > 576 && player.isOnGround())
                refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), getYaw(), getPitch());
            else if (age % 10 == 0 || getNavigation().isIdle())
                getNavigation().startMovingTo(player, 1.15);
        }
        @Override public void stop() { getNavigation().stop(); }
    }

    private class MoonGoal extends Goal {
        MoonGoal() { setControls(EnumSet.of(Control.LOOK)); }
        @Override public boolean canStart() {
            return getTarget() == null && getWorld().isNight() && !getWorld().isRaining()
                    && getWorld().isSkyVisible(getBlockPos().up());
        }
        @Override public void tick() {
            float a = getWorld().getSkyAngleRadians(1f);
            getLookControl().lookAt(getX() + MathHelper.sin(a) * 20,
                    getEyeY() - MathHelper.cos(a) * 20, getZ());
        }
    }
}
