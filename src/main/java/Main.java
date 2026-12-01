/*
Sofia Maria de Jesus Leal
Camily Leal Silva
 */
import controller.ClienteController;
import controller.PetController;
import controller.ServicoController;
import controller.ServicoPrestadoController;
import model.Cliente;
import model.Pet;
import model.Servico;
import model.ServicoPrestado;
import repository.ClienteRepository;
import repository.PetRepository;
import repository.Repository;
import repository.ServicoPrestadoRepository;
import repository.ServicoRepository;
import service.ClienteService;
import service.PetService;
import service.ServicoService;
import service.ServicoPrestadoService;
import visao.cmd.*;


public class Main {
    public static void main(String[] args) {

        // Repositories: declarados pela interface
        Repository<Cliente> clienteRepository = new ClienteRepository();
        Repository<Pet> petRepository = new PetRepository();
        Repository<Servico> servicoRepository = new ServicoRepository();
        Repository<ServicoPrestado> servicoPrestadoRepository = new ServicoPrestadoRepository();

        // Services: recebem os repositories
        ClienteService clienteService = new ClienteService(clienteRepository);
        PetService petService = new PetService(petRepository, clienteRepository);
        ServicoService servicoService = new ServicoService(servicoRepository);
        ServicoPrestadoService servicoPrestadoService =
                new ServicoPrestadoService(servicoPrestadoRepository, petRepository, servicoRepository);

        // Controllers: recebem os services
        ClienteController clienteController = new ClienteController(clienteService);
        PetController petController = new PetController(petService);
        ServicoController servicoController = new ServicoController(servicoService);
        ServicoPrestadoController servicoPrestadoController = new ServicoPrestadoController(servicoPrestadoService);

        UiCmdCliente uiCmdCliente = new UiCmdCliente(clienteController);
        UiCmdPet uiCmdPet = new UiCmdPet(petController, clienteController);
        UiCmdServico uiCmdServico = new UiCmdServico(servicoController);
        UiCmdServicoPrestado uiCmdServicoPrestado = new UiCmdServicoPrestado(servicoPrestadoController, clienteController);


        UI_Cmd uiCmd =
                new UI_Cmd(
                        uiCmdCliente,
                        uiCmdPet,
                        uiCmdServico,
                        uiCmdServicoPrestado
                );
        uiCmd.iniciar();
    }
}