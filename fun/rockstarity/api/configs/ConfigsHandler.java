package fun.rockstarity.api.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.google.gson.GsonBuilder;

import fun.rockstarity.api.IAccess;
import fun.rockstarity.api.autobuy.logic.items.AutoBuyItem;
import fun.rockstarity.api.autobuy.logic.items.MinecraftItem;
import fun.rockstarity.api.binds.Bind;
import fun.rockstarity.api.binds.BindType;
import fun.rockstarity.api.events.EventHandler;
import fun.rockstarity.api.helpers.game.Chat;
import fun.rockstarity.api.helpers.player.Player;
import fun.rockstarity.api.helpers.secure.KeyGeneration;
import fun.rockstarity.api.helpers.secure.Web;
import fun.rockstarity.api.helpers.system.ThreadManager;
import fun.rockstarity.api.modules.Category;
import fun.rockstarity.api.modules.Module;
import fun.rockstarity.api.modules.settings.Setting;
import fun.rockstarity.api.modules.settings.list.CheckBox;
import fun.rockstarity.api.modules.settings.list.ColorPicker;
import fun.rockstarity.api.modules.settings.list.Input;
import fun.rockstarity.api.modules.settings.list.ItemSelect;
import fun.rockstarity.api.modules.settings.list.Mode;
import fun.rockstarity.api.modules.settings.list.Position;
import fun.rockstarity.api.modules.settings.list.Select;
import fun.rockstarity.api.modules.settings.list.Select.Element;
import fun.rockstarity.api.modules.settings.list.Slider;
import fun.rockstarity.api.render.color.FixColor;
import fun.rockstarity.api.render.ui.alerts.Alert;
import fun.rockstarity.api.render.ui.alerts.AlertType;
import fun.rockstarity.api.render.ui.clickgui.esp.ESPElement;
import fun.rockstarity.api.render.ui.draggables.Draggable;
import fun.rockstarity.api.scripts.Script;
import fun.rockstarity.api.secure.Debugger;
import fun.rockstarity.client.commands.MacroCommand;
import fun.rockstarity.client.commands.ScoreCommand;
import fun.rockstarity.client.modules.render.Interface;
import fun.rockstarity.client.modules.render.Interface.UIElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.text.TextFormatting;
import ru.kotopushka.antiautistleak.obfuscator.includes.annotations.compile.ReleaseCompileToNativeCalls;

/**
 * @author ConeTin
 * @since 9 дек. 2023 г.
 */

