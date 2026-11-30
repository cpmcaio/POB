package iu_swing;

import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

import modelo.Grupo;
import modelo.Mensagem;
import modelo.Pessoa;
import servico.ServicoGrupo;
import servico.ServicoMensagem;
import servico.ServicoPessoa;

public class TelaMensagem extends TelaBase {
	private final JTextField txtData = new JTextField(8);
	private final JTextField txtTexto = new JTextField(50);
	private final JComboBox<Item> cmbPessoa = new JComboBox<>();
	private final JComboBox<Item> cmbGrupo = new JComboBox<>();

	public TelaMensagem() {
		super("Mensagens", "Id", "Data", "Texto", "Autor", "Grupo");
		table.getColumnModel().getColumn(2).setPreferredWidth(350);

		exibir(new Formulario()
				.linha(new JLabel("data (dd/mm/aaaa):"), txtData, new JLabel("autor:"), cmbPessoa,
						new JLabel("grupo:"), cmbGrupo)
				.linha(new JLabel("texto:"), txtTexto)
				.linha(botao("Criar", this::criar), botao("Atualizar", this::atualizar),
						botao("Apagar", this::apagar), botao("Limpar", this::limpar)));
	}

	@Override
	protected void abrir() throws Exception {
		for (Pessoa p : ServicoPessoa.listar())
			cmbPessoa.addItem(new Item(p.getId(), p.getNome()));
		for (Grupo g : ServicoGrupo.listar())
			cmbGrupo.addItem(new Item(g.getId(), g.getNome()));
		limpar();
		listagem();
	}

	private void listagem() {
		modelo.setRowCount(0);
		for (Mensagem m : ServicoMensagem.listar())
			modelo.addRow(new Object[] { m.getId(), ServicoMensagem.formatar(m.getData()), m.getTexto(),
					m.getPessoa() == null ? "" : m.getPessoa().getNome(),
					m.getGrupo() == null ? "" : m.getGrupo().getNome() });
	}

	// autor e grupo de uma mensagem existente nao podem ser trocados
	@Override
	protected void selecionar() throws Exception {
		Mensagem m = ServicoMensagem.localizar(idSelecionado());
		txtData.setText(ServicoMensagem.formatar(m.getData()));
		txtTexto.setText(m.getTexto());
		if (m.getPessoa() != null)
			cmbPessoa.setSelectedItem(new Item(m.getPessoa().getId(), m.getPessoa().getNome()));
		if (m.getGrupo() != null)
			cmbGrupo.setSelectedItem(new Item(m.getGrupo().getId(), m.getGrupo().getNome()));
		cmbPessoa.setEnabled(false);
		cmbGrupo.setEnabled(false);
	}

	private void criar() throws Exception {
		Item pessoa = (Item) cmbPessoa.getSelectedItem();
		Item grupo = (Item) cmbGrupo.getSelectedItem();
		if (pessoa == null || grupo == null)
			throw new Exception("cadastre uma pessoa e um grupo antes");
		ServicoMensagem.cadastrar(txtData.getText(), txtTexto.getText(), pessoa.id(), grupo.id());
		limpar();
		listagem();
		avisar("mensagem criada");
	}

	private void atualizar() throws Exception {
		ServicoMensagem.alterar(idSelecionado(), txtData.getText(), txtTexto.getText());
		limpar();
		listagem();
		avisar("mensagem atualizada");
	}

	private void apagar() throws Exception {
		int id = idSelecionado();
		if (!confirmar("Apagar a mensagem " + id + "?"))
			return;
		ServicoMensagem.apagar(id);
		limpar();
		listagem();
		avisar("mensagem apagada");
	}

	private void limpar() {
		table.clearSelection();
		txtData.setText(ServicoMensagem.formatar(LocalDate.now()));
		txtTexto.setText("");
		cmbPessoa.setEnabled(true);
		cmbGrupo.setEnabled(true);
	}
}
