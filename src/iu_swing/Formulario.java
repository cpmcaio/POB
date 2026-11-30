package iu_swing;

import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/** Painel formado por linhas de componentes. */
@SuppressWarnings("serial")
class Formulario extends JPanel {
	Formulario() {
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(6, 6, 0, 6));
	}

	Formulario linha(Component... componentes) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
		for (Component c : componentes)
			p.add(c);
		add(p);
		return this;
	}
}
