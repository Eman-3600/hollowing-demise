package net.eman3600.hdemise.networking.c2s;

import io.netty.buffer.ByteBuf;
import net.eman3600.hdemise.cardinal_components.SoulComponent;
import net.eman3600.hdemise.init.custom.ModSoulTypes;
import net.eman3600.hdemise.init.entity.ModStatusEffects;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import static net.eman3600.hdemise.HDemise.MODID;

public record GhostPayload(boolean beginning) implements CustomPayload {

    public static final Identifier ID = Identifier.of(MODID, "ghost");
    public static final Id<GhostPayload> TYPE = new Id<>(ID);
    public static final PacketCodec<ByteBuf, GhostPayload> CODEC = new PacketCodec<>() {
        @Override
        public GhostPayload decode(ByteBuf buf) {
            return new GhostPayload(buf.readBoolean());
        }

        @Override
        public void encode(ByteBuf buf, GhostPayload value) {
            buf.writeBoolean(value.beginning);
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    public static void receive(GhostPayload payload, ServerPlayNetworking.Context context) {
        SoulComponent sc = SoulComponent.of(context.player());

        if (sc != null && !context.player().isSpectator()) {
            if (payload.beginning) {
                if (context.player().hasStatusEffect(ModStatusEffects.DAZED)) {
                    return;
                }
                if (!sc.isVanishing() && (sc.canVanish() || sc.isGhost())) {
                    sc.setVanishing(true);
                } else if (sc.getSoulType().canVanish() && context.player().hasStatusEffect(ModStatusEffects.CHAINED) && !sc.isVanishing()) {
                    sc.warnSoul();
                }

                if (sc.getSoulType() == ModSoulTypes.CONSTRUCT) {
                    if (sc.isJetJammed()) {
                        sc.warnSoul();
                    } else {
                        sc.enableJet(!sc.isJetEnabled());
                    }
                }

                if (sc.getSoulType() == ModSoulTypes.REVENANT && context.player().hasStatusEffect(ModStatusEffects.RAGE) && sc.isLungeAvailable()) {
                    sc.lunge();
                }

                if (sc.getSoulType() == ModSoulTypes.ENDER) {
                    sc.tryEnderWarp();
                }
            } else if (sc.isVanishing()) {
                sc.setVanishing(false);
            }
        }
    }
}
