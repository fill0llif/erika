package it.feelburst.erika.listeners;

import java.beans.PropertyChangeSupport;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.FileSystemResource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import it.feelburst.erika.events.AboutEvent;
import it.feelburst.erika.events.ExitEvent;
import it.feelburst.erika.events.LogFileEvent;
import it.feelburst.erika.events.PrintScreenEvent;
import it.feelburst.erika.events.SchedulePrintScreenEvent;
import it.feelburst.erika.events.SelectDirEvent;
import it.feelburst.erika.events.UpdateSavedDirectoryStateEvent;
import it.feelburst.erika.events.UpdateSchedulePrintScreenStateEvent;
import it.feelburst.erika.services.DataService;
import it.feelburst.erika.services.PrintScreenService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ApplicationListener {
	
	@Autowired
	private JFrame window;
	
	@Autowired
	private JDialog consoleDialog;
	
	@Autowired
	private PropertyChangeSupport dirButtonSupport;
	
	@Autowired
	private JTextField dirField;
	
	@Autowired
	private JFileChooser dirChooser;
	
	@Autowired
	private JTextArea consoleTextArea;
	
	@Autowired
	private JButton schedulePrintScreenButton;
	
	@Autowired
	private PropertyChangeSupport schedulePrintScreenButtonSupport;
	
	@Autowired
	private JTextField millisField;
	
	@Autowired
	private FileSystemResource logFileResource;
	
	@Autowired
	private ScheduledExecutorService scheduler;
	
	@Autowired
	private DataService dataService;
	
	@Autowired
	private PrintScreenService printScreenService;

	@EventListener
	@Async("awtEventQueueExecutor")
	public void onExitPressed(ExitEvent event) {
		window.dispose();
	}
	
	@EventListener
	@Async("awtEventQueueExecutor")
	public void onAboutPressed(AboutEvent event) {
		JOptionPane.showMessageDialog(
			window, 
			"Erika\r\nVersion 1.0.0\r\n",
			"About",
			JOptionPane.INFORMATION_MESSAGE);
	}
	
	@EventListener
	@Async("awtEventQueueExecutor")
	public void onLogFilePressed(LogFileEvent event) {
		consoleTextArea.setText(null);
		consoleDialog.setVisible(true);
		consoleDialog.setAlwaysOnTop(true);
		consoleDialog.setLocationRelativeTo(null);
		createLogFileReadingWorker(logFileResource, consoleTextArea).execute();
	}
	
	private SwingWorker<String, String> createLogFileReadingWorker(
		FileSystemResource logFileResource,
		JTextArea consoleTextArea) {
		return new SwingWorker<String, String>() {

			@Override
			protected String doInBackground() throws Exception {
				var lines = Files.lines(Paths.get(logFileResource.getURI()));
				lines.forEach(this::publish);
				lines.close();
				return null;
			}
			
			@Override
			protected void process(List<String> chunks) {
				if (chunks != null) {
					chunks.forEach((String chunk) ->
						consoleTextArea.append(chunk + "\n"));
				}
			}
			
		};
	}
	
	@EventListener
	@Async("awtEventQueueExecutor")
	public void onSelectDirPressed(SelectDirEvent event) {
		var result = dirChooser.showOpenDialog(window);
		if (result == JFileChooser.APPROVE_OPTION) {
			var newValue = dirChooser.getSelectedFile();
			var oldValue = dataService.updateSaveDirectory(newValue);
			dirButtonSupport.firePropertyChange("dir",oldValue,newValue);
			log.info("Save directory {} selected",newValue.getAbsolutePath());
		} else {
			log.warn("No save directory selected");
		}
	}
	
	@EventListener
	@Async
	public void onPrintScreenPressed(PrintScreenEvent event) {
		printScreenService.printScreen();
	}
	
	@EventListener
	@Async("awtEventQueueExecutor")
	public void onSchedulePrintScreenPressed(SchedulePrintScreenEvent event) {
		var dir = dataService.getSaveDirectory();
		if (dir != null) {
			if (dir.exists()) {
				if (millisField.getText().matches("[0-9]+")) {
					var millisText = millisField.getText().replaceFirst("^0+(?!$)", "");
					long millis = Long.parseLong(millisText);
					log.debug("Found {} milliseconds",millis);
					schedulePrintScreenButton.setEnabled(false);
					scheduler.execute(() -> {
						log.debug("Scheduling print screen...");
						printScreenService.schedulePrintScreen(
							millis,
							() ->
								SwingUtilities.invokeLater(() ->
									schedulePrintScreenButtonSupport.firePropertyChange(
										"state",
										schedulePrintScreenButton.getText(),
										"Stop (F8)")),
							() ->
								SwingUtilities.invokeLater(() ->
									schedulePrintScreenButtonSupport.firePropertyChange(
										"state",
										schedulePrintScreenButton.getText(),
										"Start (F8)")));
					});
				} else {
					log.error("Can't schedule print screen. Milliseconds needs to be an integer but found {}",millisField.getText());
				}
			} else {
				log.error("Can't schedule print screen. Save directory selected doesn't exist.");
			}
		} else {
			log.error("Can't schedule print screen. No save directory found.");
		}
	}
	
	@EventListener
	@Async("awtEventQueueExecutor")
	public void onSchedulePrintScreenUpdated(UpdateSchedulePrintScreenStateEvent event) {
		schedulePrintScreenButton.setText(event.getText());
		schedulePrintScreenButton.setEnabled(true);
	}
	
	@EventListener
	@Async("awtEventQueueExecutor")
	public void onSavedDirectoryUpdated(UpdateSavedDirectoryStateEvent event) {
		dirField.setText(event.getFile().getAbsolutePath());
	}

}
