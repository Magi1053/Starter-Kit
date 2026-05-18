package com.natamus.starterkit.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AccessoriesCompat {
	private static final String ACCESSORIES_CAPABILITY_CLASS = "io.wispforest.accessories.api.AccessoriesCapability";
	private static final String ACCESSORIES_GEAR_LINE_PREFIX = "'accessories[";

	private static Boolean accessoriesAvailable = null;

	public static String stripAccessoriesFromGearString(String gearString) {
		StringBuilder strippedGearString = new StringBuilder();

		for (String line : gearString.split("\\R")) {
			if (line.stripLeading().startsWith(ACCESSORIES_GEAR_LINE_PREFIX)) {
				continue;
			}

			if (!strippedGearString.isEmpty()) {
				strippedGearString.append(System.lineSeparator());
			}

			strippedGearString.append(line);
		}

		return strippedGearString.toString();
	}

	public static String appendPlayerAccessoriesToGearString(Player player, String gearString) {
		if (!isAccessoriesAvailable()) {
			return gearString;
		}

		try {
			return AccessoriesGearFunctions.appendPlayerAccessoriesToGearString(player, gearString);
		}
		catch (LinkageError ignored) {
			accessoriesAvailable = false;
			return gearString;
		}
	}

	public static void setPlayerAccessoriesFromGearString(Player player, String gearString) {
		if (!isAccessoriesAvailable()) {
			return;
		}

		try {
			AccessoriesGearFunctions.setPlayerAccessoriesFromGearString(player, gearString);
		}
		catch (LinkageError ignored) {
			accessoriesAvailable = false;
		}
	}

	public static void addCurrentAccessories(Player player, List<ItemStack> itemStacks) {
		if (!isAccessoriesAvailable()) {
			return;
		}

		try {
			AccessoriesGearFunctions.addCurrentAccessories(player, itemStacks);
		}
		catch (LinkageError ignored) {
			accessoriesAvailable = false;
		}
	}

	private static boolean isAccessoriesAvailable() {
		if (accessoriesAvailable != null) {
			return accessoriesAvailable;
		}

		try {
			Class.forName(ACCESSORIES_CAPABILITY_CLASS, false, AccessoriesCompat.class.getClassLoader());
			accessoriesAvailable = true;
		}
		catch (ClassNotFoundException ignored) {
			accessoriesAvailable = false;
		}

		return accessoriesAvailable;
	}
}
