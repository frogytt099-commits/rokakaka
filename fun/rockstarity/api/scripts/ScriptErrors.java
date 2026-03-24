package fun.rockstarity.api.scripts;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum ScriptErrors {
	TYPE_MISSMATCH("argument type mismatch", "Неверный тип аргумента"),
	NIL_VALUE("attempt to index ? (a nil value)", "Пустое значение");
	
	@Getter
	private final String orig, ru;
}