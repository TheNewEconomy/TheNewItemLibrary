package net.tnemc.item.papermodern.impl;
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

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.tnemc.item.component.impl.BreakSoundComponent;
import net.tnemc.item.paper.PaperItemStack;
import net.tnemc.item.paper.platform.PaperItemPlatform;
import net.tnemc.item.providers.VersionUtil;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

/**
 * PaperBreakSoundComponent
 *
 * @author creatorfromhell
 * @since 0.2.0.0
 */
public class PaperBreakSoundComponent extends BreakSoundComponent<PaperItemStack, ItemStack> {

  public PaperBreakSoundComponent() {

  }

  public PaperBreakSoundComponent(final String sound) {

    super(sound);
  }

  @Override
  public boolean enabled(final String version) {

    return VersionUtil.isOneTwentyOneFive(version);
  }

  @Override
  public boolean appliesTo(final ItemStack item) {

    return true;
  }

  @Override
  public ItemStack apply(final PaperItemStack serialized, final ItemStack item) {

    final Optional<PaperBreakSoundComponent> componentOptional = serialized.component(identifier());
    if(componentOptional.isEmpty()) {
      return item;
    }

    item.setData(DataComponentTypes.BREAK_SOUND, PaperItemPlatform.instance().converter().convert(componentOptional.get().sound, org.bukkit.Sound.class));
    return item;
  }

  @Override
  public PaperItemStack serialize(final ItemStack item, final PaperItemStack serialized) {

    final Key sound = item.getData(DataComponentTypes.BREAK_SOUND).key();
    if(sound == null) {
      return serialized;
    }

    final PaperBreakSoundComponent component = (serialized.paperComponent(identifier()) instanceof final BreakSoundComponent<?, ?> getComponent)?
                                               (PaperBreakSoundComponent)getComponent : new PaperBreakSoundComponent();

    component.sound(sound.asString());

    serialized.applyComponent(component);
    return serialized;
  }
}