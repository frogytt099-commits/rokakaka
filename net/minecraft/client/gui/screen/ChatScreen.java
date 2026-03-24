package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;

import fun.rockstarity.api.events.list.game.EventChatScreen;
import fun.rockstarity.api.helpers.game.Chat;
import fun.rockstarity.api.helpers.render.Render;
import fun.rockstarity.api.helpers.render.Stencil;
import fun.rockstarity.api.modules.settings.list.Select.Element;
import fun.rockstarity.api.render.animation.Animation;
import fun.rockstarity.api.render.animation.Easing;
import fun.rockstarity.api.render.animation.infinity.InfinityAnimation;
import fun.rockstarity.client.modules.other.ChatUtils;
import fun.rockstarity.client.modules.render.Beautifully;
import fun.rockstarity.client.modules.render.Interface;
import fun.rockstarity.client.modules.render.Interface.UIElement;
import fun.rockstarity.client.modules.render.NameTags;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.CommandSuggestionHelper;
import net.minecraft.client.gui.NewChatGui;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChatScreen extends Screen {
   private String historyBuffer = "";
   private int sentHistoryCursor = -1;
   protected TextFieldWidget inputField;
   private String defaultInputFieldText = "";
   private CommandSuggestionHelper commandSuggestionHelper;
   
   private Button infoToggleButton;
   
   @Getter private final Animation alphaAnim = new Animation().setEasing(Easing.BOTH_SINE).setSpeed(300);
   
   private final InfinityAnimation yAnim = new InfinityAnimation();

   public ChatScreen(String defaultText) {
      super(NarratorChatListener.EMPTY);
      this.defaultInputFieldText = defaultText;
   }
   
   @Override
   public boolean charTyped(char codePoint, int modifiers) {
		rock.getDraggableHandler().charTyped(codePoint, modifiers);
		return super.charTyped(codePoint, modifiers);
   }

   protected void init() {
	   alphaAnim.setForward(true);
	   
       if (!rock.isPanic() && !alphaAnim.finished(false)) {
           infoToggleButton = new Button(width / 2 - 72, getButtonYPosition(), 144, 20, 
               new TranslationTextComponent("Скрыть информацию: " + (rock.isHideInfo() ? "вкл" : "выкл")), 
               (button) -> {
                   rock.setHideInfo(!rock.isHideInfo());
                   button.setMessage(new TranslationTextComponent("Скрыть информацию: " + (rock.isHideInfo() ? "вкл" : "выкл")));
               });
           this.addButton(infoToggleButton);
       }
	   
      this.minecraft.keyboardListener.enableRepeatEvents(true);
      this.sentHistoryCursor = this.minecraft.ingameGUI.getChatGUI().getSentMessages().size();
      this.inputField = new TextFieldWidget(this.font, 4, this.height - 12, this.width - 4, 12, new TranslationTextComponent("chat.editBox")) {
         protected IFormattableTextComponent getNarrationMessage() {
            return super.getNarrationMessage().appendString(ChatScreen.this.commandSuggestionHelper.getSuggestionMessage());
         }
      };
      this.inputField.setMaxStringLength(256);
      this.inputField.setEnableBackgroundDrawing(false);
      this.inputField.setText(this.defaultInputFieldText);
      this.inputField.setResponder(this::func_212997_a);
      this.children.add(this.inputField);
      this.commandSuggestionHelper = new CommandSuggestionHelper(this.minecraft, this, this.inputField, this.font, false, false, 1, 10, true, -805306368);
      this.commandSuggestionHelper.init();
      this.setFocusedDefault(this.inputField);
      rock.getDraggableHandler().init();
   }

   public void resize(Minecraft minecraft, int width, int height) {
      String s = this.inputField.getText();
      this.init(minecraft, width, height);
      this.setChatLine(s);
      this.commandSuggestionHelper.init();
   }

   public void onClose() {
      this.minecraft.keyboardListener.enableRepeatEvents(false);
      this.minecraft.ingameGUI.getChatGUI().resetScroll();
      alphaAnim.setForward(false);
      rock.getDraggableHandler().closeChat();
      rock.getModules().get(NameTags.class).setVisible(false);
      Interface ui = rock.getModules().get(Interface.class);
     	for (Element element : ui.getElements().getElements()) {
     		UIElement elmt = ((UIElement) element);
     		elmt.mouseReleased(0, 0, 0);
     	}
   }

   public void tick() {
      this.inputField.tick();
  		rock.getDraggableHandler().tick();
   }

   private void func_212997_a(String p_212997_1_) {
      String s = this.inputField.getText();
      this.commandSuggestionHelper.shouldAutoSuggest(!s.equals(this.defaultInputFieldText));
      this.commandSuggestionHelper.init();
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		Interface ui = rock.getModules().get(Interface.class);
		for (Element element : ui.getElements().getElements()) {
			UIElement elmt = ((UIElement) element);
			elmt.keyPressed(keyCode, scanCode, modifiers);
		}
	   
	   rock.getDraggableHandler().keyPressed(keyCode, scanCode, modifiers);
      if (this.commandSuggestionHelper.onKeyPressed(keyCode, scanCode, modifiers)) {
         return true;
      } else if (super.keyPressed(keyCode, scanCode, modifiers)) {
         return true;
      } else if (keyCode == 256) {
         this.minecraft.displayGuiScreen((Screen)null);
         return true;
      } else if (keyCode != 257 && keyCode != 335) {
         if (keyCode == 265) {
            this.getSentHistory(-1);
            return true;
         } else if (keyCode == 264) {
            this.getSentHistory(1);
            return true;
         } else if (keyCode == 266) {
            this.minecraft.ingameGUI.getChatGUI().addScrollPos((double)(this.minecraft.ingameGUI.getChatGUI().getLineCount() - 1));
            return true;
         } else if (keyCode == 267) {
            this.minecraft.ingameGUI.getChatGUI().addScrollPos((double)(-this.minecraft.ingameGUI.getChatGUI().getLineCount() + 1));
            return true;
         } else {
            return false;
         }
      } else {
         String s = this.inputField.getText().trim();
         if (!s.isEmpty()) {
            this.sendMessage(s);
         }

         this.minecraft.displayGuiScreen((Screen)null);
         return true;
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if (delta > 1.0D) {
         delta = 1.0D;
      }

      if (delta < -1.0D) {
         delta = -1.0D;
      }

      if (this.commandSuggestionHelper.onScroll(delta)) {
         return true;
      } else {
         if (!hasShiftDown()) {
            delta *= 7.0D;
         }

         this.minecraft.ingameGUI.getChatGUI().addScrollPos(delta);
         return true;
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
	   	Interface ui = rock.getModules().get(Interface.class);
	   	for (Element element : ui.getElements().getElements()) {
	   		UIElement elmt = ((UIElement) element);
	   		elmt.mouseClicked(mouseX, mouseY, button);
	   	}
		rock.getModules().get(NameTags.class).getWindow().clicked(mouseX, mouseY, button);
		rock.getModules().get(NameTags.class).mouseClicked(mouseX, mouseY, button);
		rock.getDraggableHandler().mouseClicked(mouseX, mouseY, button);
		rock.getConfigHandler().getWindow().clicked(mouseX, mouseY, button);
		if (this.commandSuggestionHelper.onClick((double) ((int) mouseX), (double) ((int) mouseY), button)) {
			return true;
		} else {
			if (button == 0) {
				NewChatGui newchatgui = this.minecraft.ingameGUI.getChatGUI();
				if (newchatgui.func_238491_a_(mouseX, mouseY)) {
					return true;
				}

				Style style = newchatgui.func_238494_b_(mouseX, mouseY);
				if (style != null && this.handleComponentClicked(style)) {
					return true;
				}
			}

			return this.inputField.mouseClicked(mouseX, mouseY, button) ? true : super.mouseClicked(mouseX, mouseY, button);
		}
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
   	super.mouseReleased(mouseX, mouseY, button);
 	Interface ui = rock.getModules().get(Interface.class);
   	for (Element element : ui.getElements().getElements()) {
   		UIElement elmt = ((UIElement) element);
   		elmt.mouseReleased(mouseX, mouseY, button);
   	}
   	rock.getModules().get(NameTags.class).getWindow().released(mouseX, mouseY, button);
   	rock.getDraggableHandler().mouseReleased(mouseX, mouseY, button);
	rock.getConfigHandler().getWindow().released(mouseX, mouseY, button);
   	return false;
   }
   
   protected void insertText(String text, boolean overwrite) {
      if (overwrite) {
         this.inputField.setText(text);
      } else {
         this.inputField.writeText(text);
      }

   }

   public void getSentHistory(int msgPos) {
      int i = this.sentHistoryCursor + msgPos;
      int j = this.minecraft.ingameGUI.getChatGUI().getSentMessages().size();
      i = MathHelper.clamp(i, 0, j);
      if (i != this.sentHistoryCursor) {
         if (i == j) {
            this.sentHistoryCursor = j;
            this.inputField.setText(this.historyBuffer);
         } else {
            if (this.sentHistoryCursor == j) {
               this.historyBuffer = this.inputField.getText();
            }

            this.inputField.setText(this.minecraft.ingameGUI.getChatGUI().getSentMessages().get(i));
            this.commandSuggestionHelper.shouldAutoSuggest(false);
            this.sentHistoryCursor = i;
         }
      }
   }
   
   private int getButtonYPosition() {
	    Interface ui = rock.getModules().get(Interface.class);
	    float targetValue = ui.getAlerts().getMode().is(ui.getAlerts().getSmall()) && ui.getAlerts().getPosition().is(ui.getAlerts().getTop()) ? 35 : 3;
	    yAnim.animate(targetValue, 150);
	    return (int) (yAnim.get());
	}
   
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks)
    {
    	Interface th = rock.getModules().get(Interface.class);
    	th.getTargetHud().setMouseX(mouseX);
    	th.getTargetHud().setMouseY(mouseY);
    	new EventChatScreen(this.inputField, matrixStack).hook();
    	this.setListener(this.inputField);
        this.inputField.setFocused2(true);
        
        NameTags nameTags = rock.getModules().get(NameTags.class);
        
        if (nameTags.get() && nameTags.isVisible()) {
        	nameTags.getWindow().render(matrixStack, mouseX, mouseY, partialTicks);
        }
        
        if (rock.isPanic()) {
        	this.inputField.render(matrixStack, mouseX, mouseY, partialTicks);
        } else {
        	Beautifully beautifully = rock.getModules().get(Beautifully.class);
        	boolean chatAnim = beautifully.get() && beautifully.getChat().get();
        	float chatOpenAnim = chatAnim ? mc.ingameGUI.getAnim().get() : (mc.currentScreen instanceof ChatScreen ? 1 : 0);

        	Stencil.init();
        	fill(matrixStack, 2, (int) (sr.getScaledHeight() - 2 - 12 * chatOpenAnim), width, height - 2, -1);
        	Stencil.read(1);
        	this.inputField.render(matrixStack, mouseX, mouseY, partialTicks);
        	Stencil.finish();
        }
        
        
        if (!rock.getModules().get(ChatUtils.class).isCancel()) {
        	this.commandSuggestionHelper.drawSuggestionList(matrixStack, mouseX, mouseY);
        }
        Style style = this.minecraft.ingameGUI.getChatGUI().func_238494_b_((double)mouseX, (double)mouseY);
        if (style != null && style.getHoverEvent() != null) {
           this.renderComponentHoverEffect(matrixStack, style, mouseX, mouseY);
        }
        
        if (!rock.isPanic() && rock.isHideInfo()) {
            if ((this.inputField.getText().contains("/reg") || inputField.getText().contains("/mgreg") || inputField.getText().contains("/login") || inputField.getText().contains("/mglog") || this.inputField.getText().contains("/l ") || this.inputField.getText().contains("/warp") || this.inputField.getText().contains("/changepassword") || this.inputField.getText().contains("/tpa") || this.inputField.getText().contains("/changepass"))) {
            	rock.getModules().get(ChatUtils.class).setCancel(true);
            	Stencil.init();
            	fill(matrixStack, 2, height - 14, mc.fontRenderer.getStringWidth(this.inputField.getText()) + 6, height - 2, -1);
            	Stencil.read(1);
            	Render.drawRect(matrixStack, 2, height - 14, mc.fontRenderer.getStringWidth(this.inputField.getText()) + 6, height - 2, rock.getThemes().getFirstColor());
            	Stencil.finish();
            } else {
            	rock.getModules().get(ChatUtils.class).setCancel(false);
            }
        }
        
        if (infoToggleButton != null) {
            infoToggleButton.y = getButtonYPosition();
        }
        
        if (infoToggleButton != null) {
        	alphaAnim.setForward(mc.isGameFocused());
        	infoToggleButton.visible = mc.isGameFocused();
        }

        rock.getDraggableHandler().render(matrixStack, mouseX, mouseY, partialTicks);
		rock.getConfigHandler().getWindow().render(matrixStack, mouseX, mouseY, partialTicks);

        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    public boolean isPauseScreen()
    {
        return false;
    }

    private void setChatLine(String p_208604_1_)
    {
        this.inputField.setText(p_208604_1_);
    }
}