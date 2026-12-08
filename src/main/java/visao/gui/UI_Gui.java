package visao.gui;

import repository.mysql.Conexao;

public class UI_Gui {
    private UiGuiCliente uiGuiCliente;
    private UiGuiPet uiGuiPet;
    private UiGuiServico uiGuiServico;
    private UiGuiServicoPrestado uiGuiServicoPrestado;

    public UI_Gui(
            UiGuiCliente uiGuiCliente,
            UiGuiPet uiGuiPet,
            UiGuiServico uiGuiServico,
            UiGuiServicoPrestado uiGuiServicoPrestado) {
        this.uiGuiCliente = uiGuiCliente;
        this.uiGuiPet = uiGuiPet;
        this.uiGuiServico = uiGuiServico;
        this.uiGuiServicoPrestado = uiGuiServicoPrestado;
    }

    public void iniciar() {
        int opcao;
        do {
            opcao = Dialog.menu("Pet Shop - Menu Principal",
                    "  PET SHOP 🐾\n\n"
                    + "1 - Clientes\n"
                    + "2 - Pets\n"
                    + "3 - Serviços\n"
                    + "4 - Serviços Prestados\n"
                    + "0 - Sair");

            switch (opcao) {
                case 1: uiGuiCliente.iniciar(); break;
                case 2: uiGuiPet.iniciar(); break;
                case 3: uiGuiServico.iniciar(); break;
                case 4: uiGuiServicoPrestado.iniciar(); break;
                case 0: 
                    try {
                            Conexao.limparBanco();
                            Dialog.info("Dados apagados com sucesso!Saindo do sistema... ");
                        } catch (RuntimeException e) {
                            Dialog.erro("Erro ao limpar os dados do banco.");
                        };break;
                default: Dialog.erro("Opção inválida! Tente novamente.");
            }
        } while (opcao != 0);
    }
}
