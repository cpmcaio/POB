package iu_swing;

import java.util.stream.Collectors;

import javax.swing.JLabel;
import javax.swing.JTextField;

import modelo.Grupo;
import modelo.Pessoa;
import servico.ServicoPessoa;

public class TelaPessoa extends TelaBase {
	private final JTextField txtNome = new JTextField(30);

	public TelaPessoa() {
		super("Pessoas", "Id", "Nome", "Grupos", "Mensagens");

		exibir(new Formulario()
				.linha(new JLabel("nome:"), txtNome)
				.linha(botao("Criar", this::criar), botao("Atualizar", this::atualizar),
						botao("Apagar", this::apagar), botao("Limpar", this::limpar)));
	}

	@Override
	protected void abrir() {
		listagem();
	}

	private void listagem() {
		modelo.setRowCount(0);
		for (Pessoa p : ServicoPessoa.listar()) {
			String grupos = p.getGrupos().stream().map(Grupo::getNome).collect(Collectors.joining(", "));
			modelo.addRow(new Object[] { p.getId(), p.getNome(), grupos, p.getMensagens().size() });
		}
	}

	@Override
	protected void selecionar() throws Exception {
		txtNome.setText((String) modelo.getValueAt(table.getSelectedRow(), 1));
	}

	private void criar() throws Exception {
		ServicoPessoa.cadastrar(txtNome.getText());
		limpar();
		listagem();
		avisar("pessoa criada");
	}

	private void atualizar() throws Exception {
		ServicoPessoa.alterar(idSelecionado(), txtNome.getText());
		limpar();
		listagem();
		avisar("pessoa atualizada");
	}

	private void apagar() throws Exception {
		int id = idSelecionado();
		if (!confirmar("Apagar a pessoa " + id + "?"))
			return;
		ServicoPessoa.apagar(id);
		limpar();
		listagem();
		avisar("pessoa apagada");
	}

	private void limpar() {
		table.clearSelection();
		txtNome.setText("");
	}
}
