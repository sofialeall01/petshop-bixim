package visao.cmd;

import java.util.ArrayList;
import java.util.Scanner;

import controller.ServicoController;
import model.Servico;

public class UiCmdServico {
    private Scanner teclado;
    private ServicoController controller;

    public UiCmdServico(ServicoController controller) {
        this.controller = controller;
        this.teclado = new Scanner(System.in);
    }

    public void iniciar() {
        int opcao = 0;
        do {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║          GERENCIAR SERVICOS          ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1 - Adicionar Serviço               ║");
            System.out.println("║  2 - Remover Serviço                 ║");
            System.out.println("║  3 - Listar Serviços                 ║");
            System.out.println("║  4 - Buscar Serviço                  ║");
            System.out.println("║  0 - Voltar ao Menu Principal        ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Escolha uma opção: ");
            opcao = teclado.nextInt();

            switch (opcao) {
                case 1:
                    adicionar();
                    break;

                case 2:
                    apagar();
                    break;

                case 3:
                    listar();
                    break;

                case 4:
                    buscar();
                    break;

                default:
                    System.out.println("Opcao invalida");
                    break;
            }
        } while (opcao != 0);
    }

    private void adicionar() {
    System.out.println("Informe o ID do servico: ");
    int id = teclado.nextInt();
    teclado.nextLine(); // Limpa o buffer após o nextInt()

    System.out.println("Informe a descricao do servico: ");
    String descricao = teclado.nextLine(); // Usar nextLine() permite ler frases com espaço!

    System.out.println("Informe o valor do servico: ");
    double valor = teclado.nextDouble();
    teclado.nextLine(); // Limpa o buffer após o nextDouble()

    System.out.print("Qual o tipo do serviço: 1) Interno ou 2) Externo: ");
    int tipo = teclado.nextInt();
    teclado.nextLine(); // Limpa o buffer após o nextInt()

    String responsavel = null;
    double valorTerceirizado = 0;

    if (tipo == 1) {
        System.out.print("CRMV do responsável pelo serviço: ");
        responsavel = teclado.nextLine();
    } else {
        System.out.print("Valor do serviço terceirizado: ");
        valorTerceirizado = teclado.nextDouble();
        teclado.nextLine(); // Limpa o buffer após o nextDouble()
    }

    controller.adicionar(id, descricao, valor, responsavel, valorTerceirizado);
    System.out.println("Serviço cadastrado com sucesso!");
}
    private void apagar() {
        System.out.println("Informe o ID do servico que sera apagado: ");
        int id = teclado.nextInt();
        teclado.nextLine(); // limpa o buffer
        if (id == 0) {
            System.out.println("Insira um ID diferente de 0");
            return;
        }

        boolean resultado = controller.remover(id);
        if (resultado == true) {
            System.out.println("Servico apagado com sucesso!");
        } else {
            System.out.println("Erro ao apagar servico");
        }

    }

    private void listar() {
        ArrayList<Servico> servicos = controller.listar();
        for (int index = 0; index < servicos.size(); index++) {
            System.out.println(servicos.get(index).toString());
        }
    }

    private void buscar() {
        System.out.println("Informe o ID do servico: ");
        int id = teclado.nextInt();
        teclado.nextLine(); // limpa o buffer
        if (id == 0) {
            System.out.println("Insira um ID diferente de 0");
            return;
        }
        Servico encontrado = controller.buscar(id);
        if (encontrado != null) {
            System.out.println(encontrado.toString());
        } else {
            System.out.println("Servico nao encontrado");
        }
    }
}