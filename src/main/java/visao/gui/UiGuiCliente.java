package visao.gui;

import controller.ClienteController;
import model.Cliente;

public class UiGuiCliente {
    private ClienteController controller;

    public UiGuiCliente(ClienteController controller) {
        this.controller = controller;
    }

    public void iniciar() {
        int opcao;
        do {
            opcao = Dialog.menu("Gerenciar Clientes",
                    "GERENCIAR CLIENTES\n\n"
                    + "1 - Remover Cliente\n"
                    + "2 - Listar Clientes\n"
                    + "3 - Buscar Cliente\n"
                    + "0 - Voltar ao Menu Principal");
            switch (opcao) {
                case 1: apagar(); break;
                case 2: Dialog.lista("Clientes", controller.listar()); break;
                case 3: buscar(); break;
                case 0: break;
                default: Dialog.erro("Opção inválida");
            }
        } while (opcao != 0);
    }

    private void apagar() {
        Integer id = Dialog.lerInt("Informe o ID do cliente que será apagado:");
        if (id == null) return;
        if (controller.remover(id)) {
            Dialog.info("Cliente apagado com sucesso!");
        } else {
            Dialog.erro("Erro ao apagar cliente");
        }
    }

    private void buscar() {
        Integer id = Dialog.lerInt("Informe o ID do cliente:");
        if (id == null) return;
        Cliente encontrado = controller.buscar(id);
        if (encontrado != null) {
            Dialog.info(encontrado.toString());
        } else {
            Dialog.erro("Cliente não encontrado");
        }
    }
}
