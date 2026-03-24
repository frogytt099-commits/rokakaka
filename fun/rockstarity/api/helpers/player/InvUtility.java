package fun.rockstarity.api.helpers.player;

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import fun.rockstarity.api.IAccess;
import fun.rockstarity.api.events.Event;
import fun.rockstarity.api.events.list.game.packet.EventReceivePacket;
import fun.rockstarity.api.events.list.game.packet.EventSendPacket;
import fun.rockstarity.api.events.list.player.EventUpdate;
import fun.rockstarity.api.helpers.game.Chat;
import fun.rockstarity.api.helpers.game.Server;
import fun.rockstarity.api.helpers.math.TimerUtility;
import fun.rockstarity.client.modules.player.InvUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.UtilityClass;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.play.client.CAnimateHandPacket;
import net.minecraft.network.play.client.CClickWindowPacket;
import net.minecraft.network.play.client.CHeldItemChangePacket;
import net.minecraft.network.play.client.CPlayerTryUseItemPacket;
import net.minecraft.network.play.server.SHeldItemChangePacket;
import net.minecraft.network.play.server.SSetSlotPacket;
import net.minecraft.util.Hand;
import net.minecraftforge.gradle.userdev.util.DummyTaskExecutionHistory;

/**
 * @author ConeTin
 * @since 3 июн. 2024 г.
 */

@UtilityClass
public class InvUtility implements IAccess {
	private Task current;
	private final TimerUtility timer = new TimerUtility();
	
	public void use(Item item) {
		use(item, Server.isHW());
	}
	
	public void use(Item item, boolean smooth) {
		int slot = Inventory.findItemNoChanges(44, item);
		
		if (slot == -1 || mc.currentScreen != null) return;
		
		if (mc.player.getHeldItemOffhand().getItem() == item) {
			mc.player.connection.sendPacket(new CPlayerTryUseItemPacket(Hand.OFF_HAND));
			return;
		}
		
		boolean inHotbar = slot <= 8;
		
		if (smooth) {
			current = new Task(slot);
 		} else {
 			if (inHotbar) {
 				mc.player.connection.sendPacket(new CHeldItemChangePacket(slot));
 				mc.player.connection.sendPacket(new CPlayerTryUseItemPacket(Hand.MAIN_HAND));
 				mc.player.connection.sendPacket(new CHeldItemChangePacket(mc.player.inventory.currentItem));
 			} else {
 				mc.playerController.pickItem(slot);
 				mc.player.connection.sendPacket(new CPlayerTryUseItemPacket(Hand.MAIN_HAND));
 				mc.playerController.pickItem(slot);
 				timer.reset();
 			}
 		}
	}
	
	public void onEvent(Event event) {
		if (event instanceof EventReceivePacket e) {
			if (e.getPacket() instanceof SHeldItemChangePacket packet && !timer.passed(500)) {
				//mc.playerController.pickItem(lastSlot);
				//mc.playerController.currentPlayerItem = packet.getHeldItemHotbarIndex();
				mc.player.connection.sendPacket(new CHeldItemChangePacket(mc.player.inventory.currentItem % 8 + 1));
				mc.player.connection.sendPacket(new CHeldItemChangePacket(mc.player.inventory.currentItem));
    			e.cancel();
			}
		}
		
		if (event instanceof EventUpdate && current != null) {
			current.stage++;
			
			if (current.slot < 9) {
				switch (current.stage) {
				case 1:
					mc.player.connection.sendPacket(new CHeldItemChangePacket(current.slot));
					break;
				case 2:
					mc.player.connection.sendPacket(new CPlayerTryUseItemPacket(Hand.MAIN_HAND));
					break;
				case 3:
	 				mc.player.connection.sendPacket(new CHeldItemChangePacket(mc.player.inventory.currentItem));
					break;
				}
			} else {
				switch (current.stage) {
				case 1:
				case 3:
	 				mc.playerController.pickItem(current.slot);
					break;
				case 2:
					mc.player.connection.sendPacket(new CPlayerTryUseItemPacket(Hand.MAIN_HAND));
					break;
				}
			}
			
			if (current.stage > 3) current = null;
		}
	}
	
	@RequiredArgsConstructor
	class Task {
		final int slot;
		int stage;
	}
}