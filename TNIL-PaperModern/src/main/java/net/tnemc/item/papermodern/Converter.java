package net.tnemc.item.papermodern;
/*
 * The New Item Library
 * Copyright (C) 2022 - 2026 Daniel "creatorfromhell" Vidmar
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */

import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.key.Key;
import net.tnemc.item.component.helper.effect.ApplyEffectsComponentEffect;
import net.tnemc.item.component.helper.effect.ComponentEffect;
import net.tnemc.item.component.helper.effect.EffectInstance;
import net.tnemc.item.component.helper.effect.PlaySoundComponentEffect;
import net.tnemc.item.component.helper.effect.RemoveEffectsComponentEffect;
import net.tnemc.item.component.helper.effect.TeleportRandomlyComponentEffect;
import net.tnemc.item.platform.ItemPlatform;
import net.tnemc.item.platform.conversion.PlatformConverter;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;

/**
 * Converter
 *
 * @author creatorfromhell
 * @since 0.2.0.0
 */
public class Converter {

  private final PlatformConverter converter;
  private final ItemPlatform platform;

  public Converter(final PlatformConverter converter, final ItemPlatform platform) {
    this.converter = converter;
    this.platform = platform;
  }

  public void init() {

    converter.registerConversion(String.class, Sound.class, key->{
      final NamespacedKey keyObject = NamespacedKey.fromString(key.toLowerCase(Locale.ROOT));
      if (keyObject != null) {

        return RegistryAccess.registryAccess().getRegistry(RegistryKey.SOUND_EVENT).getOrThrow(keyObject);
      }
      return null;
    });

    converter.registerConversion(Key.class, Sound.class, key->RegistryAccess.registryAccess().getRegistry(RegistryKey.SOUND_EVENT).getOrThrow(key));

    converter.registerConversion(Sound.class, Key.class, sound->sound.key());

    converter.registerConversion(ComponentEffect.class, ConsumeEffect.class, effect->{

      if(effect instanceof final ApplyEffectsComponentEffect apply) {
        return ConsumeEffect.applyStatusEffects(apply.getEffects().stream()
                                                        .map(effectInstance->platform.converter().convert(effectInstance, PotionEffect.class))
                                                        .toList(), apply.probability());
      }

      if(effect instanceof final RemoveEffectsComponentEffect remove) {
        if(!remove.removeAll()) {
          return ConsumeEffect.removeEffects(RegistrySet.keySet(RegistryKey.MOB_EFFECT,
                                                                remove.getEffectIds().stream()
                                                                        .map(id->TypedKey.create(RegistryKey.MOB_EFFECT,
                                                                                                 platform.converter().convert(id, PotionEffectType.class).getKey()))
                                                                        .toList()));
        }
        return ConsumeEffect.clearAllStatusEffects();
      }

      if(effect instanceof final PlaySoundComponentEffect sound) {

        final NamespacedKey key = NamespacedKey.fromString(sound.sound().toLowerCase(Locale.ROOT));
        Sound soundObject = null;
        if(key != null) {

          soundObject = RegistryAccess.registryAccess().getRegistry(RegistryKey.SOUND_EVENT).getOrThrow(key);
        }
        return ConsumeEffect.playSoundConsumeEffect(soundObject);
      }

      if(effect instanceof final TeleportRandomlyComponentEffect teleport) {
        return ConsumeEffect.teleportRandomlyEffect(teleport.getDiameter());
      }

      return null;
    });

    converter.registerConversion(ConsumeEffect.class, ComponentEffect.class, effect->{

      if(effect instanceof final ConsumeEffect.ApplyStatusEffects apply) {
        final ApplyEffectsComponentEffect tnil = new ApplyEffectsComponentEffect();
        tnil.probability(apply.probability());
        tnil.getEffects().addAll(apply.effects().stream()
                                         .map(effectInstance->platform.converter().convert(effectInstance, EffectInstance.class))
                                         .toList());
        return tnil;
      }

      if(effect instanceof final ConsumeEffect.RemoveStatusEffects remove) {
        final RemoveEffectsComponentEffect tnil = new RemoveEffectsComponentEffect();
        remove.removeEffects().forEach(type->{

          final PotionEffectType effectType = RegistryAccess.registryAccess().getRegistry(RegistryKey.MOB_EFFECT).get(type);
          if(effectType != null) {
            tnil.getEffectIds().add(platform.converter().convert(effectType, String.class));
          }
        });
        return tnil;
      }

      if(effect instanceof final ConsumeEffect.ClearAllStatusEffects clear) {
        return new RemoveEffectsComponentEffect();
      }

      if(effect instanceof final ConsumeEffect.PlaySound sound) {
        final PlaySoundComponentEffect tnil = new PlaySoundComponentEffect();

        tnil.sound(sound.sound().key().asString());
        return tnil;
      }

      if(effect instanceof final ConsumeEffect.TeleportRandomly teleport) {
        final TeleportRandomlyComponentEffect tnil = new TeleportRandomlyComponentEffect();
        tnil.setDiameter(teleport.diameter());
        return tnil;
      }

      return null;
    });
  }
}