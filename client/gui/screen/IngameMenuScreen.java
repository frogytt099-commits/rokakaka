package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;

import fun.rockstarity.api.helpers.game.Server;
import fun.rockstarity.api.helpers.system.TextUtility;
import fun.rockstarity.api.helpers.system.ThreadManager;
import fun.rockstarity.api.render.color.FixColor;
import fun.rockstarity.api.render.shaders.list.FrameFreeze;
import fun.rockstarity.api.render.ui.mainmenu.Page;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.realms.RealmsBridgeScreen;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.Util;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;

public class IngameMenuScreen extends Screen
{
    private final boolean isFullMenu;

    public IngameMenuScreen(boolean isFullMenu)
    {
        super(isFullMenu ? new TranslationTextComponent("menu.game") : new TranslationTextComponent("menu.paused"));
        this.isFullMenu = isFullMenu;
    }

    protected void init()
    {
    	ThreadManager.run(rock::save);

    	if (this.isFullMenu)
        {
            this.addButtons();
        }
    }

    private void addButtons()
    {
        int i = -16;
        int j = 98;
        if (!rock.isPanic()) {
            this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 72 + -16, 204, 20, new TranslationTextComponent("menu.returnToGame"), (button2) ->
            {
                this.minecraft.displayGuiScreen((Screen)null);
                this.minecraft.mouseHelper.grabMouse();
            }));

