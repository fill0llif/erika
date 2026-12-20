package it.feelburst.erika.views;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.util.concurrent.FutureTask;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.text.DefaultCaret;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import it.feelburst.erika.events.AboutEvent;
import it.feelburst.erika.events.ExitEvent;
import it.feelburst.erika.events.LogFileEvent;
import it.feelburst.erika.events.PrintScreenEvent;
import it.feelburst.erika.events.SchedulePrintScreenEvent;
import it.feelburst.erika.events.SelectDirEvent;
import it.feelburst.erika.events.UpdateSavedDirectoryStateEvent;
import it.feelburst.erika.events.UpdateSchedulePrintScreenStateEvent;
import it.feelburst.erika.models.ActionListenerAdapter;

@Configuration
public class ViewsConfig {
	
	@Bean
	public JFrame window(
		JMenuBar menuBar,
		JTextField dirField,
		JButton dirButton,
		JButton printScreenButton,
		JButton schedulePrintScreenButton,
		JTextField millisField,
		JLabel millisLabel) throws Exception {
		var future = new FutureTask<JFrame>(() -> {
			var window = new JFrame("Erika");
			window.setLocationRelativeTo(null);
			window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			
			var wp = new JPanel();
			var wpl = new BoxLayout(wp,BoxLayout.Y_AXIS);
			wp.setLayout(wpl);
			wp.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

			var dp = new JPanel();
			var dpl = new BoxLayout(dp,BoxLayout.X_AXIS);
			dp.setLayout(dpl);
			dp.add(dirButton);
			dp.add(Box.createRigidArea(new Dimension(5,0)));
			dp.add(dirField);
			
			var ssp = new JPanel();
			var sspl = new BoxLayout(ssp,BoxLayout.X_AXIS);
			ssp.setLayout(sspl);
			ssp.add(printScreenButton);
			ssp.add(Box.createRigidArea(new Dimension(5,0)));
			ssp.add(new JSeparator(JSeparator.VERTICAL));
			ssp.add(Box.createRigidArea(new Dimension(5,0)));
			ssp.add(schedulePrintScreenButton);
			ssp.add(Box.createRigidArea(new Dimension(5,0)));
			ssp.add(millisField);
			ssp.add(Box.createRigidArea(new Dimension(5,0)));
			ssp.add(millisLabel);
			ssp.add(Box.createHorizontalGlue());
			
			wp.add(dp);
			wp.add(Box.createRigidArea(new Dimension(0,5)));
			wp.add(ssp);
			
			window.setJMenuBar(menuBar);
			window.setContentPane(wp);
			window.pack();
			window.setVisible(true);
			window.setResizable(false);
			return window;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JFileChooser dirChooser() throws Exception {
		var future = new FutureTask<JFileChooser>(() -> {
			var dirChooser = new JFileChooser();
			dirChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
			return dirChooser;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JButton dirButton(ApplicationEventPublisher eventPublisher) throws Exception {
		var future = new FutureTask<JButton>(() -> {
			var dirButton = new JButton("Select dir...");
			dirButton.addActionListener((ActionEvent e) ->
				eventPublisher.publishEvent(new SelectDirEvent()));
			return dirButton;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public PropertyChangeSupport dirButtonSupport(
		ApplicationEventPublisher eventPublisher,
		JButton dirButton) {
		var support = new PropertyChangeSupport(dirButton);
		support.addPropertyChangeListener(
			"dir",
			(PropertyChangeEvent evt) ->
				eventPublisher.publishEvent(new UpdateSavedDirectoryStateEvent((File)evt.getNewValue())));
		return support;
	}
	
	@Bean
	public JTextField dirField() throws Exception {
		var future = new FutureTask<JTextField>(() -> {
			var field = new JTextField();
			field.setColumns(47);
			field.setEditable(false);
			return field;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JButton printScreenButton(ApplicationEventPublisher eventPublisher) throws Exception {
		var future = new FutureTask<JButton>(() -> {
			var button = new JButton("Print screen (F4)");
			button.addActionListener((ActionEvent e) ->
				eventPublisher.publishEvent(new PrintScreenEvent()));
			button.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
			.put(KeyStroke.getKeyStroke("F4"), "prnt");
			button.getActionMap().put("prnt",new ActionListenerAdapter((ActionEvent e) ->
				eventPublisher.publishEvent(new PrintScreenEvent())));
			return button;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JButton schedulePrintScreenButton(ApplicationEventPublisher eventPublisher) throws Exception {
		var future = new FutureTask<JButton>(() -> {
			var button = new JButton("Start (F8)");
			button.addActionListener((ActionEvent e) ->
				eventPublisher.publishEvent(new SchedulePrintScreenEvent()));
			button.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
			.put(KeyStroke.getKeyStroke("F8"), "prnt");
			button.getActionMap().put("prnt",new ActionListenerAdapter((ActionEvent e) ->
				eventPublisher.publishEvent(new SchedulePrintScreenEvent())));
			return button;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JTextField millisField() throws Exception {
		var future = new FutureTask<JTextField>(() -> {
			var field = new JTextField("1000");
			field.setColumns(20);
			return field;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JLabel millisLabel() throws Exception {
		var future = new FutureTask<JLabel>(() -> {
			var label = new JLabel("ms");
			return label;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JMenuBar menuBar(ApplicationEventPublisher eventPublisher) throws Exception {
		var future = new FutureTask<JMenuBar>(() -> {
			var menuBar = new JMenuBar();
			var fileMenu = new JMenu("File");
			var aboutMenuItem = new JMenuItem("About...");
			aboutMenuItem.addActionListener((ActionEvent e) ->
				eventPublisher.publishEvent(new AboutEvent()));
			fileMenu.add(aboutMenuItem);
			var exitMenuItem = new JMenuItem("Exit");
			exitMenuItem.addActionListener((ActionEvent e) ->
				eventPublisher.publishEvent(new ExitEvent()));
			fileMenu.add(exitMenuItem);
			var toolsMenu = new JMenu("Tools");
			var consoleMenuItem = new JMenuItem("Console...");
			consoleMenuItem.addActionListener((ActionEvent e) ->
				eventPublisher.publishEvent(new LogFileEvent()));
			toolsMenu.add(consoleMenuItem);
			menuBar.add(fileMenu);
			menuBar.add(toolsMenu);
			return menuBar;
		});
		SwingUtilities.invokeLater(future);
		return future.get();
	}
	
	@Bean
	public JDialog consoleDialog(JTextArea consoleTextArea) throws Exception {
		var futureDialog = new FutureTask<JDialog>(() -> {
			var dialog = new JDialog();
			dialog.setTitle("Console output");
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setSize(800, 200);
			var scrollPane = new JScrollPane(consoleTextArea);
			scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
			dialog.getContentPane().add(scrollPane);
			return dialog;
		});
		SwingUtilities.invokeLater(futureDialog);
		return futureDialog.get();
	}
	
	@Bean
	public JTextArea consoleTextArea() throws Exception {
		var futureConsole = new FutureTask<JTextArea>(() -> {
			var consoleTextArea = new JTextArea();
			((DefaultCaret)consoleTextArea.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
			consoleTextArea.setEditable(false);
			consoleTextArea.setFont(consoleTextArea.getFont().deriveFont(10.0f));
			return consoleTextArea;
		});
		SwingUtilities.invokeLater(futureConsole);
		var consoleTextArea = futureConsole.get();
		return consoleTextArea;
	}
	
	@Bean
	public PropertyChangeSupport schedulePrintScreenButtonSupport(
		ApplicationEventPublisher eventPublisher,
		JButton schedulePrintScreenButton) {
		var support = new PropertyChangeSupport(schedulePrintScreenButton);
		support.addPropertyChangeListener(
			"state",
			(PropertyChangeEvent evt) ->
				eventPublisher.publishEvent(new UpdateSchedulePrintScreenStateEvent((String)evt.getNewValue())));
		return support;
	}

}
