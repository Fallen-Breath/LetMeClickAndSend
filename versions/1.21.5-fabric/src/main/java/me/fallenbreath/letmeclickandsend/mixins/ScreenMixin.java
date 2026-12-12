/*
 * This file is part of the Let Me Click And Send project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2025  Fallen_Breath and contributors
 *
 * Let Me Click And Send is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Let Me Click And Send is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Let Me Click And Send.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.letmeclickandsend.mixins;

import me.fallenbreath.letmeclickandsend.LmcasConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 *           mc >= 1.21.11: subproject 1.21.11-fabric
 * 1.21.5 <= mc <  1.21.11: subproject 1.21.5-fabric                 <--------
 *           mc <  1.21.5:  subproject 1.19.2-fabric (main project)
 */
@Mixin(Screen.class)
public abstract class ScreenMixin
{
	@Redirect(
			method = "handleComponentClicked",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;sendUnsignedCommand(Ljava/lang/String;)Z"
			),
			require = 1,
			allow = 1
	)
	private boolean justSendTheChat$letmeclickandsend(ClientPacketListener instance, String command, Style style)
	{
		if (style.getClickEvent() instanceof ClickEvent.RunCommand runCommand)
		{
			String originalCommand = runCommand.command();
			if (LmcasConfig.getInstance().getSendChatPattern().matcher(originalCommand).matches())
			{
				instance.sendChat(originalCommand);
				return true;
			}
		}

		return instance.sendUnsignedCommand(command);
	}
}
