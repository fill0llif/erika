package it.feelburst.erika.services;

import java.io.File;

public interface DataService {
	public File getSaveDirectory();
	public File updateSaveDirectory(File newValue);
}
