package it.feelburst.erika.services.impl;

import java.awt.Rectangle;
import java.awt.Robot;
import java.io.File;
import java.util.Queue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.feelburst.erika.services.PrintScreenService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DefaultPrintScreenService
	implements PrintScreenService {
	
	@Autowired
	private Robot robot;
	
	@Autowired
	private Rectangle mainBounds;
	
	@Autowired
	private Queue<File> fileHolder;
	
	@Autowired
	private Queue<ScheduledFuture<?>> scheduledPrintScreenHolder;
	
	@Autowired
	private ScheduledExecutorService scheduler;
	
	@Override
	public void printScreen() {
		var dir = fileHolder.peek();
		if (dir != null) {
			if (dir.exists()) {
				var ss = robot.createScreenCapture(mainBounds);
				var filename = String.format("%d.png", System.currentTimeMillis());
				var ssFile = new File(dir.getPath(),filename);
				try {
					ImageIO.write(ss,"png",ssFile);
					log.info("Image '{}' saved in {}",filename,dir.getPath());
				} catch (Exception ex) {
					log.error("An error occured on image save: {}",ex.getMessage());
				}
			} else {
				log.error("Can't print screen. Save directory selected doesn't exist.");
			}
		} else {
			log.warn("Can't print screen. No save directory found.");
		}
	}
	
	@Override
	public ScheduledFuture<?> schedulePrintScreen(
		long millis,
		Runnable onStartCallaback,
		Runnable onCancelCallback) {
		var dir = fileHolder.peek();
		if (dir != null) {
			if (dir.exists()) {
				if (scheduledPrintScreenHolder.peek() != null) {
					var ssss = scheduledPrintScreenHolder.remove();
					log.info("Attempting to cancel the scheduled print screen...");
					ssss.cancel(true);
					log.info("Scheduled print screen cancelled");
					onCancelCallback.run();
					return null;
				} else {
					log.info("Scheduling print screen every {} ms...",millis);
					var scheduledPrintScreen = scheduler.scheduleAtFixedRate(
						this::printScreen,
						0,
						millis,
						TimeUnit.MILLISECONDS);
					if (!scheduledPrintScreenHolder.offer(scheduledPrintScreen)) {
						log.error("An error occured on scheduled print screen state save");
					}
					onStartCallaback.run();
					return scheduledPrintScreen;
				}
			} else {
				log.error("Can't schedule print screen. Save directory selected doesn't exist.");
				return null;
			}
		} else {
			log.warn("Can't schedule print screen. No save directory found.");
			return null;
		}
	}
	
}
