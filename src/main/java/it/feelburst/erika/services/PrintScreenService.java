package it.feelburst.erika.services;

import java.util.concurrent.ScheduledFuture;

public interface PrintScreenService {
	public void printScreen();
	public ScheduledFuture<?> schedulePrintScreen(
		long millis,
		Runnable onStartCallaback,
		Runnable onCancelCallback);
}
