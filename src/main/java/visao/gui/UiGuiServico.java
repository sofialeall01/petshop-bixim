package visao.gui;

import controller.ServicoController;
import model.Servico;

public class UiGuiServico {
    private ServicoController controller;

    public UiGuiServico(ServicoController controller) {
        this.controller = controller;
    }

    public void iniciar() {
        int opcao;
        do {
            opcao = Dialog.menu("Gerenciar Serviços",
                    "GERENCIAR SERVIÇOS\n\n"
                    + "1 - Adicionar Serviço\n"
                    + "2 - Remover Serviço\n"
                    + "3 - Listar Serviços\n"
                    + "4 - Buscar Serviço\n"
                    + "0 - Voltar ao Menu Principal");
            switch (opcao) {
                case 1: adicionar(); break;
                case 2: apagar(); break;
                case 3: Dialog.lista("Serviços", controller.listar()); break;
                case 4: buscar(); break;
                case 0: break;
                default: Dialog.erro("Opção inválida");
            }
        } while (opcao != 0);
    }

    
        private void adicionar() {
            Integer id = Dialog.lerInt("Informe o ID do serviço:");
            if (id == null) return;

            String descricao = Dialog.lerTexto("Informe a descrição do serviço:");
            if (descricao == null) return;

            Double valor = Dialog.lerDouble("Informe o valor do serviço:");
            if (valor == null) return;

            Integer tipo = Dialog.lerInt("Qual o tipo do serviço?\n1 - Interno\n2 - Externo");
            if (tipo == null) return;

            String responsavel = null;
            double valorTerceirizado = 0;

            if (tipo == 1) {
                responsavel = Dialog.lerTexto("CRMV do responsável pelo serviço:");
                if (responsavel == null) return;
            } else {
                Double v = Dialog.lerDouble("Valor do serviço terceirizado:");
                if (v == null) return;
                valorTerceirizado = v;
            }

            try {
                controller.adicionar(id, descricao, valor, responsavel, valorTerceirizado);
                Dialog.info("Serviço cadastrado com sucesso!");

            } catch (RuntimeException e) {
                Dialog.erro("Erro ao inserir.");
            }
        }


    private void apagar() {
        Integer id = Dialog.lerInt("Informe o ID do serviço que será apagado:");
        if (id == null) return;
        if (controller.remover(id)) {
            Dialog.info("Serviço apagado com sucesso!");
        } else {
            Dialog.erro("Erro ao apagar serviço");
        }
    }

    private void buscar() {
        Integer id = Dialog.lerInt("Informe o ID do serviço:");
        if (id == null) return;
        Servico encontrado = controller.buscar(id);
        if (encontrado != null) {
            Dialog.info(encontrado.toString());
        } else {
            Dialog.erro("Serviço não encontrado");
        }
    }
}
