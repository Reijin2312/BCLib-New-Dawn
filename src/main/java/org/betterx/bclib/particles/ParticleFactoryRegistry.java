package org.betterx.bclib.particles;

import org.betterx.bclib.BCLib;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * NeoForge particle factory registry helper.
 */
@EventBusSubscriber(modid = BCLib.MOD_ID, value = Dist.CLIENT)
public final class ParticleFactoryRegistry {
    public interface PendingParticleFactory<T extends ParticleOptions> {
        ParticleProvider<T> create(SpriteSet sprites);
    }

    private static final ParticleFactoryRegistry INSTANCE = new ParticleFactoryRegistry();
    private final Map<ParticleType<?>, PendingParticleFactory<?>> factories = new IdentityHashMap<>();

    private ParticleFactoryRegistry() {
    }

    public static ParticleFactoryRegistry getInstance() {
        return INSTANCE;
    }

    public <T extends ParticleOptions> void register(ParticleType<T> type, PendingParticleFactory<T> factory) {
        factories.put(type, factory);
    }

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterEvent event) {
        if (event.getRegistryKey().equals(ClientRegistries.PARTICLE_PROVIDER)) {
            INSTANCE.factories.forEach((type, factory) -> registerFactory(event, type, factory));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends ParticleOptions> void registerFactory(
            RegisterEvent event,
            ParticleType<T> type,
            PendingParticleFactory<?> factory
    ) {
        registerSpriteSet(event, type, (PendingParticleFactory<T>) factory);
    }

    public static <T extends ParticleOptions> void registerSpriteSet(
            RegisterEvent event,
            ParticleType<T> type,
            PendingParticleFactory<T> factory
    ) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type),
                () -> ParticleResources.instantiateSpriteParticleRegistration(type, factory::create));
    }
}