            this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 96 + -16, 98, 20, new TranslationTextComponent("menu.options"), (button2) ->
            {
                this.minecraft.displayGuiScreen(new OptionsScreen(this, this.minecraft.getGameSettings()));
            }));
            Button button = this.addButton(new Button(this.width / 2 + 4, this.height / 4 + 96 + -16, 98, 20, new TranslationTextComponent("menu.shareToLan"), (button2) ->
            {
                this.minecraft.displayGuiScreen(new ShareToLanScreen(this));
            }));
            button.active = this.minecraft.isSingleplayer() && !this.minecraft.getIntegratedServer().getPublic();
            Button button1 = this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 120 + -16, 204, 20, new TranslationTextComponent("menu.returnToMenu"), (button2) ->
            {
            	disconnect(button2);
            }));
            
            if (!mc.isSingleplayer())
            this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 144 + -16, 204, 20, new TranslationTextComponent("Переподключиться"), (button2) ->
            {
            	if ((Server.isFT() || Server.isRW()) && mc.world.getDifficulty() == Difficulty.HARD)
                	rock.getCommands().execute("rct");
                disconnect(button2);
                mc.displayGuiScreen(new ConnectingScreen(new MainMenuScreen(), mc, ConnectingScreen.IP, ConnectingScreen.PORT));
            }));
        	
            if (!this.minecraft.isIntegratedServerRunning())
            {
                button1.setMessage(new TranslationTextComponent("menu.disconnect"));
            }
        } else {
            this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 24 + -16, 204, 20, new TranslationTextComponent("menu.returnToGame"), (button2) ->
            {
                this.minecraft.displayGuiScreen((Screen)null);
                this.minecraft.mouseHelper.grabMouse();
            }));
            this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 48 + -16, 98, 20, new TranslationTextComponent("gui.advancements"), (button2) ->
            {
            }));
            this.addButton(new Button(this.width / 2 + 4, this.height / 4 + 48 + -16, 98, 20, new TranslationTextComponent("gui.stats"), (button2) ->
            {
                this.minecraft.displayGuiScreen(new StatsScreen(this, this.minecraft.player.getStats()));
            }));
            String s = SharedConstants.getVersion().isStable() ? "https://aka.ms/javafeedback?ref=game" : "https://aka.ms/snapshotfeedback?ref=game";
            this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 72 + -16, 98, 20, new TranslationTextComponent("menu.sendFeedback"), (button2) ->
            {
                this.minecraft.displayGuiScreen(new ConfirmOpenLinkScreen((open) -> {
                    if (open)
                    {
                        Util.getOSType().openURI(s);
                    }

                    this.minecraft.displayGuiScreen(this);
                }, s, true));
            }));
            this.addButton(new Button(this.width / 2 + 4, this.height / 4 + 72 + -16, 98, 20, new TranslationTextComponent("menu.reportBugs"), (button2) ->
            {
                this.minecraft.displayGuiScreen(new ConfirmOpenLinkScreen((open) -> {
                    if (open)
                    {
                        Util.getOSType().openURI("https://aka.ms/snapshotbugs?ref=game");
                    }

                    this.minecraft.displayGuiScreen(this);
                }, "https://aka.ms/snapshotbugs?ref=game", true));
            }));
            this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 96 + -16, 98, 20, new TranslationTextComponent("menu.options"), (button2) ->
            {
                this.minecraft.displayGuiScreen(new OptionsScreen(this, this.minecraft.getGameSettings()));
            }));
            Button button = this.addButton(new Button(this.width / 2 + 4, this.height / 4 + 96 + -16, 98, 20, new TranslationTextComponent("menu.shareToLan"), (button2) ->
            {
                this.minecraft.displayGuiScreen(new ShareToLanScreen(this));
            }));
            button.active = this.minecraft.isSingleplayer() && !this.minecraft.getIntegratedServer().getPublic();
            Button button1 = this.addButton(new Button(this.width / 2 - 102, this.height / 4 + 120 + -16, 204, 20, new TranslationTextComponent("menu.returnToMenu"), (button2) ->
            {
                boolean flag = this.minecraft.isIntegratedServerRunning();
                boolean flag1 = this.minecraft.isConnectedToRealms();
                button2.active = false;
                this.minecraft.world.sendQuittingDisconnectingPacket();

                if (flag)
                {
                    this.minecraft.unloadWorld(new DirtMessageScreen(new TranslationTextComponent("menu.savingLevel")));
                }
                else {
                    this.minecraft.unloadWorld();
                }

                if (flag)
                {
                    this.minecraft.displayGuiScreen(new MainMenuScreen());
                }
                else if (flag1)
                {
                    RealmsBridgeScreen realmsbridgescreen = new RealmsBridgeScreen();
                    realmsbridgescreen.func_231394_a_(new MainMenuScreen());
                }
                else {
                    this.minecraft.displayGuiScreen(new MultiplayerScreen(new MainMenuScreen()));
                }
            }));
            
            if (!this.minecraft.isIntegratedServerRunning())
            {
                button1.setMessage(new TranslationTextComponent("menu.disconnect"));
            }
        }
    }
    
    private void disconnect(Button button) {
    	boolean flag = this.minecraft.isIntegratedServerRunning();
        boolean flag1 = this.minecraft.isConnectedToRealms();
        button.active = false;
        this.minecraft.world.sendQuittingDisconnectingPacket();

        if (flag)
        {
            this.minecraft.unloadWorld(new DirtMessageScreen(new TranslationTextComponent("menu.savingLevel")));
        }
        else {
            this.minecraft.unloadWorld();
        }

        if (rock.isPanic()) {
        	if (flag)
            {
                this.minecraft.displayGuiScreen(new MainMenuScreen());
            }
            else if (flag1)
            {
                RealmsBridgeScreen realmsbridgescreen = new RealmsBridgeScreen();
                realmsbridgescreen.func_231394_a_(new MainMenuScreen());
            }
            else {
                this.minecraft.displayGuiScreen(new MultiplayerScreen(new MainMenuScreen()));
            }
        } else {
        	mc.displayGuiScreen(Page.MAIN.getScreen());
        }
    }

    public void tick()
    {
        super.tick();
    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks)
    {
    	
    	if (!rock.isPanic()) {
    		if (this.isFullMenu)
            {
                this.renderBackground(matrixStack);
        		bold.get(20).draw(matrixStack, title, width/2-bold.get(20).getWidth(title)/2F, 40, FixColor.WHITE);
            }
            else
            {
        		bold.get(20).draw(matrixStack, title, width/2-bold.get(20).getWidth(title)/2F, 40, FixColor.WHITE);
            }
    		
    		String play = "Вы наиграли " + TextUtility.formatTime(rock.getUser().getPlaytime() + rock.getUser().getPlayed().getElapsed());
    		String session = "За эту сессию " + TextUtility.formatTime(rock.getUser().getPlaytime() + rock.getUser().getPlayed().getElapsed() - rock.getUser().getStartTime());
    		bold.get(20).draw(matrixStack, play, width/2-bold.get(20).getWidth(play)/2F, 5, FixColor.WHITE);
    		bold.get(20).draw(matrixStack, session, width/2-bold.get(20).getWidth(session)/2F, 18, FixColor.WHITE.alpha(0.7f));
    		InventoryScreen.drawEntityOnScreen(this.width / 2, this.height / 4+45, 30, (float) -3.298665, (float) 4.6999803, this.minecraft.player);
    		
    	} else {
    		if (this.isFullMenu)
            {
                this.renderBackground(matrixStack);
                drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 40, 16777215);
            }
            else
            {
                drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 10, 16777215);
            }
    	}

        super.render(matrixStack, mouseX, mouseY, partialTicks);
        FrameFreeze.save();
    }
}
