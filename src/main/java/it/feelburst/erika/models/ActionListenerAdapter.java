package it.feelburst.erika.models;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.AbstractAction;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@SuppressWarnings("serial")
public class ActionListenerAdapter extends AbstractAction {

	
	private ActionListener listener;
	
	@Override
	public void actionPerformed(ActionEvent e) {
		listener.actionPerformed(e);
	}

}
