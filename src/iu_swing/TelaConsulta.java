package iu_swing;

import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import servico.ServicoMensagem;
import servico.ServicoPessoa;

public class TelaConsulta extends TelaBase {
	private final JComboBox<String> cmbConsulta = new JComboBox<>(new String[] {
			"mensagens contendo o texto X",
			"mensagens da pessoa X no grupo Y",
			"pessoas que participam de N grupos" });
	private final JLabel lblParam1 = new JLabel();
	private final JLabel lblParam2 = new JLabel("grupo:");
	private final JTextField txtParam1 = new JTextField(20);
	private final JTextField txtParam2 = new JTextField(20);

	public TelaConsulta() {
		super("Consultas");
		cmbConsulta.addActionListener(e -> ajustarParametros());
		ajustarParametros();

		exibir(new Formulario()
				.linha(new JLabel("consulta:"), cmbConsulta)
				.linha(lblParam1, txtParam1, lblParam2, txtParam2, botao("Consultar", this::consultar)));
	}

	private void ajustarParametros() {
		int i = cmbConsulta.getSelectedIndex();
		lblParam1.setText(i == 0 ? "texto:" : i == 1 ? "pessoa:" : "quantidade (N):");
		lblParam2.setVisible(i == 1);
		txtParam2.setVisible(i == 1);
		txtParam1.setText("");
		txtParam2.setText("");
		modelo.setRowCount(0);
	}

	private void consultar() throws Exception {
		modelo.setRowCount(0);
		int total = switch (cmbConsulta.getSelectedIndex()) {
		case 0 -> mostrarMensagens(ServicoMensagem.consultarPorTexto(txtParam1.getText()));
		case 1 -> mostrarMensagens(
				ServicoMensagem.consultarPorPessoaEGrupo(txtParam1.getText(), txtParam2.getText()));
		default -> mostrarPessoas(ServicoPessoa.consultarPessoasComNGrupos(txtParam1.getText()));
		};
		avisar("resultados: " + total);
	}

	private int mostrarMensagens(List<Mensagem> lista) {
		modelo.setColumnIdentifiers(new String[] { "Id", "Data", "Texto", "Autor", "Grupo" });
		for (Mensagem m : lista)
			modelo.addRow(new Object[] { m.getId(), ServicoMensagem.formatar(m.getData()), m.getTexto(),
					m.getPessoa() == null ? "" : m.getPessoa().getNome(),
					m.getGrupo() == null ? "" : m.getGrupo().getNome() });
		return lista.size();
	}

	private int mostrarPessoas(List<Pessoa> lista) {
		modelo.setColumnIdentifiers(new String[] { "Id", "Nome", "Grupos" });
		for (Pessoa p : lista)
			modelo.addRow(new Object[] { p.getId(), p.getNome(),
					p.getGrupos().stream().map(Grupo::getNome).collect(Collectors.joining(", ")) });
		return lista.size();
	}
}
