package fun.rockstarity.api.connection;

import java.io.IOException;
import java.util.Map;

import fun.rockstarity.api.render.color.FixColor;
import fun.rockstarity.api.secure.Debugger;
import lombok.experimental.UtilityClass;
import ru.kotopushka.antiautistleak.obfuscator.includes.annotations.compile.ReleaseCompileToNativeCalls;

/**
 * @author Malecharik
 * @since 26 мая 2024 г. 23:29:18
 */

@ReleaseCompileToNativeCalls
@UtilityClass
public class WebHookControl {
	private WebHook webhooks;
	
	public void logs(String title, String desc, FixColor color, Map<String, String> params) {
		if (webhooks == null) {
			String webhookUrl = System.getenv("DISCORD_WEBHOOK_URL");
			if (webhookUrl == null || webhookUrl.isEmpty()) return;
			webhooks = new WebHook(webhookUrl);
		}
		
		try {
			WebHook.EmbedObject embed = null;
			webhooks.clearEmbeds();
			webhooks.addEmbed(embed = new WebHook.EmbedObject().setTitle(title).setDescription(desc).setColor(color));
            
            for (String str : params.keySet()) {
            	if (str.equals("avatar"))
            		embed.setImage(params.get(str));
            	else
            		embed.addField(str, params.get(str), true);
            }

            webhooks.execute();
        } catch (IOException e) {
        	Debugger.print(e);
        }
	}
}
