package visao.gui;

import java.time.LocalDate;

import controller.ClienteController;
import controller.ServicoPrestadoController;
import model.Cliente;
import model.ServicoPrestado;

public class UiGuiServicoPrestado {
    private ServicoPrestadoController controller;
    private ClienteController controllerCliente;

    public UiGuiServicoPrestado(ServicoPrestadoController controller, ClienteController controllerCliente) {
        this.controller = controller;
        this.controllerCliente = controllerCliente;
    }

    public void iniciar() {
        int opcao;
        do {
            opcao = Dialog.menu("Gerenciar Serviços Prestados",
                    "GERENCIAR SERVIÇOS PRESTADOS\n\n"
                    + "1 - Adicionar Serviço Prestado\n"
                    + "2 - Remover Serviço Prestado\n"
                    + "3 - Listar Serviços Prestados\n"
                    + "4 - Buscar Serviço Prestado por ID\n"
                    + "5 - Buscar Serviços Prestados por Período\n"
                    + "6 - Buscar Animais do Dono\n"
                    + "7 - Buscar Serviços Prestados por Cliente\n"
                    + "8 - Buscar o Serviço de Maior Valor\n"
                    + "0 - Voltar ao Menu Principal");
            switch (opcao) {
                case 1: adicionar(); break;
                case 2: apagar(); break;
                case 3: Dialog.lista("Serviços Prestados", controller.listar()); break;
                case 4: buscar(); break;
                case 5: servicosPorPeriodo(); break;
                case 6: animaisDoDono(); break;
                case 7: servicosDoCliente(); break;
                case 8: maiorValor(); break;
                case 0: break;
                default: Dialog.erro("Opção inválida");
            }
        } while (opcao != 0);
    }

    private void adicionar() {
        Integer id = Dialog.lerInt("Informe o ID do serviço prestado:");
        if (id == null) return;
        Double valor = Dialog.lerDouble("Informe o valor:");
        if (valor == null) return;
        LocalDate data = Dialog.lerData("Informe a data de realização");
        if (data == null) return;
        Integer idPet = Dialog.lerInt("Informe o ID do pet vinculado ao serviço prestado:");
        if (idPet == null) return;
        Integer idServico = Dialog.lerInt("Informe o ID do serviço realizado:");
        if (idServico == null) return;

        try {
            controller.adicionar(id, valor, data, idServico, idPet);
            Dialog.info("Serviço prestado cadastrado com sucesso!");
        } catch (IllegalArgumentException e) {
            Dialog.erro("Erro ao cadastrar: " + e.getMessage());
        }
    }

    private void apagar() {
        Integer id = Dialog.lerInt("Informe o ID do serviço prestado que será apagado:");
        if (id == null) return;
        if (controller.removerServicoPrestado(id)) {
            Dialog.info("Serviço prestado apagado com sucesso!");
        } else {
            Dialog.erro("Erro ao apagar o serviço prestado");
        }
    }

    private void buscar() {
        Integer id = Dialog.lerInt("Informe o ID do serviço prestado:");
        if (id == null) return;
        ServicoPrestado encontrado = controller.buscar(id);
        if (encontrado != null) {
            Dialog.info(encontrado.toString());
        } else {
            Dialog.erro("Serviço prestado não encontrado");
        }
    }

    private void servicosPorPeriodo() {
        LocalDate inicio = Dialog.lerData("Informe a data inicial");
        if (inicio == null) return;
        LocalDate fim = Dialog.lerData("Informe a data final");
        if (fim == null) return;
        Dialog.lista("Serviços no período", controller.buscarPorPerido(inicio, fim));
    }

    private void animaisDoDono() {
        String nome = Dialog.lerTexto("Informe o nome do cliente:");
        if (nome == null) return;
        Dialog.lista("Pets de " + nome, controller.buscarBichosPorNomeDono(nome));
    }

    private Cliente pedirCliente() {
        Integer id = Dialog.lerInt("Informe o ID do cliente:");
        if (id == null) return null;
        Cliente cliente = controllerCliente.buscar(id);
        if (cliente == null) Dialog.erro("Cliente não encontrado!");
        return cliente;
    }

    private void servicosDoCliente() {
        Cliente cliente = pedirCliente();
        if (cliente == null) return;
        Dialog.lista("Serviços do cliente", controller.buscarPorCliente(cliente));
    }

    private void maiorValor() {
        Cliente cliente = pedirCliente();
        if (cliente == null) return;
        double maior = controller.maiorValorPorCliente(cliente);
        Dialog.info("Serviço de maior valor: R$ " + maior);
    }
}
