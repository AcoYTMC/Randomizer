package net.acoyt.randomizer.impl;

import net.acoyt.randomizer.impl.command.RandomizeCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

/**
 * @author AcoYT
 */
public class Randomizer implements ModInitializer {
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register(RandomizeCommand::register);
	}
}
