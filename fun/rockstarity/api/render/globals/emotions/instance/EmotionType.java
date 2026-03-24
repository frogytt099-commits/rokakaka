package fun.rockstarity.api.render.globals.emotions.instance;

import lombok.Getter;

/**
 * @author ConeTin
 * @since 6 авг. 2024 г.
 */

public enum EmotionType {
	DEB("deb", "Деб"),
	FLOSS("floss", "Флосс"),
    MASTURBATE("masturbate", "Мастурбация"),
    HELLO("hello", "Приветствие"),
   // CONDITIONS("conditions", "На кондициях"),
    GET_GRIDDY("get_griddy", "\"Get Griddy\""),
	HAPPY("happy", "Радость");
//	CRY("masturbate", "Мастурбация"),
//	CLAP("masturbate", "Мастурбация");
	
	@Getter
	private String name, localized;
	
	EmotionType(String name, String localized) {
		this.name = name;
		this.localized = localized;
	}
	
	public static EmotionType getFromName(String name) {
		for (EmotionType type : EmotionType.values()) {
    		if (type.getName().equals(name)) return type;
		}
		
		return DEB;
	}
	
}
