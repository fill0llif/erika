package it.feelburst.erika.events;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateSchedulePrintScreenStateEvent {
	private String text;
}
