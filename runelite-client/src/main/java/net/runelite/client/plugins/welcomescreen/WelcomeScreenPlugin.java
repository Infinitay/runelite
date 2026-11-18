/*
 * Copyright (c) 2026, Infinity <https://github.com/Infinitay>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package net.runelite.client.plugins.welcomescreen;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.events.ScriptCallbackEvent;
import net.runelite.api.gameval.VarClientID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
	name = "Welcome Screen",
	description = "Provides enhancements to the welcome screen",
	tags = {"welcome screen", "membership", "credit", "subscription", "recurring"}
)
public class WelcomeScreenPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private WelcomeScreenConfig config;

	@Provides
	WelcomeScreenConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(WelcomeScreenConfig.class);
	}

	@Subscribe
	public void onScriptCallbackEvent(ScriptCallbackEvent event)
	{
		// From the cs2 script 2216 - proc,welcome_screen_credit
		if (event.getEventName().equals("welcomeScreenRecurringMembership"))
		{
			// Fetches the current stack data at the point of the callback so that we can modify it
			int[] intStack = client.getIntStack();
			int size = client.getIntStackSize();
			// Modify the value at the top of the stack, right before the callback -> In this case, it'll be modifying the value of %recurring_membership
			// if (%recurring_membership = true)
			boolean hasRecurringMembership = intStack[size - 1] == 1;
			switch (this.config.membershipDisplayMode())
			{
				case DAYS_REMAINING:
					hasRecurringMembership = false;
					break;
				case ACTIVE:
					// Still have to check if the player has membership or not
					hasRecurringMembership = this.client.getVarcIntValue(VarClientID.PLAYERMEMBER) == 1;
					break;
				default:
					break;
			}
			intStack[size - 1] = hasRecurringMembership ? 1 : 0;
		}
	}
}
