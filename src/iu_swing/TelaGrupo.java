package iu_swing;

import java.util.stream.Collectors;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

import modelo.Grupo;
import modelo.Pessoa;
import servico.ServicoGrupo;
import servico.ServicoPessoa;

public class TelaGrupo extends TelaBase {
	private final JTextField txtNome = new JTextField(30);
	private final JComboBox<Item> cmbPessoa = new JComboBox<>();

	public TelaGrupo() {
		super("Grupos", "Id", "Nome", "Membros", "Mensagens");

		exibir(new Formulario()
				.linha(new JLabel("nome:"), txtNome)
				.linha(botao("Criar", this::criar), botao("Atualizar", this::atualizar),
						botao("Apagar", this::apagar), botao("Limpar", this::limpar))
				.linha(new JLabel("pessoa:"), cmbPessoa, botao("Adicionar membro", this::adicionarMembro),
						botao("Remover membro", this::removerMembro)));
	}

	@Override
	protected void abrir() {
		for (Pessoa p : ServicoPessoa.listar())
			cmbPessoa.addItem(new Item(p.getId(), p.getNome()));
		listagem();
	}

	private void listagem() {
		modelo.setRowCount(0);
		for (Grupo g : ServicoGrupo.listar()) {
			String membros = g.getPessoas().stream().map(Pessoa::getNome).collect(Collectors.joining(", "));
			modelo.addRow(new Object[] { g.getId(), g.getNome(), membros, g.getMensagens().size() });
		}
	}

	@Override
	protected void selecionar() throws Exception {
		txtNome.setText((String) modelo.getValueAt(table.getSelectedRow(), 1));
	}

	private void criar() throws Exception {
		ServicoGrupo.cadastrar(txtNome.getText());
		limpar();
		listagem();
		avisar("grupo criado");
	}

	private void atualizar() throws Exception {
		ServicoGrupo.alterar(idSelecionado(), txtNome.getText());
		limpar();
		listagem();
		avisar("grupo atualizado");
	}

	private void apagar() throws Exception {
		int id = idSelecionado();
		if (!confirmar("Apagar o grupo " + id + " e todas as suas mensagens?"))
			return;
		ServicoGrupo.apagar(id);
		limpar();
		listagem();
		avisar("grupo apagado");
	}

	private int idPessoa() throws Exception {
		Item item = (Item) cmbPessoa.getSelectedItem();
		if (item == null)
			throw new Exception("nenhuma pessoa cadastrada");
		return item.id();
	}

	private void adicionarMembro() throws Exception {
		ServicoGrupo.adicionarMembro(idSelecionado(), idPessoa());
		atualizarMantendoSelecao();
		avisar("membro adicionado");
	}

	private void removerMembro() throws Exception {
		ServicoGrupo.removerMembro(idSelecionado(), idPessoa());
		atualizarMantendoSelecao();
		avisar("membro removido");
	}

	private void atualizarMantendoSelecao() {
		int linha = table.getSelectedRow();
		listagem();
		table.setRowSelectionInterval(linha, linha);
	}

	private void limpar() {
		table.clearSelection();
		txtNome.setText("");
	}
}
