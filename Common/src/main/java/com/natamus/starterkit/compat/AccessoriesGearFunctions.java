package com.natamus.starterkit.compat;

import com.natamus.collective.functions.GearFunctions;
import com.natamus.collective.functions.ItemFunctions;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class AccessoriesGearFunctions {
	private static final String ACCESSORIES_KEY_PREFIX = "accessories[";
	private static final String ACCESSORIES_KEY_SEPARATOR = "][";
	private static final String SANITIZED_APOSTROPHE = "\u00E2\u20AC\u00B5";

	public static String appendPlayerAccessoriesToGearString(Player player, String gearString) {
		AccessoriesCapability capability = AccessoriesCapability.get(player);
		if (capability == null) {
			return gearString;
		}

		StringBuilder gearStringBuilder = new StringBuilder(gearString);
		List<String> slotNames = new ArrayList<>(capability.getContainers().keySet());
		Collections.sort(slotNames);

		for (String slotName : slotNames) {
			AccessoriesContainer container = capability.getContainers().get(slotName);
			if (container == null) {
				continue;
			}

			for (int i = 0; i < container.getSize(); i++) {
				ItemStack itemStack = container.getAccessories().getItem(i);
				String nbtString = "";
				if (!itemStack.isEmpty()) {
					nbtString = getFormattedNBTStringFromItemStack(player, itemStack);
				}

				if (!gearStringBuilder.isEmpty()) {
					gearStringBuilder.append(System.lineSeparator());
				}

				gearStringBuilder.append("'").append(getAccessoriesKey(slotName, i)).append("' : '").append(nbtString).append("',");
			}
		}

		return gearStringBuilder.toString();
	}

	public static void setPlayerAccessoriesFromGearString(Player player, String gearString) {
		AccessoriesCapability capability = AccessoriesCapability.get(player);
		if (capability == null) {
			return;
		}

		HashMap<String, ItemStack> gearStringMap = GearFunctions.getHashMapFromGearString(player.level(), gearString);
		boolean containsAccessories = false;

		for (String key : gearStringMap.keySet()) {
			if (parseAccessoriesKey(key) != null) {
				containsAccessories = true;
				break;
			}
		}

		if (!containsAccessories) {
			return;
		}

		clearAccessories(capability);

		for (String key : gearStringMap.keySet()) {
			AccessoriesSlotData slotData = parseAccessoriesKey(key);
			if (slotData == null) {
				continue;
			}

			AccessoriesContainer container = capability.getContainers().get(slotData.slotName);
			if (container == null || slotData.index < 0 || slotData.index >= container.getSize()) {
				continue;
			}

			ItemStack itemStack = gearStringMap.get(key);
			if (itemStack == null) {
				continue;
			}

			container.getAccessories().setItem(slotData.index, itemStack.copy());
		}
	}

	public static void addCurrentAccessories(Player player, List<ItemStack> itemStacks) {
		AccessoriesCapability capability = AccessoriesCapability.get(player);
		if (capability == null) {
			return;
		}

		for (AccessoriesContainer container : capability.getContainers().values()) {
			if (container == null) {
				continue;
			}

			for (int i = 0; i < container.getSize(); i++) {
				ItemStack itemStack = container.getAccessories().getItem(i);
				if (!itemStack.isEmpty()) {
					itemStacks.add(itemStack.copy());
				}
			}
		}
	}

	private static void clearAccessories(AccessoriesCapability capability) {
		for (AccessoriesContainer container : capability.getContainers().values()) {
			if (container == null) {
				continue;
			}

			for (int i = 0; i < container.getSize(); i++) {
				container.getAccessories().setItem(i, ItemStack.EMPTY.copy());
			}
		}
	}

	private static String getAccessoriesKey(String slotName, int index) {
		return ACCESSORIES_KEY_PREFIX + slotName + ACCESSORIES_KEY_SEPARATOR + index + "]";
	}

	private static AccessoriesSlotData parseAccessoriesKey(String key) {
		if (!key.startsWith(ACCESSORIES_KEY_PREFIX) || !key.endsWith("]")) {
			return null;
		}

		int separatorIndex = key.lastIndexOf(ACCESSORIES_KEY_SEPARATOR);
		if (separatorIndex <= ACCESSORIES_KEY_PREFIX.length()) {
			return null;
		}

		String slotName = key.substring(ACCESSORIES_KEY_PREFIX.length(), separatorIndex);
		String rawIndex = key.substring(separatorIndex + ACCESSORIES_KEY_SEPARATOR.length(), key.length() - 1);

		try {
			return new AccessoriesSlotData(slotName, Integer.parseInt(rawIndex));
		}
		catch (NumberFormatException ignored) {
			return null;
		}
	}

	private static String getFormattedNBTStringFromItemStack(Player player, ItemStack itemStack) {
		String nbtString = ItemFunctions.getNBTStringFromItemStack(player.level(), itemStack);
		return nbtString.replaceAll("[\\r\\n]", "|n").replace("'", SANITIZED_APOSTROPHE);
	}

	private static class AccessoriesSlotData {
		private final String slotName;
		private final int index;

		private AccessoriesSlotData(String slotName, int index) {
			this.slotName = slotName;
			this.index = index;
		}
	}
}
