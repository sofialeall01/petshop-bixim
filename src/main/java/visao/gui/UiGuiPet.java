package visao.gui;

import java.time.LocalDate;

import javax.swing.JOptionPane;

import controller.ClienteController;
import controller.PetController;
import enumerator.Especie;
import model.Cliente;
import model.Pet;

public class UiGuiPet {
    private PetController controller;
    private ClienteController controllerCliente;

    public UiGuiPet(PetController controller, ClienteController controllerCliente) {
        this.controller = controller;
        this.controllerCliente = controllerCliente;
    }

    public void iniciar() {
        int opcao;
        do {
            opcao = Dialog.menu("Gerenciar Pets",
                    "GERENCIAR PETS\n\n"
                    + "1 - Adicionar Pet\n"
                    + "2 - Remover Pet\n"
                    + "3 - Listar Pets\n"
                    + "4 - Buscar Pet\n"
                    + "0 - Voltar ao Menu Principal");
            switch (opcao) {
                case 1: adicionar(); break;
                case 2: apagar(); break;
                case 3: Dialog.lista("Pets", controller.listar()); break;
                case 4: buscar(); break;
                case 0: break;
                default: Dialog.erro("Opção inválida");
            }
        } while (opcao != 0);
    }

    private void adicionar() {
        Integer id = Dialog.lerInt("Informe o ID do pet:");
        if (id == null) return;
        String nome = Dialog.lerTexto("Informe o nome do pet:");
        if (nome == null) return;

        Especie especie = (Especie) JOptionPane.showInputDialog(null, "Escolha a espécie do pet:",
                "Espécie", JOptionPane.QUESTION_MESSAGE, null, Especie.values(), Especie.values()[0]);
        if (especie == null) return;

        String raca = Dialog.lerTexto("Informe a raça do pet:");
        if (raca == null) return;
        LocalDate nascimento = Dialog.lerData("Informe a data de nascimento");
        if (nascimento == null) return;
        Integer idCliente = Dialog.lerInt("Informe o ID do cliente (dono):");
        if (idCliente == null) return;

        Cliente cliente = controllerCliente.buscar(idCliente);
        if (cliente == null) {
            Dialog.info("Cliente não cadastrado. Vamos cadastrá-lo.");
            String nomeCliente = Dialog.lerTexto("Informe o nome do cliente:");
            if (nomeCliente == null) return;
            String telefone = Dialog.lerTexto("Informe o telefone do cliente ((dd) xxxxx-xxxx):");
            while (telefone != null && !telefone.matches("\\(\\d{2}\\) \\d{5}-\\d{4}")) {
                Dialog.erro("Telefone inválido!");
                telefone = Dialog.lerTexto("Informe o telefone do cliente ((dd) xxxxx-xxxx):");
            }
            if (telefone == null) return;
            controllerCliente.adicionar(idCliente, nomeCliente, telefone);
        }
        try {

            controller.adicionar(id, nome, especie, raca, nascimento, idCliente);

            JOptionPane.showMessageDialog(
                    null,
                    "Pet inserido com sucesso!"
            );

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Erro ao inserir.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        
        
    }

    private void apagar() {
        Integer id = Dialog.lerInt("Informe o ID do pet que será apagado:");
        if (id == null) return;
        if (controller.remover(id)) {
            Dialog.info("Pet apagado com sucesso!");
        } else {
            Dialog.erro("Erro ao apagar pet");
        }
    }

    private void buscar() {
        Integer id = Dialog.lerInt("Informe o ID do pet:");
        if (id == null) return;
        Pet encontrado = controller.buscar(id);
        if (encontrado != null) {
            Dialog.info(encontrado.toString());
        } else {
            Dialog.erro("Pet não encontrado");
        }
    }
}
