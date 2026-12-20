package it.feelburst.erika.events;

import java.io.File;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateSavedDirectoryStateEvent {
	private File file;
}
