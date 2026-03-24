package fun.rockstarity.client.commands;

import org.checkerframework.checker.units.qual.m;

import fun.rockstarity.api.commands.CmdInfo;
import fun.rockstarity.api.commands.Command;
import fun.rockstarity.api.commands.CommandParameter;
import fun.rockstarity.api.configs.ConfigsHandler;
import fun.rockstarity.api.helpers.secure.Web;
import ru.kotopushka.j2c.sdk.annotations.NativeInclude;

/**
 * @author ConeTin
 * @since 9 дек. 2023 г.
 */
@NativeInclude
@CmdInfo(names={"cfg","cfgs","config","configs", "кфг", "конфиг", "сап"}, desc="Позволяет управлять конфигами")
public class ConfigsCommand extends Command {
	
	CommandParameter list = new CommandParameter(this, "list", "дшые");
	CommandParameter save = new CommandParameter(this, "save", "create", "add", "сохранить", "ыфму");
	CommandParameter load = new CommandParameter(this, "load", "use", "использовать", "дщфв");
	CommandParameter del = new CommandParameter(this, "delete", "remove", "del", "удалить", "вудуеу");
	CommandParameter dir = new CommandParameter(this, "dir", "direction");
	CommandParameter reset = new CommandParameter(this, "reset", "default", "сброс", "дефолт");
	
	@Override
	public void execute(String[] args) {
		ConfigsHandler handler = rock.getConfigHandler();
		
		if (contains(args[0], save))
			handler.save(args.length > 1 ? args[1] : handler.getCurrent(), false);
		else if (contains(args[0], load))
			if (args.length > 2) {
				handler.load(args[1], args[2]);
			} else {
				handler.load(args.length > 1 ? args[1] : handler.getCurrent());
			}
		else if (contains(args[0], del))
			handler.delete(args.length > 1 ? args[1] : handler.getCurrent());
		else if (contains(args[0], list))
			handler.list();
		else if (contains(args[0], dir))
			Web.openWebpage("https://rockstar.moscow/profile");
		else if (contains(args[0], reset)) {
			handler.resetToDefault();
		}
	}
}
