package net.minecraft.client.gui.screen.inventory;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import org.lwjgl.glfw.GLFW;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;

import fun.rockstarity.api.helpers.game.ItemUtility;
import fun.rockstarity.api.helpers.game.Server;
import fun.rockstarity.api.helpers.math.TimerUtility;
import fun.rockstarity.api.helpers.render.Render;
import fun.rockstarity.api.render.animation.Animation;
import fun.rockstarity.api.render.animation.Easing;
import fun.rockstarity.api.render.color.FixColor;
import fun.rockstarity.api.render.shaders.list.Round;
import fun.rockstarity.api.render.ui.rect.Rect;
import fun.rockstarity.client.modules.other.AuctionUtils;
import fun.rockstarity.client.modules.other.AutoBuy;
import fun.rockstarity.client.modules.player.InvUtils;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.IHasContainer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.util.InputMappings;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SkullItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.item.SwordItem;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

public abstract class ContainerScreen<T extends Container> extends Screen implements IHasContainer<T>
{
	@Getter
	private ItemStack cheapest;
    /** The location of the inventory background texture */
    public static final ResourceLocation INVENTORY_BACKGROUND = new ResourceLocation("textures/gui/container/inventory.png");

    /** The X size of the inventory window in pixels. */
    public int xSize = 176;

    /** The Y size of the inventory window in pixels. */
    public int ySize = 166;
    protected int titleX;
    protected int titleY;
    protected int playerInventoryTitleX;
    protected int playerInventoryTitleY;

    /** A list of the players inventory slots */
    protected final T container;
    protected final PlayerInventory playerInventory;
    @Nullable

    /** Holds the slot currently hovered */
    protected Slot hoveredSlot;
    @Nullable

    /** Used when touchscreen is enabled */
    private Slot clickedSlot;
    @Nullable
    private Slot returningStackDestSlot;
    @Nullable
    private Slot currentDragTargetSlot;
    @Nullable
    private Slot lastClickSlot;

    /**
     * Starting X position for the Gui. Inconsistent use for Gui backgrounds.
     */
    public int guiLeft;

    /**
     * Starting Y position for the Gui. Inconsistent use for Gui backgrounds.
     */
    public int guiTop;

    /** Used when touchscreen is enabled. */
    private boolean isRightMouseClick;

    /** Used when touchscreen is enabled */
    private ItemStack draggedStack = ItemStack.EMPTY;
    private int touchUpX;
    private int touchUpY;
    private long returningStackTime;

    /** Used when touchscreen is enabled */
    private ItemStack returningStack = ItemStack.EMPTY;
    private long dragItemDropDelay;
    protected final Set<Slot> dragSplittingSlots = Sets.newHashSet();
    protected boolean dragSplitting;
    private int dragSplittingLimit;
    private int dragSplittingButton;
    private boolean ignoreMouseUp;
    private int dragSplittingRemnant;
    private long lastClickTime;
    private int lastClickButton;
    private boolean doubleClick;
    private ItemStack shiftClickedSlot = ItemStack.EMPTY;
    //ItemScroller
    private final TimerUtility counter = new TimerUtility();
    private boolean isButtonDown;
    private Slot processedSlot = null;
    
    
    private Button move, steal;
    
    private final Map<ItemStack, Integer> prices = new HashMap<>();
    protected final Animation showAnim = new Animation().setEasing(Easing.BOTH_SINE).setSpeed(100);
    private float mouseX, mouseY;
    
    public ContainerScreen(T screenContainer, PlayerInventory inv, ITextComponent titleIn)
    {
        super(titleIn);
        this.container = screenContainer;
        this.playerInventory = inv;
        this.ignoreMouseUp = true;
        this.titleX = 8;
        this.titleY = 6;
        this.playerInventoryTitleX = 8;
        this.playerInventoryTitleY = this.ySize - 94;
    }

