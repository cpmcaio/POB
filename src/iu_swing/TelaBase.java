package iu_swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

import repositorio.Repositorio;

/**
 * Parte comum das telas: janela modal com tabela, formulario e mensagem.
 * Conecta ao banco quando a tela abre e desconecta quando ela fecha.
 */
abstract class TelaBase {
	// item de JComboBox: guarda o id e exibe o nome
	record Item(int id, String nome) {
		@Override
		public String toString() {
			return nome;
		}
	}

	interface Acao {
		void executar() throws Exception;
	}

	protected final JDialog frame = new JDialog();
	protected final DefaultTableModel modelo;
	protected final JTable table;
	private final JLabel mensagem = new JLabel(" ");

	TelaBase(String titulo, String... colunas) {
		modelo = new DefaultTableModel(colunas, 0) {
			@Override
			public boolean isCellEditable(int linha, int coluna) {
				return false;
			}
		};
		table = new JTable(modelo);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setFillsViewportHeight(true);

		frame.setTitle(titulo);
		frame.setModal(true);
		frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		frame.add(new JScrollPane(table), BorderLayout.CENTER);
		mensagem.setForeground(Color.RED);
		mensagem.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
	}

	/** Monta o rodape e exibe a tela. Deve ser a ultima chamada do construtor. */
	protected void exibir(java.awt.Component formulario) {
		javax.swing.JPanel rodape = new javax.swing.JPanel(new BorderLayout());
		rodape.add(formulario, BorderLayout.CENTER);
		rodape.add(mensagem, BorderLayout.SOUTH);
		frame.add(rodape, BorderLayout.SOUTH);

		table.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
				tentar(this::selecionar);
		});

		frame.addWindowListener(new WindowAdapter() {
			@Override
			public void windowOpened(WindowEvent e) {
				tentar(() -> {
					Repositorio.conectar();
					abrir();
				});
			}

			@Override
			public void windowClosing(WindowEvent e) {
				tentar(Repositorio::desconectar);
			}
		});

		frame.setSize(850, 500);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

	/** carga inicial da tela, ja conectada */
	protected void abrir() throws Exception {
	}

	/** copia a linha selecionada para o formulario */
	protected void selecionar() throws Exception {
	}

	protected int idSelecionado() throws Exception {
		int linha = table.getSelectedRow();
		if (linha < 0)
			throw new Exception("selecione uma linha da tabela");
		return (int) modelo.getValueAt(linha, 0);
	}

	protected JButton botao(String texto, Acao acao) {
		JButton b = new JButton(texto);
		b.addActionListener(e -> tentar(acao));
		return b;
	}

	protected boolean confirmar(String pergunta) {
		return JOptionPane.showConfirmDialog(frame, pergunta, "Confirmação",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.OK_OPTION;
	}

	protected void avisar(String texto) {
		mensagem.setText(texto);
	}

	// executa a acao e mostra na tela a mensagem de erro do servico
	protected void tentar(Acao acao) {
		try {
			mensagem.setText(" ");
			acao.executar();
		} catch (Exception ex) {
			mensagem.setText(ex.getMessage());
		}
	}
}
