package it.feelburst.erika;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import javax.swing.SwingUtilities;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

@Configuration
public class Config {
	
	@Value("${logging.file.name}")
	private String logFileName;
	
	@Bean
	public FileSystemResource logFileResource() {
		return new FileSystemResource(logFileName);
	}
	
	@Bean
	public Executor awtEventQueueExecutor() {
		return new Executor() {
			@Override
			public void execute(Runnable command) {
				SwingUtilities.invokeLater(command);
			}
		};
	}
	
	@Bean
	public Robot robot() throws Exception {
		return new Robot();
	}
	
	@Bean
	public Rectangle mainBounds() {
		var env = GraphicsEnvironment.getLocalGraphicsEnvironment();
		var mainScreen = env.getDefaultScreenDevice();
		var mainBounds = mainScreen.getDefaultConfiguration().getBounds();
		return mainBounds;
	}
	
	@Bean
	public ScheduledExecutorService scheduler() {
		return Executors.newScheduledThreadPool(4);
	}

}