    protected void init()
    {
        super.init();
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;
        
    	int size = 100;
    	this.showAnim.setForward(true);
        if(!rock.isPanic() && !(mc.currentScreen instanceof InventoryScreen) && !(mc.currentScreen instanceof CreativeScreen)) {
        	if (rock.isDebugging() && (title.getString().contains("Аукционы") || title.getString().contains("Поиск"))) {
        		this.move = this.addButton(new Button(this.width / 2 - size / 2, this.guiTop - 26, size, 20, new TranslationTextComponent((rock.getModules().get(AutoBuy.class) != null && rock.getModules().get(AutoBuy.class).get() ? "Выключить" : "Включить") + " AutoBuy"), (button) -> {
        			rock.getModules().get(AutoBuy.class).toggle();
        			mc.displayGuiScreen(this);
                }));
        	} else {
        		this.move = this.addButton(new Button(this.width / 2 - size / 2, this.guiTop - 26, size, 20, new TranslationTextComponent("Сложить"), (button) -> {
                    moveItems();
                }));

                this.steal = this.addButton(new Button(this.width / 2 - size / 2, this.guiTop - 54, size, 20, new TranslationTextComponent("Выложить"), (button) -> {
                    stealItems();
                }));
        	}
        }
    }

    
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks)
    {
        int i = this.guiLeft;
        int j = this.guiTop;
        if (this.steal != null) this.steal.active =!stealIsEmpty();
        if (this.move != null) this.move.active =!moveIsEmpty();
        this.drawGuiContainerBackgroundLayer(matrixStack, partialTicks, mouseX, mouseY);
        //Render.scale(sr.getScaledWidth() / 2.0f, sr.getScaledHeight() / 2.0f, this.showAnim.get());
        RenderSystem.disableRescaleNormal();
        RenderSystem.disableDepthTest();
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        RenderSystem.pushMatrix();
        RenderSystem.translatef((float)i, (float)j, 0.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableRescaleNormal();
        this.hoveredSlot = null;
        int k = 240;
        int l = 240;
        RenderSystem.glMultiTexCoord2f(33986, 240.0F, 240.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        HashMap<ItemStack, Integer> prices = new HashMap<>();
        if ((title.getString().contains("Поиск: ") || title.getString().contains("Аукцион")) && rock.getModules().get(AuctionUtils.class).get()) {
        	for (int i1 = 0; i1 < this.container.inventorySlots.size(); ++i1) {
        		Slot slot1 = this.container.inventorySlots.get(i1);
        		if (ItemUtility.getPrice(slot1.getStack()) != -1 && passesFilters(rock.getModules().get(AuctionUtils.class), slot1.getStack())) {
        			prices.put(slot1.getStack(), ItemUtility.getPrice(slot1.getStack()) / slot1.getStack().getCount());
        		}
        	}
            prices.entrySet().stream().sorted(Map.Entry.comparingByValue()).forEachOrdered(x -> this.prices.put(x.getKey(), x.getValue()));
        }

        for (int i1 = 0; i1 < this.container.inventorySlots.size(); ++i1)
        {
            Slot slot = this.container.inventorySlots.get(i1);

            if (slot.isEnabled())
            {
                this.moveItems(matrixStack, slot);
            }
            
            if (this.isSlotSelected(slot, (double)mouseX, (double)mouseY) && slot.isEnabled())
            {
            	InvUtils scroll = this.rock.getModules().get(InvUtils.class);
            	if(scroll.get() && scroll.getItemScroll().get() && this.isButtonDown 
            			&& (InputMappings.isKeyDown(mc.getMainWindow().getHandle(), GLFW.GLFW_KEY_LEFT_SHIFT) || InputMappings.isKeyDown(mc.getMainWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL))
            			&& mc.currentScreen != null && this.counter.passed((long) scroll.getDelay().get())) {
            		this.handleMouseClick(slot, slot.slotNumber, 0, ClickType.QUICK_MOVE);
            		counter.reset();
            	}
                this.hoveredSlot = slot;
                RenderSystem.disableDepthTest();
                int j1 = slot.xPos;
                int k1 = slot.yPos;
                RenderSystem.colorMask(true, true, true, false);
                this.fillGradient(matrixStack, j1, k1, j1 + 16, k1 + 16, -2130706433, -2130706433);
                RenderSystem.colorMask(true, true, true, true);
                RenderSystem.enableDepthTest();
                
               // mc.fontRenderer.drawString(matrixStack, i1+"", mouseX - i - 10, mouseY - j + 10, -1);
                
                if (hoveredSlot != null && hoveredSlot.getStack().hasTag() && hoveredSlot.getStack().getTag().contains("BlockEntityTag")
                        && InputMappings.isKeyDown(mc.getMainWindow().getHandle(), mc.getGameSettings().keyBindSneak.getKeyCode().getKeyCode())
                        && rock.getModules().get(AuctionUtils.class).get() && rock.getModules().get(AuctionUtils.class).getShulkerPreview().get()) {
                    List<ItemStack> itemsInShulker = ItemUtility.getItemsInShulker(slot.getStack());

                    float shulkerWidth = 96;
                    int x = 0;
                    int y = 0;
                    int slotX = slot.xPos;
                    int slotY = slot.yPos;
                    
                    if (itemsInShulker.size() == ItemUtility.getItemsInShulker(slot.getStack()).size()) {
                        y = 0;
                    }

                    if (!itemsInShulker.isEmpty()) {
                        RenderSystem.disableDepthTest();
                        Round.draw(matrixStack, new Rect(slotX - shulkerWidth / 2, slotY - 38 + y, shulkerWidth, 36), 2, rock.getThemes().getFirstColor().alpha(0.85));
                        RenderSystem.enableDepthTest();

                        for (ItemStack item : itemsInShulker) {
                            mc.getItemRenderer().zLevel = 880;
                            Render.drawStack(item, slotX - shulkerWidth / 2 + 3 + x * 10, slotY + y * 10 - 35);
                            x++;
                            if (x > 8) {
                                x = 0;
                                y++;
                            }
                        }
                    }
                }
            }
        }

        this.drawGuiContainerForegroundLayer(matrixStack, mouseX, mouseY);
        PlayerInventory playerinventory = this.minecraft.player.inventory;
        ItemStack itemstack = this.draggedStack.isEmpty() ? playerinventory.getItemStack() : this.draggedStack;

        if (!itemstack.isEmpty())
        {
            int j2 = 8;
            int k2 = this.draggedStack.isEmpty() ? 8 : 16;
            String s = null;

            if (!this.draggedStack.isEmpty() && this.isRightMouseClick)
            {
                itemstack = itemstack.copy();
                itemstack.setCount(MathHelper.ceil((float)itemstack.getCount() / 2.0F));
            }
            else if (this.dragSplitting && this.dragSplittingSlots.size() > 1)
            {
                itemstack = itemstack.copy();
                itemstack.setCount(this.dragSplittingRemnant);

                if (itemstack.isEmpty())
                {
                    s = "" + TextFormatting.YELLOW + "0";
                }
            }

            this.drawItemStack(itemstack, mouseX - i - 8, mouseY - j - k2, s);
        }

        if (!this.returningStack.isEmpty())
        {
            float f = (float)(Util.milliTime() - this.returningStackTime) / 100.0F;

            if (f >= 1.0F)
            {
                f = 1.0F;
                this.returningStack = ItemStack.EMPTY;
            }

            int l2 = this.returningStackDestSlot.xPos - this.touchUpX;
            int i3 = this.returningStackDestSlot.yPos - this.touchUpY;
            int l1 = this.touchUpX + (int)((float)l2 * f);
            int i2 = this.touchUpY + (int)((float)i3 * f);
            this.drawItemStack(this.returningStack, l1, i2, (String)null);
        }

        RenderSystem.popMatrix();
        RenderSystem.enableDepthTest();
      //  Render.end();
        
        AuctionUtils auc = rock.getModules().get(AuctionUtils.class);
    	
    	if (auc.get() && auc.getDisplayWindow().get()) {
    		auc.getWindow().render(matrixStack, mouseX, mouseY, partialTicks);
    	}
    }

    protected void renderHoveredTooltip(MatrixStack matrixStack, int x, int y)
    {
        if (this.minecraft.player.inventory.getItemStack().isEmpty() && this.hoveredSlot != null && this.hoveredSlot.getHasStack())
        {
        	ItemStack stack = this.hoveredSlot.getStack();
        	if (this.hoveredSlot.slotNumber >= 54 && (title.getString().contains("Поиск: ") || title.getString().contains("Аукцион"))) {
        		//itemstack = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
             	//itemstack.setCount(999);
             	
             	int slotnum = this.hoveredSlot.slotNumber - 54;
             	stack = mc.player.inventory.getStackInSlot(slotnum >= 27 ? slotnum - 27 : slotnum + 9);
        	}
            this.renderTooltip(matrixStack, stack, x, y);
        }
    }

    /**
     * Draws an ItemStack.
     *  
     * The z index is increased by 32 (and not decreased afterwards), and the item is then rendered at z=200.
     */
    private void drawItemStack(ItemStack stack, int x, int y, String altText)
    {
        RenderSystem.translatef(0.0F, 0.0F, 32.0F);
        this.setBlitOffset(200);
        this.itemRenderer.zLevel = 200.0F;
        this.itemRenderer.renderItemAndEffectIntoGUI(stack, x, y);
        this.itemRenderer.renderItemOverlayIntoGUI(this.font, stack, x, y - (this.draggedStack.isEmpty() ? 0 : 8), altText);
        this.setBlitOffset(0);
        this.itemRenderer.zLevel = 0.0F;
    }

    protected void drawGuiContainerForegroundLayer(MatrixStack matrixStack, int x, int y)
    {
        this.font.func_243248_b(matrixStack, this.title, (float)this.titleX, (float)this.titleY, 4210752);
        this.font.func_243248_b(matrixStack, this.playerInventory.getDisplayName(), (float)this.playerInventoryTitleX, (float)this.playerInventoryTitleY, 4210752);
    }

    protected abstract void drawGuiContainerBackgroundLayer(MatrixStack matrixStack, float partialTicks, int x, int y);

    private void moveItems(MatrixStack matrixStack, Slot slot)
    {
        int i = slot.xPos;
        int j = slot.yPos;
        ItemStack itemstack = slot.getStack();
        AuctionUtils auc = rock.getModules().get(AuctionUtils.class);
        int price = auc.getSearchPrice();
        
        if (price != -1 && auc.get() && auc.getOptimize().get() && (title.getString().contains("Поиск: ") || title.getString().contains("Аукцион"))) {
        	int itemPrice = ItemUtility.getPrice(itemstack);
        	if (itemPrice > price || itemPrice == -1) return;
        }
        
        if (slot.slotNumber >= 54 && (title.getString().contains("Поиск: ") || title.getString().contains("Аукцион"))) {
        	//itemstack = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        	//itemstack.setCount(999);
        	
        	int slotnum = slot.slotNumber - 54;
        	itemstack = mc.player.inventory.getStackInSlot(slotnum >= 27 ? slotnum - 27 : slotnum + 9);
        }
        
        if (itemstack.getItem() == Items.COBBLESTONE_WALL) {
        	//itemstack = new ItemStack(Items.SUGAR);
        	//itemstack.setCount(999);
    	}
        
        boolean flag = false;
        boolean flag1 = slot == this.clickedSlot && !this.draggedStack.isEmpty() && !this.isRightMouseClick;
        ItemStack itemstack1 = this.minecraft.player.inventory.getItemStack();
        String s = null;

        if (slot == this.clickedSlot && !this.draggedStack.isEmpty() && this.isRightMouseClick && !itemstack.isEmpty())
        {
            itemstack = itemstack.copy();
            itemstack.setCount(itemstack.getCount() / 2);
        }
        else if (this.dragSplitting && this.dragSplittingSlots.contains(slot) && !itemstack1.isEmpty())
        {
            if (this.dragSplittingSlots.size() == 1)
            {
                return;
            }

            if (Container.canAddItemToSlot(slot, itemstack1, true) && this.container.canDragIntoSlot(slot))
            {
                itemstack = itemstack1.copy();
                flag = true;
                Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, itemstack, slot.getStack().isEmpty() ? 0 : slot.getStack().getCount());
                int k = Math.min(itemstack.getMaxStackSize(), slot.getItemStackLimit(itemstack));

                if (itemstack.getCount() > k)
                {
                    s = TextFormatting.YELLOW.toString() + k;
                    itemstack.setCount(k);
                }
            }
            else
            {
                this.dragSplittingSlots.remove(slot);
                this.updateDragSplitting();
            }
        }

        this.setBlitOffset(100);
        this.itemRenderer.zLevel = 100.0F;

        if (itemstack.isEmpty() && slot.isEnabled())
        {
            Pair<ResourceLocation, ResourceLocation> pair = slot.getBackground();

            if (pair != null)
            {
                TextureAtlasSprite textureatlassprite = this.minecraft.getAtlasSpriteGetter(pair.getFirst()).apply(pair.getSecond());
                this.minecraft.getTextureManager().bindTexture(textureatlassprite.getAtlasTexture().getTextureLocation());
                blit(matrixStack, i, j, this.getBlitOffset(), 16, 16, textureatlassprite);
                flag1 = true;
            }
        }

        if (!flag1)
        {
            if (flag)
            {
                fill(matrixStack, i, j, i + 16, j + 16, -2130706433);
            }

            RenderSystem.enableDepthTest();
            int lowest = Integer.MAX_VALUE;
            int secondLowest = Integer.MAX_VALUE;
            int redLowest = Integer.MAX_VALUE;
            ItemStack lowestStack = null;
            ItemStack secondLowestStack = null;
            ItemStack redLowestStack = null;
            AuctionUtils utils = rock.getModules().get(AuctionUtils.class);

            if ((title.getString().contains("Поиск: ") || title.getString().contains("Аукцион")) && utils.get() && this.prices.size()!= 0) {
                int sum = 0;
                for (Map.Entry<ItemStack, Integer> entry : prices.entrySet()) {
                    sum += entry.getValue();
                }
                
                int average = sum / prices.size();

                for (Map.Entry<ItemStack, Integer> entry : prices.entrySet()) {
                    if (entry.getValue() < lowest &&!(entry.getValue() == -1)) {
                        redLowest = secondLowest;
                        redLowestStack = secondLowestStack;
                        secondLowest = lowest;
                        secondLowestStack = lowestStack;
                        lowest = entry.getValue();
                        lowestStack = entry.getKey();
                    } else if (entry.getValue() < secondLowest &&!(entry.getValue() == -1) && entry.getValue()!= lowest) {
                        redLowest = secondLowest;
                        redLowestStack = secondLowestStack;
                        secondLowest = entry.getValue();
                        secondLowestStack = entry.getKey();
                    }
                    if (entry.getValue() > average && entry.getValue() < redLowest) {
                        redLowest = entry.getValue();
                        redLowestStack = entry.getKey();
                    }
                }
            }

            this.itemRenderer.renderItemAndEffectIntoGUI(this.minecraft.player, itemstack, i, j);
            this.itemRenderer.renderItemOverlayIntoGUI(this.font, itemstack, i, j, s);

            if ((title.getString().contains("Поиск: ") || title.getString().contains("Аукцион")) && utils.get() && this.prices.size()!= 0) {
                if (lowestStack == itemstack &&!(lowest == Integer.MAX_VALUE) && utils.getGreen().get()) {
                    fill(matrixStack, i, j, i + 16, j + 16, FixColor.GREEN.alpha(0.2).getRGB());
                } else if (secondLowestStack == itemstack &&!(secondLowest == Integer.MAX_VALUE) && utils.getYew().get()) {
                    fill(matrixStack, i, j, i + 16, j + 16, FixColor.YELLOW.alpha(0.2).getRGB());
                } else if (redLowestStack == itemstack &&!(redLowest == Integer.MAX_VALUE) && utils.getRed().get()) {
                    fill(matrixStack, i, j, i + 16, j + 16, FixColor.RED.alpha(0.2).getRGB());
                }
            }
        }

        this.itemRenderer.zLevel = 0.0F;
        this.setBlitOffset(0);
    }

    private void updateDragSplitting()
    {
        ItemStack itemstack = this.minecraft.player.inventory.getItemStack();

        if (!itemstack.isEmpty() && this.dragSplitting)
        {
            if (this.dragSplittingLimit == 2)
            {
                this.dragSplittingRemnant = itemstack.getMaxStackSize();
            }
            else
            {
                this.dragSplittingRemnant = itemstack.getCount();

                for (Slot slot : this.dragSplittingSlots)
                {
                    ItemStack itemstack1 = itemstack.copy();
                    ItemStack itemstack2 = slot.getStack();
                    int i = itemstack2.isEmpty() ? 0 : itemstack2.getCount();
                    Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, itemstack1, i);
                    int j = Math.min(itemstack1.getMaxStackSize(), slot.getItemStackLimit(itemstack1));

                    if (itemstack1.getCount() > j)
                    {
                        itemstack1.setCount(j);
                    }

                    this.dragSplittingRemnant -= itemstack1.getCount() - i;
                }
            }
        }
    }

    @Nullable
    private Slot getSelectedSlot(double mouseX, double mouseY)
    {
        for (int i = 0; i < this.container.inventorySlots.size(); ++i)
        {
            Slot slot = this.container.inventorySlots.get(i);

            if (this.isSlotSelected(slot, mouseX, mouseY) && slot.isEnabled())
            {
                return slot;
            }
        }

        return null;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
    	if(button == 0) this.isButtonDown = true;
    	
    	AuctionUtils auc = rock.getModules().get(AuctionUtils.class);
    	
    	if (auc.get() && auc.getDisplayWindow().get()) {
    		auc.getWindow().clicked(mouseX, mouseY, button);
    	}
    	
    	if (rock.getModules().get(AutoBuy.class) != null && rock.getModules().get(AutoBuy.class).get()) {
        	rock.getAutoBuy().getWindow().clicked(mouseX, mouseY, button);
    	}
    	
        if (super.mouseClicked(mouseX, mouseY, button))
        {
            return true;
        }
        else
        {
            boolean flag = this.minecraft.getGameSettings().keyBindPickBlock.matchesMouseKey(button);
            Slot slot = this.getSelectedSlot(mouseX, mouseY);
            long i = Util.milliTime();
            this.doubleClick = this.lastClickSlot == slot && i - this.lastClickTime < 250L && this.lastClickButton == button;
            this.ignoreMouseUp = false;

            if (button != 0 && button != 1 && !flag)
            {
                this.hotkeySwapItems(button);
            }
            else
            {
                int j = this.guiLeft;
                int k = this.guiTop;
                boolean flag1 = this.hasClickedOutside(mouseX, mouseY, j, k, button);
                int l = -1;

                if (slot != null)
                {
                    l = slot.slotNumber;
                }

                if (flag1)
                {
                    l = -999;
                }

                if (this.minecraft.getGameSettings().touchscreen && flag1 && this.minecraft.player.inventory.getItemStack().isEmpty())
                {
                    this.minecraft.displayGuiScreen((Screen)null);
                    return true;
                }

                if (l != -1)
                {
                    if (this.minecraft.getGameSettings().touchscreen)
                    {
                        if (slot != null && slot.getHasStack())
                        {
                            this.clickedSlot = slot;
                            this.draggedStack = ItemStack.EMPTY;
                            this.isRightMouseClick = button == 1;
                        }
                        else
                        {
                            this.clickedSlot = null;
                        }
                    }
                    else if (!this.dragSplitting)
                    {
                        if (this.minecraft.player.inventory.getItemStack().isEmpty())
                        {
                            if (this.minecraft.getGameSettings().keyBindPickBlock.matchesMouseKey(button))
                            {
                                this.handleMouseClick(slot, l, button, ClickType.CLONE);
                            }
                            else
                            {
                                boolean flag2 = l != -999 && (InputMappings.isKeyDown(Minecraft.getInstance().getMainWindow().getHandle(), 340) || InputMappings.isKeyDown(Minecraft.getInstance().getMainWindow().getHandle(), 344));
                                ClickType clicktype = ClickType.PICKUP;

                                if (flag2)
                                {
                                    this.shiftClickedSlot = slot != null && slot.getHasStack() ? slot.getStack().copy() : ItemStack.EMPTY;
                                    clicktype = ClickType.QUICK_MOVE;
                                }
                                else if (l == -999)
                                {
                                    clicktype = ClickType.THROW;
                                }

                                this.handleMouseClick(slot, l, button, clicktype);
                            }

                            this.ignoreMouseUp = true;
                        }
                        else
                        {
                            this.dragSplitting = true;
                            this.dragSplittingButton = button;
                            this.dragSplittingSlots.clear();

                            if (button == 0)
                            {
                                this.dragSplittingLimit = 0;
                            }
                            else if (button == 1)
                            {
                                this.dragSplittingLimit = 1;
                            }
                            else if (this.minecraft.getGameSettings().keyBindPickBlock.matchesMouseKey(button))
                            {
                                this.dragSplittingLimit = 2;
                            }
                        }
                    }
                }
            }

            this.lastClickSlot = slot;
            this.lastClickTime = i;
            this.lastClickButton = button;
            return true;
        }
    }

    private void hotkeySwapItems(int keyCode)
    {
        if (this.hoveredSlot != null && this.minecraft.player.inventory.getItemStack().isEmpty())
        {
            if (this.minecraft.getGameSettings().keyBindSwapHands.matchesMouseKey(keyCode))
            {
                this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, 40, ClickType.SWAP);
                return;
            }

            for (int i = 0; i < 9; ++i)
            {
                if (this.minecraft.getGameSettings().keyBindsHotbar[i].matchesMouseKey(keyCode))
                {
                    this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, i, ClickType.SWAP);
                }
            }
        }
    }

    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeftIn, int guiTopIn, int mouseButton)
    {
        return mouseX < (double)guiLeftIn || mouseY < (double)guiTopIn || mouseX >= (double)(guiLeftIn + this.xSize) || mouseY >= (double)(guiTopIn + this.ySize);
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY)
    {
        Slot slot = this.getSelectedSlot(mouseX, mouseY);
        ItemStack itemstack = this.minecraft.player.inventory.getItemStack();

        if (this.clickedSlot != null && this.minecraft.getGameSettings().touchscreen)
        {
            if (button == 0 || button == 1)
            {
                if (this.draggedStack.isEmpty())
                {
                    if (slot != this.clickedSlot && !this.clickedSlot.getStack().isEmpty())
                    {
                        this.draggedStack = this.clickedSlot.getStack().copy();
                    }
                }
                else if (this.draggedStack.getCount() > 1 && slot != null && Container.canAddItemToSlot(slot, this.draggedStack, false))
                {
                    long i = Util.milliTime();

                    if (this.currentDragTargetSlot == slot)
                    {
                        if (i - this.dragItemDropDelay > 500L)
                        {
                            this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, ClickType.PICKUP);
                            this.handleMouseClick(slot, slot.slotNumber, 1, ClickType.PICKUP);
                            this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, ClickType.PICKUP);
                            this.dragItemDropDelay = i + 750L;
                            this.draggedStack.shrink(1);
                        }
                    }
                    else
                    {
                        this.currentDragTargetSlot = slot;
                        this.dragItemDropDelay = i;
                    }
                }
            }
        }
        else if (this.dragSplitting && slot != null && !itemstack.isEmpty() && (itemstack.getCount() > this.dragSplittingSlots.size() || this.dragSplittingLimit == 2) && Container.canAddItemToSlot(slot, itemstack, true) && slot.isItemValid(itemstack) && this.container.canDragIntoSlot(slot))
        {
            this.dragSplittingSlots.add(slot);
            this.updateDragSplitting();
        }

        return true;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
    	AuctionUtils auc = rock.getModules().get(AuctionUtils.class);
    	
    	if (auc.get() && auc.getDisplayWindow().get()) {
    		auc.getWindow().released(mouseX, mouseY, button);
    	}
    	
        Slot slot = this.getSelectedSlot(mouseX, mouseY);
        int i = this.guiLeft;
        int j = this.guiTop;
        boolean flag = this.hasClickedOutside(mouseX, mouseY, i, j, button);
        int k = -1;
        this.isButtonDown = false;

        if (slot != null)
        {
            k = slot.slotNumber;
        }

        if (flag)
        {
            k = -999;
        }

        if (this.doubleClick && slot != null && button == 0 && this.container.canMergeSlot(ItemStack.EMPTY, slot))
        {
            if (hasShiftDown())
            {
                if (!this.shiftClickedSlot.isEmpty())
                {
                    for (Slot slot2 : this.container.inventorySlots)
                    {
                        if (slot2 != null && slot2.canTakeStack(this.minecraft.player) && slot2.getHasStack() && slot2.inventory == slot.inventory && Container.canAddItemToSlot(slot2, this.shiftClickedSlot, true))
                        {
                            this.handleMouseClick(slot2, slot2.slotNumber, button, ClickType.QUICK_MOVE);
                        }
                    }
                }
            }
            else
            {
                this.handleMouseClick(slot, k, button, ClickType.PICKUP_ALL);
            }

            this.doubleClick = false;
            this.lastClickTime = 0L;
        }
        else
        {
            if (this.dragSplitting && this.dragSplittingButton != button)
            {
                this.dragSplitting = false;
                this.dragSplittingSlots.clear();
                this.ignoreMouseUp = true;
                return true;
            }

            if (this.ignoreMouseUp)
            {
                this.ignoreMouseUp = false;
                return true;
            }

            if (this.clickedSlot != null && this.minecraft.getGameSettings().touchscreen)
            {
                if (button == 0 || button == 1)
                {
                    if (this.draggedStack.isEmpty() && slot != this.clickedSlot)
                    {
                        this.draggedStack = this.clickedSlot.getStack();
                    }

                    boolean flag2 = Container.canAddItemToSlot(slot, this.draggedStack, false);

                    if (k != -1 && !this.draggedStack.isEmpty() && flag2)
                    {
                        this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, button, ClickType.PICKUP);
                        this.handleMouseClick(slot, k, 0, ClickType.PICKUP);

                        if (this.minecraft.player.inventory.getItemStack().isEmpty())
                        {
                            this.returningStack = ItemStack.EMPTY;
                        }
                        else
                        {
                            this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, button, ClickType.PICKUP);
                            this.touchUpX = MathHelper.floor(mouseX - (double)i);
                            this.touchUpY = MathHelper.floor(mouseY - (double)j);
                            this.returningStackDestSlot = this.clickedSlot;
                            this.returningStack = this.draggedStack;
                            this.returningStackTime = Util.milliTime();
                        }
                    }
                    else if (!this.draggedStack.isEmpty())
                    {
                        this.touchUpX = MathHelper.floor(mouseX - (double)i);
                        this.touchUpY = MathHelper.floor(mouseY - (double)j);
                        this.returningStackDestSlot = this.clickedSlot;
                        this.returningStack = this.draggedStack;
                        this.returningStackTime = Util.milliTime();
                    }

                    this.draggedStack = ItemStack.EMPTY;
                    this.clickedSlot = null;
                }
            }
            else if (this.dragSplitting && !this.dragSplittingSlots.isEmpty())
            {
                this.handleMouseClick((Slot)null, -999, Container.getQuickcraftMask(0, this.dragSplittingLimit), ClickType.QUICK_CRAFT);

                for (Slot slot1 : this.dragSplittingSlots)
                {
                    this.handleMouseClick(slot1, slot1.slotNumber, Container.getQuickcraftMask(1, this.dragSplittingLimit), ClickType.QUICK_CRAFT);
                }

                this.handleMouseClick((Slot)null, -999, Container.getQuickcraftMask(2, this.dragSplittingLimit), ClickType.QUICK_CRAFT);
            }
            else if (!this.minecraft.player.inventory.getItemStack().isEmpty())
            {
                if (this.minecraft.getGameSettings().keyBindPickBlock.matchesMouseKey(button))
                {
                    this.handleMouseClick(slot, k, button, ClickType.CLONE);
                }
                else
                {
                    boolean flag1 = k != -999 && (InputMappings.isKeyDown(Minecraft.getInstance().getMainWindow().getHandle(), 340) || InputMappings.isKeyDown(Minecraft.getInstance().getMainWindow().getHandle(), 344));

                    if (flag1)
                    {
                        this.shiftClickedSlot = slot != null && slot.getHasStack() ? slot.getStack().copy() : ItemStack.EMPTY;
                    }

                    this.handleMouseClick(slot, k, button, flag1 ? ClickType.QUICK_MOVE : ClickType.PICKUP);
                }
            }
        }

        if (this.minecraft.player.inventory.getItemStack().isEmpty())
        {
            this.lastClickTime = 0L;
        }

        this.dragSplitting = false;
        return true;
    }

    private boolean isSlotSelected(Slot slotIn, double mouseX, double mouseY)
    {
        return this.isPointInRegion(slotIn.xPos, slotIn.yPos, 16, 16, mouseX, mouseY);
    }

    protected boolean isPointInRegion(int x, int y, int width, int height, double mouseX, double mouseY)
    {
        int i = this.guiLeft;
        int j = this.guiTop;
        mouseX = mouseX - (double)i;
        mouseY = mouseY - (double)j;
        return mouseX >= (double)(x - 1) && mouseX < (double)(x + width + 1) && mouseY >= (double)(y - 1) && mouseY < (double)(y + height + 1);
    }

    /**
     * Called when the mouse is clicked over a slot or outside the gui.
     */
    protected void handleMouseClick(Slot slotIn, int slotId, int mouseButton, ClickType type)
    {
        if (slotIn != null)
        {
            slotId = slotIn.slotNumber;
        }

        this.minecraft.playerController.windowClick(this.container.windowId, slotId, mouseButton, type, this.minecraft.player);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        } else if (this.minecraft.getGameSettings().keyBindInventory.matchesKey(keyCode, scanCode)) {
            this.closeScreen();
            return true;
        } else {
            this.itemStackMoved(keyCode, scanCode);

            if (this.hoveredSlot!= null && this.hoveredSlot.getHasStack()) {
                if (this.minecraft.getGameSettings().keyBindPickBlock.matchesKey(keyCode, scanCode)) {
                    this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, 0, ClickType.CLONE);
                } else if (this.minecraft.getGameSettings().keyBindDrop.matchesKey(keyCode, scanCode)) {
                	InvUtils invUtils = rock.getModules().get(InvUtils.class);
                	if (invUtils.get() && invUtils.getItemScroll().get() && hasShiftDown() && hasControlDown()) {
                	    ItemStack hoveredStack = this.hoveredSlot.getStack();
                	    List<Integer> slots = Collections.unmodifiableList(this.container.getInventory().stream()
                	            .filter(slot -> {
                	                ItemStack stack = slot.copy();
                	                return ItemStack.areItemsEqual(stack, hoveredStack) && 
                	                       ItemStack.areItemStackTagsEqual(stack, hoveredStack);
                	            })
                	            .map(this.container.getInventory()::indexOf)
                	            .toList());
                	    slots.forEach(slot -> this.minecraft.playerController.windowClick(this.container.windowId, slot, 1, ClickType.THROW, this.minecraft.player));
                	} else {
                	    	this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, hasControlDown() ? 1 : 0, ClickType.THROW);
                	}
                }
            }

            return true;
        }
    }

    protected boolean itemStackMoved(int keyCode, int scanCode)
    {
        if (this.minecraft.player.inventory.getItemStack().isEmpty() && this.hoveredSlot != null)
        {
            if (this.minecraft.getGameSettings().keyBindSwapHands.matchesKey(keyCode, scanCode))
            {
                this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, 40, ClickType.SWAP);
                return true;
            }

            for (int i = 0; i < 9; ++i)
            {
                if (this.minecraft.getGameSettings().keyBindsHotbar[i].matchesKey(keyCode, scanCode))
                {
                    this.handleMouseClick(this.hoveredSlot, this.hoveredSlot.slotNumber, i, ClickType.SWAP);
                    return true;
                }
            }
        }

        return false;
    }

    public void onClose()
    {
        if (this.minecraft.player != null)
        {
        	if (rock.getModules().get(AuctionUtils.class).getSearchPrice() != -1) {
        		rock.getModules().get(AuctionUtils.class).setSearchPrice(-1);
        	}
            this.container.onContainerClosed(this.minecraft.player);
        }
    }

    public boolean isPauseScreen()
    {
        return false;
    }

    public void tick()
    {
        super.tick();

        if (!this.minecraft.player.isAlive() || this.minecraft.player.removed)
        {
            this.minecraft.player.closeScreen();
        }
        
        AuctionUtils utils = rock.getModules().get(AuctionUtils.class);
        if ((title.getString().contains("Поиск: ") || title.getString().contains("Аукцион")) && utils.get()) {
            this.prices.clear();
            for (int i = 0; i < this.container.inventorySlots.size(); ++i) {
                Slot slot = this.container.inventorySlots.get(i);
                ItemStack stack = slot.getStack();
                int price = ItemUtility.getPrice(stack);
                if (price != -1 && passesFilters(utils, stack)) {
                    this.prices.put(stack, price / Math.max(1, stack.getCount()));
                }
            }
        }
    }

    public T getContainer()
    {
        return this.container;
    }

    public void closeScreen()
    {
        this.minecraft.player.closeScreen();
        super.closeScreen();
    }
    
    private void moveItems() {
    	if (this.minecraft.player != null && this.minecraft.playerController != null) {
    		int startIndex = this.container.getInventory().size() - 36;
    		int endIndex = this.container.getInventory().size() - 1;
    		
    		for (int i = startIndex; i <= endIndex; i++) {
    			Slot slot = this.container.getSlot(i);
    			if (slot != null) {
    				this.minecraft.playerController.windowClick(this.container.windowId, i, 0, ClickType.QUICK_MOVE, this.minecraft.player);
    			}
    		}
    		/*
    		for (int i = 0; i <= mc.player.container.getInventory().size()-1; i++) {
    			Slot slot = mc.player.container.getSlot(i);
    			if (slot.getStack().getItem() instanceof ArmorItem) {
    				
    				short short1 = mc.player.container.getNextTransactionID(mc.player.inventory);
    	            ItemStack itemstack = mc.player.container.slotClick(i, 0, ClickType.QUICK_MOVE, mc.player);
    	            mc.player.connection.sendPacket(new CClickWindowPacket(mc.player.container.windowId, i, 0, ClickType.QUICK_MOVE, itemstack, short1));
    			}
    		}
    		*/
    	}
    }
    
    private void stealItems() {
    	if (this.minecraft.player != null && this.minecraft.playerController != null) {
    		int endIndex = this.container.getInventory().size() - 36;
    		
    		for (int i = 0; i < endIndex; i++) {
    			Slot slot = this.container.getSlot(i);
    			if (slot != null) {
    				mc.playerController.windowClick(this.container.windowId, i, 0, ClickType.QUICK_MOVE, mc.player);
    			}
    		}
    	}
    }
    
    private boolean moveIsEmpty() {
        int startIndex = this.container.getInventory().size() - 36;
        int endIndex = this.container.getInventory().size() - 1;
        
        for (int i = startIndex; i <= endIndex; i++) {
            Slot slot = this.container.getSlot(i);
            if (slot!= null &&!slot.getStack().isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    private boolean passesFilters(AuctionUtils utils, ItemStack stack) {
    	if (!utils.getItems().get()) return true;
    	if (utils.getNoBroken().get() && !stack.isDamaged()) return false;
    	if (stack.getItem() instanceof ArmorItem armor) {
            if (utils.getNoShip().get() && armor.hasEnchantment(stack, Enchantments.THORNS)) return false;
            if (utils.getProt().get() && !armor.hasEnchantment(stack, Enchantments.PROTECTION)) return false;
            if (utils.getDurability().get() && !armor.hasEnchantment(stack, Enchantments.UNBREAKING)) return false;
            if (utils.getRepair().get() && !armor.hasEnchantment(stack, Enchantments.MENDING)) return false;
    	}
    	
    	if (stack.getItem() instanceof SwordItem sword) {
    		if (utils.getSharpness().get() && sword.hasEnchantment(stack, Enchantments.SHARPNESS)) return false;
    	}
    	
        if (stack.getItem() instanceof PotionItem || stack.getItem() instanceof SplashPotionItem) {
            if (utils.getStrength().get() || utils.getSpeed().get()) {
                List<EffectInstance> effects = PotionUtils.getEffectsFromStack(stack);

                for (EffectInstance effect : effects) {
                    if ((utils.getStrength().get() && effect.getPotion() == Effects.STRENGTH) ||
                        (utils.getSpeed().get() && effect.getPotion() == Effects.SPEED)) {
                        return false;
                    }
                }
            }
        }
    	
    	return true;
    }

    private boolean stealIsEmpty() {
        int endIndex = this.container.getInventory().size() - 36;
        for (int i = 0; i < endIndex; i++) {
            Slot slot = this.container.getSlot(i);
            if (slot!= null &&!slot.getStack().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}