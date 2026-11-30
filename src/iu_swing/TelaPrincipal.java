package iu_swing;

import java.awt.EventQueue;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

public class TelaPrincipal {
	private final JFrame frame = new JFrame("Projeto 3 - POB - Grupos e Mensagens");

	public static void main(String[] args) {
		EventQueue.invokeLater(TelaPrincipal::new);
	}

	public TelaPrincipal() {
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(new JLabel(new ImageIcon(getClass().getResource("/imagens/zap.jpg"))));

		JMenu cadastros = new JMenu("Cadastros");
		cadastros.add(item("Pessoas", TelaPessoa::new));
		cadastros.add(item("Grupos", TelaGrupo::new));
		cadastros.add(item("Mensagens", TelaMensagem::new));

		JMenu consultas = new JMenu("Consultas");
		consultas.add(item("Consultas", TelaConsulta::new));

		JMenuBar barra = new JMenuBar();
		barra.add(cadastros);
		barra.add(consultas);
		frame.setJMenuBar(barra);

		frame.setResizable(false);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

	private JMenuItem item(String texto, Runnable abrirTela) {
		JMenuItem i = new JMenuItem(texto);
		i.addActionListener(e -> abrirTela.run());
		return i;
	}
}
