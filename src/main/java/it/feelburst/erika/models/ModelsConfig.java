package it.feelburst.erika.models;

import java.io.File;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ScheduledFuture;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelsConfig {
	
	@Bean
	public Queue<File> fileHolder() throws Exception {
		return new ArrayBlockingQueue<File>(1);
	}
	
	@Bean
	public Queue<ScheduledFuture<?>> scheduledPrintScreenHolder() throws Exception {
		return new ArrayBlockingQueue<ScheduledFuture<?>>(1);
	}
	
}