// ЧТО НАХУЙ ТУТ ПРОИСХОДИТ
// TODO Rewrite to updated json api 02.02.2025
@ReleaseCompileToNativeCalls
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigsHandler implements IAccess {
	
	@Getter
	final ConfigWindow window = new ConfigWindow(new ConfigWrapper());
	
	@Getter @Setter
	String current = "default";
	Alert alert;
	
	public void save(String name, boolean silent) {
		if (name.length() > 20) {
			name = name.substring(0, 19);
		}
		
		final String finalName = name;
		String user = rock.getUser().getName();
		
		alert = silent ? null : rock.getAlertHandler().alert("Сохраняем ваш конфиг", AlertType.WAIT);
		
		ThreadManager.run(() -> {
			JSONObject config = new JSONObject();
			JSONObject mods = new JSONObject();

			List<Module> modules = new ArrayList<>();
			
			rock.getModules().values().forEach(mod -> modules.add(mod));
			for (Script script : rock.getScriptHandler().getEnabledScripts()) {
				script.getScriptModules().forEach(mod -> modules.add(mod));
			}
			
			for (fun.rockstarity.api.modules.Module mod : modules) {
				JSONObject module = new JSONObject();

				for (Setting set : mod.getSettings()) {
					JSONObject setting = new JSONObject();
					
					saveSetting(set, setting);
					
					if (set instanceof Select select) {
						JSONObject selects = new JSONObject();
						for (Select.Element elmt : select.getElements()) {
							JSONObject binds = new JSONObject();
							for (Bind bind : elmt.getBinds()) {
								binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
							}
							
							selects.put(elmt.getName(), binds);
						}
						setting.put("selects", selects);
					}
					
					JSONObject binds = new JSONObject();
					for (Bind bind : set.getBinds()) {
						binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
					}
					
					setting.put("binds", binds);
					module.put(set.getName(), setting);
				}
				
				JSONObject binds = new JSONObject();
				for (Bind bind : mod.getBinds()) {
					binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
				}
				module.put("binds", binds);
				module.put("enabled", mod.get());
				mods.put(mod.getInfo().name(), module);
			}
			config.put("mods", mods);

			
			JSONObject hud = new JSONObject();

			for (Element element : rock.getModules().get(Interface.class).getElements().getElements()) {
				UIElement ui = (UIElement) element;
				
				JSONObject elmt = new JSONObject();

				for (Setting set : ui.getSettings()) {
					JSONObject setting = new JSONObject();
					
					if (!(set.getParent() instanceof UIElement parent)) return;
					
					saveSetting(set, setting);
					
					JSONObject binds = new JSONObject();
					for (Bind bind : set.getBinds()) {
						binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
					}
					setting.put("binds", binds);
					elmt.put(set.getName(), setting);
				}
				
				hud.put(element.getName(), elmt);
			}
			
			config.put("ui", hud);

			
			JSONObject esp = new JSONObject();
			
			for (ESPElement elmt : rock.getEspSettingsHandler().getEspElements()) {
				JSONObject element = new JSONObject();
				element.put("active", elmt.isActive());
				element.put("direction", elmt.getDirection());
				esp.put(elmt.getName(), element);
			}
			
			config.put("esp", esp);
			
			try {
				JSONArray itemsArray = new JSONArray();
				
				for (AutoBuyItem item : rock.getAutoBuy().getItems()) {
		            itemsArray.add(item.toJson());
		        }
				
		        config.put("items", itemsArray);
			} catch (Exception e) {
				Debugger.print(e);
			}
			
			String code = new GsonBuilder().setPrettyPrinting().create().toJson(config);
			
			HashMap<String, String> map = new HashMap<>();
			
			map.put("id", KeyGeneration.encrypt("" + rock.getUser().getId()));
			map.put("cfgname", KeyGeneration.encrypt(finalName));
			map.put("code", KeyGeneration.encrypt(code));
			//if (rock.isDebugging())
			//	System.out.println(code);
			
			if (silent) {
				Web.protectedPostRequest(map, "https://rockstar.moscow/api/v1/premium/client/config/save.php");
			} else {
				try {
					rock.getAlertHandler().alert(KeyGeneration.decrypt(Web.protectedPostRequest(map, "https://rockstar.moscow/api/v1/premium/client/config/save.php")), AlertType.INFO);
				} catch (Exception e) {
				}
				alert.hide();
			}
			
			current = finalName;
		});
	}
	
	public void load(String name) {
		load(name, false);
	}
	
	public void resetToDefault() {
	    for (Module mod : rock.getModules().values()) {
	    	if (mod.getInfo().name().contains("ClickGui")) continue;
	        mod.set(false);
	        for (Setting set : mod.getSettings()) {
	            set.reset();
	        }
	        mod.getBinds().clear();
	    }
	    for (Script script : rock.getScriptHandler().getScripts()) {
	        script.setEnabled(false);
	    }
	    
	    for (ESPElement elmt : rock.getEspSettingsHandler().getEspElements()) {
	        elmt.setActive(false);
	        elmt.setDirection(0);
	    }
	    
	    for (Element element : rock.getModules().get(Interface.class).getElements().getElements()) {
	        UIElement ui = (UIElement) element;
	        for (Setting set : ui.getSettings()) {
	            set.getBinds().clear();
	        }
	    }
	    
	    MacroCommand.getMacroses().clear();
	    ScoreCommand.getScores().clear();
	    rock.getFriendsHandler().getFriends().clear();
	    rock.getTargetHandler().getTarget().clear();
	    rock.getAutoBuy().getItems().clear();
	    rock.setCfgToLoad("default");
	    EventHandler.resetConfig();
	}
	
	public void load(String name, boolean silent) {
		String user = rock.getUser().getName();
		
		ThreadManager.run(() -> {
			Alert alert = null;
			
			if (!silent) {
				alert = rock.getAlertHandler().alert("Загружаем ваш конфиг", AlertType.WAIT);
			}
			
			boolean loadBinds = window.getElement().getLoadBinds().get() || !Player.isInGame();
			
			try {
				HashMap<String, String> data = new HashMap<>();
				data.put("id", KeyGeneration.encrypt("" + rock.getUser().getId()));
				data.put("cfgname", KeyGeneration.encrypt(name));

				String content = null;
				while (content == null) {
					try {
						content = Web.protectedPostRequest(data, "https://rockstar.moscow/api/v1/premium/client/config/load.php");
					} catch (Exception e) {
						Debugger.print(e);
					}
				}
				
				String req = content.trim();
				String code = KeyGeneration.decrypt(req);

				JSONObject config = null;
				try {
					JSONParser parser = new JSONParser();
					config = (JSONObject) parser.parse(code);
					
					for (fun.rockstarity.api.modules.Module mod : rock.getModules().values()) {
						if (loadBinds)
						mod.getBinds().clear();
					}
				} catch (Exception e) {
					Debugger.print(e);
					if (!silent)
						alert.hide();
					rock.getAlertHandler().alert("Ошибка при загрузке", AlertType.ERROR);
					return;
				}
				
				List<Module> modules = new ArrayList<>();
				
				rock.getModules().values().forEach(mod -> modules.add(mod));
				for (Script script : rock.getScriptHandler().getEnabledScripts()) {
					script.getScriptModules().forEach(mod -> modules.add(mod));
				}
				
				for (fun.rockstarity.api.modules.Module mod : modules) {
					boolean next = false;
					
					if (Player.isInGame())
					for (Select.Element elmt : window.getElement().getCategories().getElements()) {
						if (mod.getInfo().type().getDisplayName().equals(elmt.getName()) && !elmt.get()) {
							next = true;
						}
					}

					if (next) continue;
					
					JSONObject mods = (JSONObject) ((JSONObject) config.get("mods")).get(mod.getInfo().name());

					for (Setting set : mod.getSettings()) {
						if (loadBinds)
						set.getBinds().clear();
						try {
							loadSetting(set, mods);
							
							if (set instanceof Select select) {
								JSONObject selects = (JSONObject) ((JSONObject) mods.get(set.getName())).get("selects");
								for (Select.Element elmt : select.getElements()) {
									if (loadBinds)
									elmt.getBinds().clear();
									JSONObject binds = (JSONObject) selects.get(elmt.getName());

									if (loadBinds)
									for (Object bind : binds.keySet()) {
										elmt.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
									}
								}
							}
							
							JSONObject binds = (JSONObject) ((JSONObject) mods.get(set.getName())).get("binds");

							if (loadBinds)
							for (Object bind : binds.keySet()) {
								set.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
							}
						} catch (Exception e) {
						}
					}
					
					if (mod instanceof Interface interfaceMod && !config.containsKey("ui")) {
						for (Element element : interfaceMod.getElements().getElements()) {
							UIElement ui = (UIElement) element;
							
							for (Setting set : ui.getSettings()) {
								if (loadBinds)
								set.getBinds().clear();
								try {
									if (!(set.getParent() instanceof UIElement parent)) return;
									
									loadSetting(set, mods);
									
									JSONObject binds = (JSONObject) ((JSONObject) mods.get(set.getName())).get("binds");

									if (loadBinds)
									for (Object bind : binds.keySet()) {
										set.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
									}
								} catch (Exception e) {
								}
							}
						}
					}

					try {
						JSONObject binds = (JSONObject) mods.get("binds");

						if (loadBinds)
						for (Object bind : binds.keySet()) {
							mod.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
						}
					
						mod.set((boolean) mods.get("enabled"));
					} catch (Exception e) {
						Debugger.print(e);
					}
				}
				boolean next = false;
				if (Player.isInGame())
					for (Select.Element elmt : window.getElement().getCategories().getElements()) {
						if (Category.RENDER.getDisplayName().equals(elmt.getName()) && !elmt.get()) {
							next = true;
						}
					}
				
				if (!next)
				try {
					JSONObject hud = (JSONObject) config.get("ui");
					
					for (Element element : rock.getModules().get(Interface.class).getElements().getElements()) {
						UIElement ui = (UIElement) element;
						
						JSONObject elmt = (JSONObject) hud.get(element.getName());
						
						for (Setting set : ui.getSettings()) {
							if (loadBinds)
							set.getBinds().clear();
							try {
								if (!(set.getParent() instanceof UIElement parent)) return;
								
								loadSetting(set, elmt);
								
								JSONObject binds = (JSONObject) ((JSONObject) elmt.get(set.getName())).get("binds");

								if (loadBinds)
								for (Object bind : binds.keySet()) {
									set.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
								}
							} catch (Exception e) {
							}
						}
					}
				} catch (Exception e) {
					Debugger.print(e);
				}
				
				try {
					JSONObject esp = (JSONObject) config.get("esp");
					
					for (ESPElement elmt : rock.getEspSettingsHandler().getEspElements()) {
						JSONObject element = (JSONObject) esp.get(elmt.getName());
						
						elmt.setDirection((int) (long) element.get("direction"));
						elmt.setActive((boolean) element.get("active"));
					}
				} catch (Exception e) {
					Debugger.print(e);
				}
				
				try {
	               	rock.getAutoBuy().getItems().clear();

					JSONArray itemsArray = (JSONArray) config.get("items");
			        if (itemsArray != null) {
			            for (Object itemObj : itemsArray) {
			                JSONObject itemJson = (JSONObject) itemObj;
			                AutoBuyItem item = AutoBuyItem.fromJson(itemJson);
			               	rock.getAutoBuy().getItems().add(item);
			            }
			        }
				} catch (Exception e) {
					Debugger.print(e);
				}
		        
				if (!silent)
					rock.getAlertHandler().alert("Конфиг загружен", AlertType.INFO);
				EventHandler.resetConfig();
				current = name;

			} catch (Exception e) {
				Debugger.print(e);
				rock.getAlertHandler().alert("Ошибка при загрузке", AlertType.ERROR);
			}
			if (!silent)
				alert.hide();
		});
	}
	
	public void load(String name, String module) {
		String user = rock.getUser().getName();
		
		ThreadManager.run(() -> {
			Alert alert = null;
			
			alert = rock.getAlertHandler().alert("Загружаем модуль из конфига", AlertType.WAIT);
			
			try {
				HashMap<String, String> data = new HashMap<>();
				data.put("id", KeyGeneration.encrypt("" + rock.getUser().getId()));
				data.put("cfgname", KeyGeneration.encrypt(name));

				String req = Web.protectedPostRequest(data, "https://rockstar.moscow/api/v1/premium/client/config/load.php").trim();
				String code = KeyGeneration.decrypt(req);

				JSONObject config = null;
				try {
					JSONParser parser = new JSONParser();
					config = (JSONObject) parser.parse(code);
				} catch (Exception e) {
					Debugger.print(e);
					alert.hide();
					rock.getAlertHandler().alert("Ошибка при загрузке", AlertType.ERROR);
					return;
				}
				
				List<Module> modules = new ArrayList<>();
				
				rock.getModules().values().forEach(mod -> modules.add(mod));
				for (Script script : rock.getScriptHandler().getEnabledScripts()) {
					script.getScriptModules().forEach(mod -> modules.add(mod));
				}
				
				for (fun.rockstarity.api.modules.Module mod : modules) {
					if (!mod.getInfo().name().equalsIgnoreCase(module)) continue;
					
					boolean next = false;
					
					if (Player.isInGame())
					for (Select.Element elmt : window.getElement().getCategories().getElements()) {
						if (mod.getInfo().type().getDisplayName().equals(elmt.getName()) && !elmt.get()) {
							next = true;
						}
					}

					if (next) continue;
					
					JSONObject mods = (JSONObject) ((JSONObject) config.get("mods")).get(mod.getInfo().name());

					for (Setting set : mod.getSettings()) {
						try {
							loadSetting(set, mods);
						} catch (Exception e) {
						}
					}
					
					if (mod instanceof Interface interfaceMod && !config.containsKey("ui")) {
						for (Element element : interfaceMod.getElements().getElements()) {
							UIElement ui = (UIElement) element;
							
							for (Setting set : ui.getSettings()) {
								try {
									if (!(set.getParent() instanceof UIElement parent)) return;
									
									loadSetting(set, mods);
									
									JSONObject binds = (JSONObject) ((JSONObject) mods.get(set.getName())).get("binds");
								} catch (Exception e) {
								}
							}
						}
					}

					try {
						mod.set((boolean) mods.get("enabled"));
					} catch (Exception e) {
						Debugger.print(e);
					}
				}
				
				if (module.equalsIgnoreCase("Interface")) {
					try {
						JSONObject hud = (JSONObject) config.get("ui");
						
						for (Element element : rock.getModules().get(Interface.class).getElements().getElements()) {
							UIElement ui = (UIElement) element;
							
							JSONObject elmt = (JSONObject) hud.get(element.getName());
							
							for (Setting set : ui.getSettings()) {
								try {
									if (!(set.getParent() instanceof UIElement parent)) return;
									
									loadSetting(set, elmt);
								} catch (Exception e) {
								}
							}
						}
					} catch (Exception e) {
						Debugger.print(e);
					}
				}
				
				if (module.equalsIgnoreCase("ESP")) {
					try {
						JSONObject esp = (JSONObject) config.get("esp");
						
						for (ESPElement elmt : rock.getEspSettingsHandler().getEspElements()) {
							JSONObject element = (JSONObject) esp.get(elmt.getName());
							
							elmt.setDirection((int) (long) element.get("direction"));
							elmt.setActive((boolean) element.get("active"));
						}
					} catch (Exception e) {
						Debugger.print(e);
					}
				}
				
				if (module.equalsIgnoreCase("AutoBuy")) {
					try {
		               	rock.getAutoBuy().getItems().clear();

						JSONArray itemsArray = (JSONArray) config.get("items");
				        if (itemsArray != null) {
				            for (Object itemObj : itemsArray) {
				                JSONObject itemJson = (JSONObject) itemObj;
				                AutoBuyItem item = AutoBuyItem.fromJson(itemJson);
				               	rock.getAutoBuy().getItems().add(item);
				            }
				        }
					} catch (Exception e) {
						Debugger.print(e);
					}
				}
		        
				rock.getAlertHandler().alert("Модуль из конфига загружен", AlertType.INFO);
				EventHandler.resetConfig();
				//current = name;

			} catch (Exception e) {
				Debugger.print(e);
				rock.getAlertHandler().alert("Ошибка при загрузке", AlertType.ERROR);
			}
			alert.hide();
		});
	}
	
	public void delete(String name) {
		String user = rock.getUser().getName();
		
		Alert alert = rock.getAlertHandler().alert("Удаляем ваш конфиг", AlertType.WAIT);
		
		ThreadManager.run(() -> {
			HashMap<String, String> map = new HashMap<>();
			
			map.put("id", KeyGeneration.encrypt("" + rock.getUser().getId()));
			map.put("cfgname", KeyGeneration.encrypt(name));
			
			try {
				rock.getAlertHandler().alert(KeyGeneration.decrypt(Web.protectedPostRequest(map, "https://rockstar.moscow/api/v1/premium/client/config/delete.php").trim()), AlertType.INFO);
			} catch (Exception e) {
				// TODO: handle exception
			}
			alert.hide();
		});
	}
	
	public void list() {
		String user = rock.getUser().getName();
		
		Alert alert = rock.getAlertHandler().alert("Получаем список конфигов", AlertType.WAIT);
		
		ThreadManager.run(() -> {
			HashMap<String, String> map = new HashMap<>();
			
			map.put("id", KeyGeneration.encrypt("" + rock.getUser().getId()));
			
			String str = Web.protectedPostRequest(map, "https://rockstar.moscow/api/v1/premium/client/config/list.php").trim() + "";
			try {
				if (str.contains("PHP_EOL")) {
					String[] msgs = str.split("PHP_EOL");
					int i = 0;
					for (String cfg : msgs) {
						if (cfg.contains("[")) {
							Chat.msg(TextFormatting.AQUA + "[Rockstar] " + TextFormatting.RESET + cfg, String.format("%sЗагрузить конфиг %s%s", TextFormatting.WHITE, TextFormatting.UNDERLINE, cfg.split("§f")[1]), () -> {
								clicked(cfg);
							});
						} else {
							Chat.msg(cfg);
						}
					}
				} else {
					mc.player.addChatMessage(TextFormatting.AQUA + "[Rockstar] " + TextFormatting.RESET + str);
				}
				rock.getAlertHandler().alert("Список получен", AlertType.INFO);
			} catch (Exception e) {
				rock.getAlertHandler().alert("Ошибка при получении списка", AlertType.ERROR);
				Debugger.print(e);
			}
			alert.hide();
		});
	}
	
	private void clicked(String cfg) {
		load(cfg.split("§f")[1]);
	}
	
	// Доп методы
	public void saveSetting(Setting set, JSONObject setting) {
		if (set instanceof Input) {
			setting.put("value", ((Input) set).get());
		}
		
		if (set instanceof CheckBox) {
			setting.put("value", ((CheckBox) set).get());
			setting.put("bind-value", ((CheckBox) set).bind());
		}

		if (set instanceof Mode mode) {
			setting.put("value", ((Mode) set).getMode().getName());
			setting.put("bind-value", ((Mode) set).bind().getName());
			
			for (Mode.Element elmt : mode.getElements()) {
				if (elmt.hasSettings()) {
					JSONObject settings = new JSONObject();
					
					for (Setting set1 : elmt.getSettings()) {
						JSONObject setting1 = new JSONObject();
						
						saveSetting(set1, setting1);
						
						if (set1 instanceof Select select) {
							JSONObject selects = new JSONObject();
							for (Select.Element elmt1 : select.getElements()) {
								JSONObject binds = new JSONObject();
								for (Bind bind : elmt1.getBinds()) {
									binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
								}
								
								selects.put(elmt1.getName(), binds);
							}
							setting1.put("selects", selects);
						}
						
						JSONObject binds = new JSONObject();
						for (Bind bind : set1.getBinds()) {
							binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
						}
						
						setting1.put("binds", binds);
						settings.put(set1.getName(), setting1);
					}
					
					setting.put(elmt.getName() + "-settings", settings);
				}
			}
		}
		
		if (set instanceof ColorPicker picker) {
			JSONObject colors = new JSONObject();
			
			for (FixColor color : picker.getColors()) {
				colors.put(picker.getColors().indexOf(color), color.getRed() + ":" + color.getGreen() + ":" + color.getBlue());
			}
			
			setting.put("value", colors);
			setting.put("client", picker.isClient());
		}

		if (set instanceof Select sel) {
			JSONObject select = new JSONObject();
			for (Element elmt : ((Select) set).getElements()) {
				select.put(elmt.getName(), elmt.get());
			}
			setting.put("value", select);

			for (Element elmt : sel.getElements()) {
				if (elmt.hasSettings()) {
					JSONObject settings = new JSONObject();
					
					for (Setting set1 : elmt.getSettings()) {
						JSONObject setting1 = new JSONObject();
						
						saveSetting(set1, setting1);
						
						if (set1 instanceof Select select1) {
							JSONObject selects = new JSONObject();
							for (Select.Element elmt1 : select1.getElements()) {
								JSONObject binds = new JSONObject();
								for (Bind bind : elmt1.getBinds()) {
									binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
								}
								
								selects.put(elmt1.getName(), binds);
							}
							setting1.put("selects", selects);
						}
						
						JSONObject binds = new JSONObject();
						for (Bind bind : set1.getBinds()) {
							binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
						}
						
						setting1.put("binds", binds);
						settings.put(set1.getName(), setting1);
					}
					
					setting.put(elmt.getName() + "-settings", settings);
				}
			}
		}

		if (set instanceof Slider) {
			setting.put("value", ((Slider) set).get());
			setting.put("bind-value", ((Slider) set).bind());
		}
		
		if (set instanceof Position) {
			setting.put("value", ((Position) set).getX() + ":" + ((Position) set).getY());
			setting.put("bind-value", ((Position) set).getBindX() + ":" + ((Position) set).getBindY());
		}
		
		if (set instanceof ItemSelect sel) {
			JSONObject select = new JSONObject();
			for (MinecraftItem elmt : sel.getItems()) {
				select.put(elmt.getName(), true);
			}
			setting.put("value", select);
		}
		
		if (set.hasSettings()) {
			for (Setting set1 : set.getSettings()) {
				JSONObject setting1 = new JSONObject();
				
				saveSetting(set1, setting1);
				
				if (set1 instanceof Select select) {
					JSONObject selects = new JSONObject();
					for (Select.Element elmt : select.getElements()) {
						JSONObject binds = new JSONObject();
						for (Bind bind : elmt.getBinds()) {
							binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
						}
						
						selects.put(elmt.getName(), binds);
					}
					setting1.put("selects", selects);
				}
				
				JSONObject binds = new JSONObject();
				for (Bind bind : set1.getBinds()) {
					binds.put(bind.getKey() + ":" + bind.getScancode(), bind.getType().getName());
				}
				
				setting1.put("binds", binds);
				setting.put(set1.getName(), setting1);
			}
			
		}
	}
	
	// Лоад
	public void loadSetting(Setting set, JSONObject mods) {
		boolean loadBinds = window.getElement().getLoadBinds().get() || !Player.isInGame();
		
		if (set instanceof Input) {
			((Input) set).getInput().setText((String) ((JSONObject) mods.get(set.getName())).get("value"));
			((Input) set).set((String) ((JSONObject) mods.get(set.getName())).get("value"));
		}
		
		if (set instanceof CheckBox) {
			((CheckBox) set).set((boolean) ((JSONObject) mods.get(set.getName())).get("value"));
			((CheckBox) set).bind((boolean) ((JSONObject) mods.get(set.getName())).get("bind-value"));
		}

		if (set instanceof Mode mode) {
			((Mode) set).set((String) ((JSONObject) mods.get(set.getName())).get("value"));
			((Mode) set).bind((String) ((JSONObject) mods.get(set.getName())).get("bind-value"));
			
			for (Mode.Element elmt : mode.getElements()) {
				if (elmt.hasSettings()) {
					for (Setting set1 : elmt.getSettings()) {
						JSONObject setting1 = new JSONObject();
						
						JSONObject elmt1 = (JSONObject) ((JSONObject) mods.get(set.getName())).get(elmt.getName() + "-settings");
						
						loadSetting(set1, elmt1);

						if (loadBinds) {
							JSONObject binds = (JSONObject) ((JSONObject) elmt1.get(set1.getName())).get("binds");
							set1.getBinds().clear();
							for (Object bind : binds.keySet()) {
								set1.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
							}
						}
					}
					
				}
			}
		}
		
		if (set instanceof ColorPicker picker) {
			picker.getColors().clear();
			
			JSONObject colors = (JSONObject) ((JSONObject) mods.get(set.getName())).get("value");

			for (Object color : colors.values()) {
				String[] rgb = ((String)color + "").split(":");
				picker.add(new FixColor(Integer.parseInt(rgb[0]), Integer.parseInt(rgb[1]), Integer.parseInt(rgb[2])));
			}
			
			picker.set((boolean) ((JSONObject) mods.get(set.getName())).get("client"));
		}

		if (set instanceof Select) {
			JSONObject select = (JSONObject) ((JSONObject) mods.get(set.getName()));
			for (Element elmt : ((Select) set).getElements()) {
				elmt.set(((boolean) ((JSONObject)select.get("value")).get(elmt.getName())), true);
			}
			
			for (Element elmt : ((Select) set).getElements()) {
				if (elmt.hasSettings()) {
					for (Setting set1 : elmt.getSettings()) {
						try {
							JSONObject setting1 = new JSONObject();
							
							JSONObject elmt1 = (JSONObject) select.get(elmt.getName() + "-settings");

							loadSetting(set1, elmt1);

							if (loadBinds) {
								JSONObject binds = (JSONObject) ((JSONObject) elmt1.get(set1.getName())).get("binds");
								
								set1.getBinds().clear();
								for (Object bind : binds.keySet()) {
									set1.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
								}
							}
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				}
			}
		}

		if (set instanceof Slider) {
			((Slider) set).set(Float.parseFloat(((JSONObject) mods.get(set.getName())).get("value") + ""));
			((Slider) set).bind(Float.parseFloat(((JSONObject) mods.get(set.getName())).get("bind-value") + ""));
		}
		
		if (set instanceof Position) {
			((Position) set).x(Float.parseFloat((((JSONObject) mods.get(set.getName())).get("value") + "").split(":")[0]));
			((Position) set).y(Float.parseFloat((((JSONObject) mods.get(set.getName())).get("value") + "").split(":")[1]));
			
			((Position) set).bindX(Float.parseFloat((((JSONObject) mods.get(set.getName())).get("bind-value") + "").split(":")[0]));
			((Position) set).bindY(Float.parseFloat((((JSONObject) mods.get(set.getName())).get("bind-value") + "").split(":")[1]));
		}
		
		if (set instanceof ItemSelect sel) {
			JSONObject select = (JSONObject) ((JSONObject) mods.get(set.getName())).get("value");
			sel.getItems().clear();
			
			for (MinecraftItem elmt : Items.getMinecraftItems()) {
				if (select.get(elmt.getName()) != null)
					sel.getItems().add(elmt);
			}
		}

		if (set.hasSettings()) {
			for (Setting set1 : set.getSettings()) {
				JSONObject setting1 = new JSONObject();
				
				JSONObject elmt = (JSONObject) mods.get(set.getName());
				
				loadSetting(set1, elmt);

				if (loadBinds) {
					JSONObject binds = (JSONObject) ((JSONObject) elmt.get(set1.getName())).get("binds");

					set1.getBinds().clear();
					for (Object bind : binds.keySet()) {
						set1.getBinds().add(new Bind(Integer.parseInt((bind + "").split(":")[0]), Integer.parseInt((bind + "").split(":")[1]), BindType.get(binds.get(bind) + "")));
					}
				}
			}
			
		}
	}
	
}