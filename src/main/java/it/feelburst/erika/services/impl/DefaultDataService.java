package it.feelburst.erika.services.impl;

import java.io.File;
import java.util.Queue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.feelburst.erika.services.DataService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DefaultDataService implements DataService {
	
	@Autowired
	private Queue<File> fileHolder;
	
	@Override
	public File getSaveDirectory() {
		return fileHolder.peek();
	}

	@Override
	public File updateSaveDirectory(File newValue) {
		var oldValue = fileHolder.poll();
		if (!fileHolder.offer(newValue)) {
			log.error("Can't update save directory");
		}
		return oldValue;
	}

}
